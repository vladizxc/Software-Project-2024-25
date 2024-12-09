package festivalmanager.accountancy;

import org.salespointframework.accountancy.Accountancy;
import org.salespointframework.accountancy.AccountancyEntry;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccountancyController {
	private final OrderManagement<Order> orderManagement;
	private final Accountancy accountancy;

	/**
	 * constructor for the AccountancyController
	 * @param orderManagement
	 * @param accountancy
	 */
	public AccountancyController(OrderManagement<Order> orderManagement, Accountancy accountancy) {
		this.orderManagement = orderManagement;
		this.accountancy = accountancy;
	}

	/**
	 * This method calculates the expenses and the revenue of the Catering department
	 * @param model
	 * @return "accountancy"
	 */
	@GetMapping("/accountancy")
	@PreAuthorize("hasRole('MANAGER') || hasRole('FESTIVALLEITER') || hasRole('PLANUNGSTEAMMITGLIED')")
	public String accountancy(Model model) {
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

		return "accountancy";
	}
}
