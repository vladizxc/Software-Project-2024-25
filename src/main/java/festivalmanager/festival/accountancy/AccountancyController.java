package festivalmanager.festival.accountancy;

import festivalmanager.accounts.AccountManagement;
import festivalmanager.accounts.FestivalUserAccount;
import festivalmanager.artist.Artist;
import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.area.Area;
import festivalmanager.festival.area.AssignedResourceAmount;
import festivalmanager.festival.lineup.Lineup;
import festivalmanager.festival.lineup.LineupEntry;
import festivalmanager.festival.ticket.Ticket;
import festivalmanager.festival.ticket.TicketManagement;
import org.salespointframework.accountancy.Accountancy;
import org.salespointframework.accountancy.AccountancyEntry;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.time.Interval;
import org.springframework.data.util.Streamable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class AccountancyController {
	private final OrderManagement<Order> orderManagement;
	private final Accountancy accountancy;
	private final FestivalManagement festivalManagement;
	private final AccountManagement accountManagement;
	private final TicketManagement ticketManagement;

	/**
	 * constructor for the AccountancyController
	 * @param orderManagement
	 * @param accountancy
	 */

	public AccountancyController(OrderManagement<Order> orderManagement, Accountancy accountancy, FestivalManagement festivalManagement, AccountManagement accountManagement, TicketManagement ticketManagement) {
		this.orderManagement = orderManagement;
		this.accountancy = accountancy;
		this.festivalManagement = festivalManagement;
		this.accountManagement = accountManagement;
		this.ticketManagement = ticketManagement;
	}

	/**
	 * This method calculates the expenses and the revenue of the Catering department
	 * @param model
	 * @return "accountancy"
	 */
	@GetMapping("/accountancy")
	@PreAuthorize("hasRole('MANAGER') || hasRole('FESTIVALLEITER') || hasRole('PLANUNGSTEAMMITGLIED')")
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

	@GetMapping("/accountancy/festival/{festivalId}")
	@PreAuthorize("hasRole('MANAGER') || hasRole('FESTIVALLEITER') || hasRole('PLANUNGSTEAMMITGLIED')")
	public String showFestivalAccountancy(Model model, @PathVariable("festivalId") int festivalId){

		//------EMPLOYEES------

		List<FestivalUserAccount> employees = new ArrayList<>();

		Festival festival = festivalManagement.findById(festivalId);

		//add festivalleiter
		employees.add(accountManagement.findById(festival.getLeiterId()).orElse(null));

		//get all areas from the festival
		List<Area> areas = festival.getAreas();

		//get fetival duration in days
		LocalDateTime startDate = festival.getStartDate().atStartOfDay();
		LocalDateTime endDate = festival.getEndDate().atStartOfDay();
		Long festivalDurationInDays = Interval.from(startDate).to(endDate).getDuration().toDays() + 1;

		model.addAttribute("festivalDuration", festivalDurationInDays);

		//go through each area in that festival to get every employee of that festival
		for(Area area : areas){
			List<FestivalUserAccount> assignedEmployees = area.getAssignedUsers();

			//add all employees from that area to the list
			for(FestivalUserAccount user : assignedEmployees){
				employees.add(user);
			}
		}

		model.addAttribute("employees", employees);

		//Salary of all employees
		double totalSalary = 0;
		for(FestivalUserAccount employee : employees){
			totalSalary += employee.getSalaryPerDayNumber().doubleValue();
		}

		totalSalary *= festivalDurationInDays;

		model.addAttribute("totalSalary", totalSalary);
		model.addAttribute("festival", festival);

		//------TICKETS------

		Streamable<Ticket> tickets = ticketManagement.findAll();
		model.addAttribute("tickets", tickets);
		Integer dayTicketCount = 0;
		Integer campTicketCount = 0;

		for (Ticket ticket : tickets) {
			if (ticket.getTicketType() == Ticket.TicketType.DAY_TICKET) {
				dayTicketCount++;
			} else {
				campTicketCount++;
			}
		}
		Double dayTicketProfit = dayTicketCount * festival.getDayTicketPrice().doubleValue();
		Double campTicketProfit = campTicketCount * festival.getCampTicketPrice().doubleValue();
		Double ticketProfit = (dayTicketProfit) + (campTicketProfit);
		model.addAttribute("ticketProfit", ticketProfit);
		model.addAttribute("dayTicketProfit", dayTicketProfit);
		model.addAttribute("campTicketProfit", campTicketProfit);
		model.addAttribute("dayTicketCount", dayTicketCount);
		model.addAttribute("campTicketCount", campTicketCount);

		//------MIETOBJEKTE------

		//alle Mietobjekte werden hier gespeichert
		List<AssignedResourceAmount> resources = new ArrayList();

		//für jede Area Mietobjekte durchgehen
		for(Area area : areas){
			List<AssignedResourceAmount> assignedResources = area.getResources();

			for(AssignedResourceAmount resourceAmount : assignedResources){
				resources.add(resourceAmount);
			}
		}

		double totalPriceResources = 0;

		for(AssignedResourceAmount resourceAmount : resources){
			totalPriceResources += resourceAmount.getAmount() * resourceAmount.getResource().getPrice().getNumber().doubleValue();
		}

		model.addAttribute("resources", resources);
		model.addAttribute("totalPriceResources", totalPriceResources);


		//------ARTISTS------
		Map<Artist, Double> artists = new HashMap<>();

		//jeden Artist bekommen,der in diesem festival ist

		//jedes Lineup vom Festival bekommen
		List<Lineup> lineups =  festival.getLineups();

		//von jedem Lineup den artist rausziehen
		for(Lineup lineup : lineups){

			List<LineupEntry> lineupEntries = lineup.getLineupEntries();

			for(LineupEntry lineupEntry : lineupEntries){
				Artist artist = lineupEntry.getArtist();
				//Dauer bekommen vom Artist
				int durationInMinutes = lineupEntry.getInterval().getDuration().toHoursPart() * 60;

				durationInMinutes += lineupEntry.getInterval().getDuration().toMinutesPart();

				Double durationInHours = (double) (durationInMinutes) / 60;

				//Wenn artist schon in der map -> Dauer = vorherigedauer + neuedauer
				if(artists.containsKey(artist)){
					Double oldDuration = artists.get(artist);
					artists.replace(artist, durationInHours + oldDuration);
				}else{
					artists.put(artist, durationInHours);
				}

			}

		}

		double totalArtistPrice = 0;

		for(Artist artist : artists.keySet()){
			totalArtistPrice += artist.getPrice().getNumber().doubleValue() * artists.get(artist);
		}

		model.addAttribute("artists", artists);
		model.addAttribute("totalArtistPrice", totalArtistPrice);

		//------GENERAL------

		Double totalPrice = totalPriceResources + totalSalary;
		Double totalProfit = ticketProfit;
		Double total = totalProfit - totalPrice;
		model.addAttribute("totalPrice", totalPrice);
		model.addAttribute("totalProfit", totalProfit);
		model.addAttribute("total", total);

		return "accountancy_festival";

	}
}
