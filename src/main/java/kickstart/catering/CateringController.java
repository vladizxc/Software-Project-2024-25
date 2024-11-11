package kickstart.catering;


import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@SessionAttributes("cart")
public class CateringController {

	private final CateringCatalog cateringCatalog;
	private final UniqueInventory<UniqueInventoryItem> inventory;

	CateringController(CateringCatalog cateringCatalog, UniqueInventory<UniqueInventoryItem> inventory) {
		this.cateringCatalog = cateringCatalog;
		this.inventory = inventory;
	}

	@ModelAttribute("cart")
	Cart initializeCart() {return new Cart();}

	@GetMapping("/cart")
	String catering(Model model, @ModelAttribute Cart cart) {
		model.addAttribute("catalog", cateringCatalog.findAll());
		return "catering";
	}

	@PostMapping("/cart/add")
	String addFood(@RequestParam("pid")Product.ProductIdentifier productId, @ModelAttribute Cart cart) {
		Product product = cateringCatalog.findById(productId).orElseThrow();
		if (product instanceof Food) {
			Food food = (Food) product;
			cart.addOrUpdateItem(food, Quantity.of(1));
		}
		return "redirect:/cart";
	}
}