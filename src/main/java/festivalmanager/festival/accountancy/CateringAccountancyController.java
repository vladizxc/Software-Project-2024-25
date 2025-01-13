package festivalmanager.festival.accountancy;

import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.lager.LagerManagement;
import festivalmanager.festival.ticket.TicketManagement;
import org.salespointframework.accountancy.Accountancy;
import org.salespointframework.accountancy.AccountancyEntry;
import org.springframework.data.util.Streamable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@PreAuthorize("hasRole('FESTIVALLEITER')")
public class CateringAccountancyController {
	private final Accountancy accountancy;
	private final FestivalManagement festivalManagement;
	private final LagerManagement lagerManagement;
	private final AccountancyManagement accountancyManagement;

	/**
	 * constructor for the AccountancyController
	 * @param accountancy
	 */
	public CateringAccountancyController(Accountancy accountancy, FestivalManagement festivalManagement, LagerManagement lagerManagement, AccountancyManagement accountancyManagement) {
		this.accountancy = accountancy;
		this.festivalManagement = festivalManagement;
		this.lagerManagement = lagerManagement;
		this.accountancyManagement = accountancyManagement;
	}

	/**
	 * getmapping for the catering-accountancy
	 * @param model
	 * @return "catering-accountancy"
	 */
	@GetMapping("/catering_accountancy")
	public String cateringAccountancy(Model model) {
		model.addAttribute("festival", accountancyManagement.getFestivalsByLeiterId());
		return "catering-accountancy";
	}

	/**
	 * getmapping to display the catering accountancy correcte, adding model Attributes
	 * @param festivalId
	 * @param model
	 * @return "show-catering-accountancy"
	 */
	@GetMapping("/catering_accountancy/{festivalId}")
	public String showAccountancy(@PathVariable int festivalId, Model model) {
		//------FESTIVAL-INFO-----
		Festival festival = festivalManagement.findById(festivalId);
		model.addAttribute("festival", festival);

		Long festivalDurationInDays = accountancyManagement.getFestivalDurationInDays(festival);
		model.addAttribute("festivalDuration", festivalDurationInDays);

		//------CATERING------
		double totalExpenseCatering = this.lagerManagement.getCateringExpenses(festivalId);
		model.addAttribute("totalExpenseCatering", totalExpenseCatering);
		double totalRevenueCatering = this.lagerManagement.getCateringRevenue(festivalId);
		model.addAttribute("totalRevenueCatering", totalRevenueCatering);
		double totalProfitCatering = this.lagerManagement.getCateringProfit(festivalId);
		model.addAttribute("totalProfitCatering", totalProfitCatering);
		return "show-catering-accountancy";
	}
}
