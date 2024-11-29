package kickstart.cateringstand;


import kickstart.catering.CateringCatalog;
import kickstart.catering.Food;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
@SessionAttributes("cart")
public class CateringController {

	private final CateringCatalog cateringCatalog;
	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final OrderManagement<Order> orderManagement;
	private final UserAccountManagement userAccountManagement;

	public CateringController(CateringCatalog cateringCatalog, UniqueInventory<UniqueInventoryItem> inventory, OrderManagement<Order> orderManagement, UserAccountManagement userAccountManagement) {
		Assert.notNull(cateringCatalog, "CateringCatalog must not be null!");
		Assert.notNull(inventory, "UniqueInventory must not be null!");
		Assert.notNull(orderManagement, "OrderManagement must not be null!");
		Assert.notNull(userAccountManagement, "UserAccountManagement must not be null!");
		this.cateringCatalog = cateringCatalog;
		this.inventory = inventory;
		this.orderManagement = orderManagement;
		this.userAccountManagement = userAccountManagement;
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

		int amount = number <= 0 || number > 5 ? 1 : number;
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
		cart.clear();
		return "redirect:/cart";
	}

	@PostMapping("/cart/update")
	String updateCart(@RequestParam("pid")String productId, int number,@ModelAttribute Cart cart){

		int amount = number < 0 || number > 5 ? 1 : number;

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
	@PreAuthorize("hasRole('CATERINGPERSONAL')")
	String buyFood(@ModelAttribute Cart cart, Model model, Authentication authentication, RedirectAttributes redirectAttributes) {
		if (cart.isEmpty()) {
			model.addAttribute("error", "cart is empty");
			return "redirect:/cart";
		}

		Optional<UserAccount> optionalUserAccount = userAccountManagement.findByUsername(authentication.getName());

		UserAccount userAccount = optionalUserAccount.orElseThrow(() -> new IllegalArgumentException("Kein Benutzerkonto für den Benutzernamen '" + authentication.getName() + "' gefunden."));

		Order order = new Order(userAccount, Cash.CASH);

		for (CartItem cartItem : cart) {
			var product = cartItem.getProduct();
			var amountToBuy = cartItem.getQuantity();
			var inventoryItem = inventory.findByProduct(product).orElseThrow();

			if (inventoryItem.getQuantity().isLessThan(amountToBuy)) {
				redirectAttributes.addFlashAttribute("error", "Es ist nicht genügend " + product.getName() + " auf Lager.");
				return "redirect:/cart";
			}
			inventoryItem.decreaseQuantity(amountToBuy);
			order.addOrderLine(product, amountToBuy);
		}
		orderManagement.save(order);
		orderManagement.payOrder(order);
		orderManagement.completeOrder(order);
		cart.clear();
		redirectAttributes.addFlashAttribute("success", "Erfolgreich abgerechnet");
		return "redirect:/cart";
	}

}

