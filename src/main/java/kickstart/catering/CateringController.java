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
	String addFood(@RequestParam("pid")Product.ProductIdentifier productId, @RequestParam("number") int number, @ModelAttribute Cart cart) {

		int amount = number <= 0 || number > 5 ? 0 : number;
		Food food = cateringCatalog.findById(productId).orElseThrow();
		cart.addOrUpdateItem(food, Quantity.of(amount));
		return "redirect:/cart";
	}

	@PostMapping("/cart/remove")
	String removeFood(@RequestParam("pid")String productId, @ModelAttribute Cart cart) {
		cart.removeItem(productId);
		return "redirect:/cart";
	}

	@PostMapping("/cart/update")
	String updateCart(@RequestParam("pid")String productId, int number,@ModelAttribute Cart cart){

		int amount = number <= 0 || number > 5 ? 0 : number;

		cart.getItem(productId).ifPresent(cartItem -> {
			int amountInCart = cartItem.getQuantity().getAmount().intValue();
			if(number == 0){
				cart.removeItem(productId);
			} else if (amountInCart < number) {
				cart.addOrUpdateItem(cartItem.getProduct(), Quantity.of(number - amountInCart));
			} else if (amountInCart > number) {
				cart.addOrUpdateItem(cartItem.getProduct(), Quantity.of(-(amountInCart - number)));
			}
		});

		return "redirect:/cart";
	}

}

