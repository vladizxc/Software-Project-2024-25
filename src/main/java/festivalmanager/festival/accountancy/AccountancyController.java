package festivalmanager.festival.accountancy;

import festivalmanager.festival.accounts.FestivalUserAccount;
import festivalmanager.artist.Artist;
import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.area.AssignedResourceAmount;
import festivalmanager.festival.ticket.Ticket;
import festivalmanager.festival.ticket.TicketManagement;
import festivalmanager.festival.lager.LagerManagement;
import org.salespointframework.accountancy.Accountancy;
import org.salespointframework.accountancy.AccountancyEntry;
import org.springframework.data.util.Streamable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

@Controller
@PreAuthorize("hasRole('MANAGER') || hasRole('FESTIVALLEITER') || hasRole('PLANUNGSTEAMMITGLIED')")
public class AccountancyController {
	private final Accountancy accountancy;
	private final FestivalManagement festivalManagement;
	private final TicketManagement ticketManagement;
	private final AccountancyManagement accountancyManagement;
	private final LagerManagement lagerManagement;

	/**
	 * constructor for the AccountancyController
	 * @param accountancy
	 */
	public AccountancyController(Accountancy accountancy,
								 FestivalManagement festivalManagement,
								 TicketManagement ticketManagement,
								 AccountancyManagement accountancyManagement,
								 LagerManagement lagerManagement) {
		this.accountancy = accountancy;
		this.festivalManagement = festivalManagement;
		this.ticketManagement = ticketManagement;
		this.accountancyManagement = accountancyManagement;
		this.lagerManagement = lagerManagement;
	}

	/**
	 * This method calculates the expenses and the revenue of the Catering department
	 * @param model
	 * @return "accountancy"
	 */
	@GetMapping("/accountancy")

	public String accountancy(Model model) {
		Streamable<Festival> festivals = festivalManagement.findAll();
		double revenue = 0;
		double expenses = 0;

		for (AccountancyEntry entry : accountancy.findAll()){
			if (entry.isRevenue()){
				revenue += entry.getValue().getNumber().doubleValueExact();
			} else if (entry.isExpense()){
				expenses += entry.getValue().getNumber().doubleValueExact();
			}
		}

		double profit = revenue - expenses;

		model.addAttribute("revenue", revenue);
		model.addAttribute("expenses", expenses);
		model.addAttribute("profit", profit);
		model.addAttribute("festivals", festivals);

		return "accountancy";
	}

	/**
	 * Shows the accountancy of all festivals together
	 * @param model
	 * @return "accountancy_general"
	 */
	@GetMapping("/accountancy/general")
	@PreAuthorize("hasRole('MANAGER')")
	public String showAccountancyGeneral(Model model) {

		//get all festivals
		List<Festival> festivals = festivalManagement.findAll().stream().toList();

		//------EMPLOYEES/MIETOBJEKTE/ARTISTS------

		double totalSalaryOfEmployees = 0;
		double totalPriceOfResources = 0;
		double totalPriceOfArtists = 0;
		double totalProfitDayTickets = 0;
		double totalProfitCampTickets = 0;
		double totalProfitTickets = 0;
		double totalExpenseCatering = 0;
		double totalRevenueCatering = 0;
		double totalProfitCatering = 0;

		for (Festival festival : festivals){
			totalSalaryOfEmployees += accountancyManagement.getTotalSalariesOfFestival(festival);
			totalPriceOfResources += accountancyManagement.getTotalResourcesPriceOfFestival(accountancyManagement.getResourcesOfFestival(festival));
			totalPriceOfArtists += accountancyManagement.getTotalArtistPriceOfFestival(accountancyManagement.getAllArtistsOfFestival(festival));
			totalProfitCampTickets += accountancyManagement.getTotalTicketProfitOfFestival(festival)[1];
			totalProfitDayTickets += accountancyManagement.getTotalTicketProfitOfFestival(festival)[0];
			totalExpenseCatering += lagerManagement.getCateringExpenses(festival.getId());
			totalRevenueCatering += lagerManagement.getCateringRevenue(festival.getId());
			totalProfitCatering += lagerManagement.getCateringProfit(festival.getId());
		}

		model.addAttribute("totalSalaryOfEmployees", totalSalaryOfEmployees);
		model.addAttribute("totalPriceOfResources", totalPriceOfResources);
		model.addAttribute("totalPriceOfArtists", totalPriceOfArtists);
		model.addAttribute("totalProfitCampTickets", totalProfitCampTickets);
		model.addAttribute("totalProfitDayTickets", totalProfitDayTickets);
		model.addAttribute("totalExpenseCatering", totalExpenseCatering);
		model.addAttribute("totalRevenueCatering", totalRevenueCatering);
		model.addAttribute("totalProfitCatering", totalProfitCatering);


		totalProfitTickets += totalProfitCampTickets + totalProfitDayTickets;
		model.addAttribute("totalProfitTickets", totalProfitTickets);

		double totalSpendings = totalPriceOfArtists + totalPriceOfResources + totalSalaryOfEmployees;
		model.addAttribute("totalSpendings", totalSpendings);

		double totalEarnings = totalProfitTickets + totalProfitCatering;
		model.addAttribute("totalEarnings", totalEarnings);

		double total = totalEarnings - totalSpendings;
		model.addAttribute("total", total);


		return "accountancy_general";
	}

