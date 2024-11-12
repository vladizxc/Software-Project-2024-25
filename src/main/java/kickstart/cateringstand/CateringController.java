package kickstart.cateringstand;


import kickstart.catering.CateringCatalog;
import kickstart.catering.Food;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@SessionAttributes("cart")
public class CateringController {

	private final CateringCatalog cateringCatalog;
	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final OrderManagement<Order> orderManagement;

	CateringController(CateringCatalog cateringCatalog, UniqueInventory<UniqueInventoryItem> inventory, OrderManagement<Order> orderManagement) {
		Assert.notNull(orderManagement, "OrderManagement must not be null!");
		this.cateringCatalog = cateringCatalog;
		this.inventory = inventory;
		this.orderManagement = orderManagement;
	}

	@ModelAttribute("cart")
	Cart initializeCart() {return new Cart();}

	@GetMapping("/cart")
	String catering(Model model, @ModelAttribute Cart cart) {
		model.addAttribute("catalog", cateringCatalog.findAll());

		Map<Product, Quantity> productsQuantities = new HashMap<>();
		cateringCatalog.findAll().forEach(product -> {
			inventory.findByProduct(product).ifPresent(item -> {
				productsQuantities.put(product, item.getQuantity());
			});
		});

		model.addAttribute("productsQuantities", productsQuantities);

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

	@PostMapping("/cart/removeall")
	String removeAllFood(@ModelAttribute Cart cart) {
		//TODO html anpassen
		cart.clear();
		return "redirect:/cart";
	}

	@PostMapping("/cart/update")
	String updateCart(@RequestParam("pid")String productId, int number,@ModelAttribute Cart cart){

		int amount = number < 0 || number > 5 ? 0 : number;

		cart.getItem(productId).ifPresent(cartItem -> {
			int amountInCart = cartItem.getQuantity().getAmount().intValue();
			if(amount == 0){
				cart.removeItem(productId);
			} else if (amountInCart < amount) {
				cart.addOrUpdateItem(cartItem.getProduct(), Quantity.of(amount- amountInCart));
			} else if (amountInCart > amount) {
				cart.addOrUpdateItem(cartItem.getProduct(), Quantity.of(-(amountInCart - amount)));
			}
		});

		return "redirect:/cart";
	}

	@PostMapping("/cart/buy")
	String buyFood(@ModelAttribute Cart cart) {
		//TODO implement
		return "redirect:/cart";
	}

}

