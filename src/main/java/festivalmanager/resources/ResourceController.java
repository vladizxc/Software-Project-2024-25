package festivalmanager.resources;

import org.salespointframework.catalog.Product;
import org.salespointframework.quantity.Metric;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.money.CurrencyUnit;
import javax.money.Monetary;
import javax.money.MonetaryAmount;
import java.math.BigDecimal;

@Controller
public class ResourceController {
	private final ResourceManagement resourceManagement;

	@Autowired
	public ResourceController(ResourceManagement resourceManagement) {
		this.resourceManagement = resourceManagement;
	}

	@GetMapping("/resources")
	public String resources(Model model) {
		return "redirect:/resources/edit";
	}

	@GetMapping("/resources/edit")
	public String edit(Model model) {
		model.addAttribute("resources",resourceManagement.findAll());
		return "resources/resources_edit";
	}

	@GetMapping("/resources/edit/{id}")
	public String edit(Model model, @PathVariable Resource.ProductIdentifier id) {
		if (resourceManagement.findById(id) == null) {
			return "redirect:/resources/edit";
		}
		model.addAttribute("quantity", resourceManagement.getQuantity(id));
		model.addAttribute("resources",resourceManagement.findAll());
		model.addAttribute("resource",resourceManagement.findById(id));
		return "resources/resources_edit";
	}

	@GetMapping("/resources/create")
	public String create(Model model) {
		return "resources/resources_create";
	}

	@PostMapping("/resources/create")
	public String create(@RequestParam("name") String name,
						 @RequestParam("price") Double doubleOfPrice,
						 @RequestParam("category") String category, Model model) {
		MonetaryAmount price = Monetary.getDefaultAmountFactory()
			.setCurrency(Monetary.getCurrency("EUR"))
			.setNumber(doubleOfPrice)
			.create();
		return "redirect:/resources/edit/"+resourceManagement.newResource(name, category, price).getId();
	}

	@PostMapping("/resources/edit")
	public String edit(Model model, @ModelAttribute("resource") Resource resource,
					   @RequestParam("name") String name,
					   @RequestParam("price") Double doubleOfPrice,
					   @RequestParam("category") String category,
					   @RequestParam("quantity") long quantity) {
		MonetaryAmount price = Monetary.getDefaultAmountFactory()
			.setCurrency(Monetary.getCurrency("EUR"))
			.setNumber(doubleOfPrice)
			.create();
		resourceManagement.editResource(resource, name, category, price, Quantity.of(quantity));
		return "redirect:/resources/edit/"+resource.getId();
	}

	@PostMapping("/resources/delete")
	public String delete(Model model, @ModelAttribute("resource") Resource resource) {
		resourceManagement.deleteResource(resource);
		return "redirect:/resources/edit/";
	}
}
