package festivalmanager.festival.resources;

import festivalmanager.festival.FestivalManagement;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.money.Monetary;

/**
 * handles resource related requests to the server
 */
@Controller
@PreAuthorize("hasRole('PLANUNGSTEAMMITGLIED')|| hasRole('MANAGER')")
public class ResourceController {
	private final ResourceManagement resourceManagement;
	private final FestivalManagement festivalManagement;

	/**
	 * autowired constructor
	 * @param resourceManagement
	 */
	@Autowired
	public ResourceController(ResourceManagement resourceManagement, FestivalManagement festivalManagement) {
		this.resourceManagement = resourceManagement;
		this.festivalManagement = festivalManagement;
	}

	/**
	 * redirects to edit
	 * @maps "/resources"
	 * @param model
	 * @return "redirect:/resources/edit"
	 */
	@GetMapping("/resources")
	public String resources(Model model) {
		return "redirect:/resources/edit";
	}

	/**
	 * gets the list of resources to edit
	 * @maps "/resources/edit"
	 * @param model
	 * @return "resources/resources_edit"
	 */
	@GetMapping("/resources/edit")
	public String edit(Model model) {
		model.addAttribute("resources",resourceManagement.findAll());
		return "resources/resources_edit";
	}

	/**
	 * gets the edit dialogue for a resource
	 * @maps "/resources/edit/{id}"
	 * @param model
	 * @param id Resource.ProductIdentifier
	 * @return "redirect:/resources/edit"
	 */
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

	private void addModelAttributes(Model model, @PathVariable Resource.ProductIdentifier id) {
		model.addAttribute("quantity", resourceManagement.getQuantity(id));
		model.addAttribute("resources",resourceManagement.findAll());
		model.addAttribute("resource",resourceManagement.findById(id));
	}

	/**
	 * gets create resource dialogue
	 * @maps "/resources/create"
	 * @param model
	 * @return "resources/resources_create"
	 */
	@GetMapping("/resources/create")
	public String create(Model model) {
		return "resources/resources_create";
	}

	/**
	 * creates a new ressource
	 * @maps "/resources/create"
	 * @param name String
	 * @param doubleOfPrice
	 * @param category String
	 * @param model
	 * @return "redirect:/resources/edit/"+id of new ressource
	 */
	@PostMapping("/resources/create")
	@PreAuthorize("hasRole('MANAGER') || hasRole('PLANUNGSTEAMMITGLIED')")
	public String create(@RequestParam("name") String name ,
						 @RequestParam("price") Double doubleOfPrice,
						 @RequestParam("category") String category, Model model) {
		if (doubleOfPrice <= 0) {
			model.addAttribute("PriceLessThanZero", "Preis muss größer als Null sein");
			return "resources/resources_create";
		}
		if (name == null || name.isEmpty()) {
			model.addAttribute("NameIsEmpty", "Der Name darf nicht leer sein");
			return "resources/resources_create";
		}
		if (resourceManagement.findAll().map(Resource::getName).stream().anyMatch(name::equals)) {
			model.addAttribute("NameExists", "Der Name existiert bereits");
			return "resources/resources_create";
		}
		Money price = Money.of(doubleOfPrice, Monetary.getCurrency("EUR"));
		return "redirect:/resources/edit/"+resourceManagement.newResource(name, category, price).getId();
	}

	/**
	 * edits a resource
	 * @maps "/resources/edit"
	 * @param model
	 * @param resourceId Product.ProductIdentifier
	 * @param name String
	 * @param doubleOfPrice
	 * @param category String
	 * @param quantity long
	 * @return "redirect:/resources/edit/"+id
	 */
	@PostMapping("/resources/edit")
	@PreAuthorize("hasRole('MANAGER') || hasRole('PLANUNGSTEAMMITGLIED')")
	public String edit(Model model, @RequestParam("id")Product.ProductIdentifier resourceId,
					   @RequestParam("name") String name,
					   @RequestParam("price") Double doubleOfPrice,
					   @RequestParam("category") String category,
					   @RequestParam("quantity") long quantity) {
		Resource resource = resourceManagement.findById(resourceId);
//		MonetaryAmount price = Monetary.getDefaultAmountFactory()
//			.setCurrency(Monetary.getCurrency("EUR"))
//			.setNumber(doubleOfPrice)
//			.create();
		if (doubleOfPrice <= 0) {
			model.addAttribute("PriceLessThanZeroEdit", "Preis muss größer als Null sein");
			addModelAttributes(model, resourceId);
			return "resources/resources_edit";
		}
		if (name == null || name.isEmpty()) {
			model.addAttribute("NameIsEmptyEdit", "Der Name darf nicht leer sein");
			addModelAttributes(model, resourceId);
			return "resources/resources_edit";
		}
		if (resourceManagement.findAll()
			.filter(resource1 -> !resource1.equals(resource))
			.map(Resource::getName)
			.stream()
			.anyMatch(name::equals)) {
			model.addAttribute("NameExistsEdit", "Der Name existiert bereits");
			addModelAttributes(model, resourceId);
			return "resources/resources_edit";
		}
		if (quantity < 0) {
			model.addAttribute("QuantityError", "Die verfügbare Menge muss größer als 0 sein");
			addModelAttributes(model, resourceId);
			return "resources/resources_edit";
		}
		if (
			festivalManagement.findAll().map(
				fest -> fest.getAreas().stream()
					.map(
						area1 -> area1.getResources().stream()
							.filter(aRA -> aRA.getResource().getId().equals(resourceId))
							.map(aRA -> aRA.getAmount())
							.reduce(0, Integer::sum)
					)
					.reduce(0, Integer::sum)
			)
			.stream().reduce(0, Integer::sum)
			>quantity
		){
			model.addAttribute("QuantityError", "Menge darf nicht kleiner als zugewiesen sein");
			addModelAttributes(model, resourceId);
			return "resources/resources_edit";
		}
		Money price = Money.of(doubleOfPrice, Monetary.getCurrency("EUR"));
		resourceManagement.editResource(resource, name, category, price, Quantity.of(quantity));
		return "redirect:/resources/edit/"+resource.getId();
	}

	/**
	 * deletes a resource
	 * @maps "/resources/delete"
	 * @param model
	 * @param resourceId Product.ProductIdentifier
	 * @return "redirect:/resources/edit/"
	 */
	@PostMapping("/resources/delete")
	@PreAuthorize("hasRole('MANAGER') || hasRole('PLANUNGSTEAMMITGLIED')")
	public String delete(Model model, @RequestParam("id")Product.ProductIdentifier resourceId) {
		Resource resource = resourceManagement.findById(resourceId);
		resourceManagement.deleteResource(resource);
		return "redirect:/resources/edit";
	}
}
