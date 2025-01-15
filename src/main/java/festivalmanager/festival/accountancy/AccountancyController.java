package festivalmanager.festival.accountancy;

import festivalmanager.festival.accounts.FestivalUserAccount;
import festivalmanager.artist.Artist;
import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.area.AssignedResourceAmount;
import festivalmanager.festival.lager.Lager;
import festivalmanager.festival.ticket.Ticket;
import festivalmanager.festival.ticket.TicketManagement;
import festivalmanager.festival.lager.LagerManagement;
import org.salespointframework.accountancy.Accountancy;
import org.salespointframework.accountancy.AccountancyEntry;
import org.salespointframework.catalog.Product;
import org.springframework.data.util.Streamable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import javax.money.MonetaryAmount;
import java.net.DatagramPacket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
//@PreAuthorize("hasRole('MANAGER') || hasRole('FESTIVALLEITER') || hasRole('PLANUNGSTEAMMITGLIED')")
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
		Assert.notNull(accountancy, "accountancy must not be null");
		Assert.notNull(festivalManagement, "festivalManagement must not be null");
		Assert.notNull(ticketManagement, "ticketManagement must not be null");
		Assert.notNull(accountancyManagement, "accountancyManagement must not be null");
		Assert.notNull(lagerManagement, "lagerManagement must not be null");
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
	@PreAuthorize("hasRole('MANAGER') || hasRole('PLANUNGSTEAMMITGLIED')")
	public String accountancy(Model model) {
		Streamable<Festival> festivals = festivalManagement.findAll();
		model.addAttribute("festivals", festivals);
		return "accountancy";
	}

	/**
	 * getmapping for the catering-accountancy
	 * @param model
	 * @return "catering-accountancy"
	 */
	@GetMapping("/catering_accountancy")
	@PreAuthorize("hasRole('FESTIVALLEITER')")
	public String cateringAccountancy(Model model) {
		model.addAttribute("festival", accountancyManagement.getFestivalsByLeiterId());
		return "catering-accountancy";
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
		Double[] tickets = {totalProfitDayTickets, totalProfitCampTickets};
		model.addAttribute("totalProfitTickets", totalProfitTickets);
		model.addAttribute("tickets", tickets);

		double totalSpendings = totalPriceOfArtists + totalPriceOfResources + totalSalaryOfEmployees + totalRevenueCatering;
		Double[] totalSpendingsAsList = {totalPriceOfArtists, totalPriceOfResources, totalSalaryOfEmployees, totalRevenueCatering};
		model.addAttribute("totalSpendings", totalSpendings);
		model.addAttribute("totalSpendingsAsList", totalSpendingsAsList);

		double totalEarnings = totalProfitTickets + totalProfitCatering;
		Double[] totalEarningsAsList = {totalExpenseCatering, totalRevenueCatering};
		model.addAttribute("totalEarnings", totalEarnings);
		model.addAttribute("totalEarningsAsList", totalEarningsAsList);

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

		FestivalUserAccount leiter = accountancyManagement.getAccountManagement().findById(festival.getLeiterId()).orElse(null);
		model.addAttribute("leiter", leiter);

		List<String> employeeNames = accountancyManagement.getEmployeeNamesOfFestival(festival);
		model.addAttribute("employeeNames", employeeNames);

		List<Double> employeeSalaries = accountancyManagement.employeesSalaries(festival);
		model.addAttribute("employeeSalaries", employeeSalaries);

		List<Double> festivalSalaries = accountancyManagement.employeesFestivalSalaries(festival);
		model.addAttribute("festivalSalaries", festivalSalaries);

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
		model.addAttribute("ticketProfits", List.of(campTicketProfit, dayTicketProfit));

		//------MIETOBJEKTE------

		List<AssignedResourceAmount> resources = accountancyManagement.getResourcesOfFestival(festival);
		model.addAttribute("resources", resources);

		List<String> resourcesNames = accountancyManagement.resourcesNames(festival);
		model.addAttribute("resourcesNames", resourcesNames);

		List<Double> resourceCosts = accountancyManagement.resourcesCosts(festival);
		model.addAttribute("resourceCosts", resourceCosts);

		List<Double> resourcesCosts = accountancyManagement.resourcesFestivalCosts(festival);
		model.addAttribute("resourcesCosts", resourcesCosts);

		double totalPriceResources = this.accountancyManagement.getTotalResourcesPriceOfFestival(resources);
		model.addAttribute("totalPriceResources", totalPriceResources);

		//------ARTISTS------

		Map<Artist, Double> artists = accountancyManagement.getAllArtistsOfFestival(festival);
		model.addAttribute("artists", artists);

		List<String> artistsNames = accountancyManagement.artistsNames(festival);
		model.addAttribute("artistsNames", artistsNames);

		List<Double> artistCost = accountancyManagement.artistsCosts(festival);
		model.addAttribute("artistCost", artistCost);

		List<Double> artistsCost = accountancyManagement.artistsFestivalCosts(festival);
		model.addAttribute("artistsCost", artistsCost);

		double totalArtistPrice = accountancyManagement.getTotalArtistPriceOfFestival(artists);
		model.addAttribute("totalArtistPrice", totalArtistPrice);

		//------CATERING------
		double totalRevenueCatering = this.lagerManagement.getCateringRevenue(festivalId);
		model.addAttribute("totalRevenueCatering", totalRevenueCatering);
		double totalProfitCatering = this.lagerManagement.getCateringProfit(festivalId);
		model.addAttribute("totalProfitCatering", totalProfitCatering);

		List<String> soldProducts = accountancyManagement.allProductsNames(festival);
		model.addAttribute("soldProducts", soldProducts);

		List<Double> productPrices = accountancyManagement.productPrices(festival);
		model.addAttribute("productPrices", productPrices);

		List<Double> productsCost = accountancyManagement.productsCosts(festival);
		model.addAttribute("productsCost", productsCost);

		Map<Product, Integer> allSoldProducts = accountancyManagement.allSoldProducts(festival);
		model.addAttribute("allSoldProducts", allSoldProducts);


		//------LAGER------
		Lager lager = lagerManagement.findLagerById(festivalId);
		model.addAttribute("lager", lager);

		Map<Product, Integer> allBoughtProducts = accountancyManagement.allBoughtProducts(festival);
		model.addAttribute("allBoughtProducts", allBoughtProducts);

		List<Double> boughtProductsCosts = accountancyManagement.boughtProductsCosts(festival);
		model.addAttribute("boughtProductsCosts", boughtProductsCosts);

		List<Double> boughtProductsPrices = accountancyManagement.boughtProductPrices(festival);
		model.addAttribute("boughtProductsPrices", boughtProductsPrices);

		List<String> boughtProductsNames = accountancyManagement.allBoughtProductsNames(festival);
		model.addAttribute("boughtProductsNames", boughtProductsNames);

		double totalExpenseCatering = this.lagerManagement.getCateringExpenses(festivalId);
		model.addAttribute("totalExpenseCatering", totalExpenseCatering);

		//------GENERAL------

		Double totalSpendings = totalPriceResources + totalSalary + totalExpenseCatering + totalArtistPrice;
		Double[] totalSpendingsAsList = {totalPriceResources, totalSalary, totalExpenseCatering, totalArtistPrice};
		Double totalEarnings = ticketProfit + totalRevenueCatering;
		Double[] totalEarningsAsList = {ticketProfit, totalRevenueCatering};
		Double total = totalEarnings - totalSpendings;
		model.addAttribute("totalSpendings", totalSpendings);
		model.addAttribute("totalEarnings", totalEarnings);
		model.addAttribute("total", total);
		model.addAttribute("totalSpendingsAsList", totalSpendingsAsList);
		model.addAttribute("totalEarningsAsList", totalEarningsAsList);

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