	/**
	 * This method calculates the expenses and the revenue of all sectors of a festival
	 * @param model
	 * @param festivalId
	 * @return "accountancy_festival"
	 */
	@GetMapping("/accountancy/festival/{festivalId}")
	@PreAuthorize("hasRole('MANAGER') || hasRole('FESTIVALLEITER') || hasRole('PLANUNGSTEAMMITGLIED')")
	public String showFestivalAccountancy(Model model, @PathVariable("festivalId") int festivalId){

		//------EMPLOYEES------

		Festival festival = festivalManagement.findById(festivalId);
		model.addAttribute("festival", festival);

		List<FestivalUserAccount> employees = accountancyManagement.getEmployeesOfFestival(festival);
		model.addAttribute("employees", employees);

		Long festivalDurationInDays = accountancyManagement.getFestivalDurationInDays(festival);
		model.addAttribute("festivalDuration", festivalDurationInDays);

		double totalSalary = accountancyManagement.getTotalSalariesOfFestival(festival);
		model.addAttribute("totalSalary", totalSalary);

		//------TICKETS------

		Streamable<Ticket> tickets = ticketManagement.findAll().filter(ticket -> ticket.getFestivalId() == festivalId);
		model.addAttribute("tickets", tickets);
		long dayTicketCount = tickets.filter(ticket -> ticket.getTicketType().equals(Ticket.TicketType.DAY_TICKET)).stream().count();
		long campTicketCount = tickets.filter(ticket -> ticket.getTicketType().equals(Ticket.TicketType.CAMPING_TICKET)).stream().count();;

		Double dayTicketProfit = accountancyManagement.getTotalTicketProfitOfFestival(festival)[0];
		Double campTicketProfit = accountancyManagement.getTotalTicketProfitOfFestival(festival)[1];
		Double ticketProfit = (dayTicketProfit) + (campTicketProfit);
		model.addAttribute("ticketProfit", ticketProfit);
		model.addAttribute("dayTicketProfit", dayTicketProfit);
		model.addAttribute("campTicketProfit", campTicketProfit);
		model.addAttribute("dayTicketCount", dayTicketCount);
		model.addAttribute("campTicketCount", campTicketCount);

		//------MIETOBJEKTE------

		List<AssignedResourceAmount> resources = accountancyManagement.getResourcesOfFestival(festival);
		model.addAttribute("resources", resources);

		double totalPriceResources = this.accountancyManagement.getTotalResourcesPriceOfFestival(resources);
		model.addAttribute("totalPriceResources", totalPriceResources);

		//------ARTISTS------

		Map<Artist, Double> artists = accountancyManagement.getAllArtistsOfFestival(festival);
		model.addAttribute("artists", artists);

		double totalArtistPrice = accountancyManagement.getTotalArtistPriceOfFestival(artists);
		model.addAttribute("totalArtistPrice", totalArtistPrice);

		//------CATERING------
		double totalExpenseCatering = this.lagerManagement.getCateringExpenses(festivalId);
		model.addAttribute("totalExpenseCatering", totalExpenseCatering);
		double totalRevenueCatering = this.lagerManagement.getCateringRevenue(festivalId);
		model.addAttribute("totalRevenueCatering", totalRevenueCatering);
		double totalProfitCatering = this.lagerManagement.getCateringProfit(festivalId);
		model.addAttribute("totalProfitCatering", totalProfitCatering);


		//------GENERAL------

		Double totalSpendings = totalPriceResources + totalSalary + totalExpenseCatering;
		Double totalEarnings = ticketProfit + totalRevenueCatering;
		Double total = totalEarnings - totalSpendings;
		model.addAttribute("totalSpendings", totalSpendings);
		model.addAttribute("totalEarnings", totalEarnings);
		model.addAttribute("total", total);

		return "accountancy_festival";
	}

	/**
	 * handels any IllegalExceptions
	 * @param ex
	 * @return returns a message of this Exception
	 */
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
	}
}
