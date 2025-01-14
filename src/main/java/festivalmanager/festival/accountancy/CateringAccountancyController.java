package festivalmanager.festival.accountancy;

import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.lager.Lager;
import festivalmanager.festival.lager.LagerManagement;
import festivalmanager.festival.ticket.TicketManagement;
import org.salespointframework.accountancy.Accountancy;
import org.salespointframework.accountancy.AccountancyEntry;
import org.salespointframework.catalog.Product;
import org.springframework.data.util.Streamable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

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

		return "show-catering-accountancy";
	}
}
