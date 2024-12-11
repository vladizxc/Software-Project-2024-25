package festivalmanager.festival.accountancy;

import festivalmanager.accounts.AccountManagement;
import festivalmanager.accounts.FestivalUserAccount;
import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.area.Area;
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
import java.util.List;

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

		return "accountancy_festival";

	}
}
