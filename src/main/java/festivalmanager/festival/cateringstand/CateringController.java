package festivalmanager.festival.cateringstand;


import festivalmanager.catering.CatalogService;
import festivalmanager.catering.Food;
import festivalmanager.catering.InventoryService;
import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.lager.Lager;
import festivalmanager.festival.lager.LagerManagement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.salespointframework.catalog.Product;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.money.MonetaryAmount;
import java.util.Map;
import java.util.Optional;

@Controller
@PreAuthorize("hasRole('CATERINGPERSONAL')|| hasRole('MANAGER')")
@SessionAttributes("cart")
public class CateringController {

	private final CatalogService catalogService;
	private final InventoryService inventoryService;
	private final OrderManagement<Order> orderManagement;
	private final UserAccountManagement userAccountManagement;
	private final LagerManagement lagerManagement;
	private final FestivalManagement festivalManagement;
	private double cateringTotal = 0;

	/**
	 * constructor for the CateringController with
	 * @param catalogService
	 * @param inventoryService
	 * @param orderManagement
	 * @param userAccountManagement
	 * @param lagerManagement
	 */
	public CateringController(FestivalManagement festivalManagement, CatalogService catalogService, InventoryService inventoryService, OrderManagement<Order> orderManagement, UserAccountManagement userAccountManagement, LagerManagement lagerManagement) {
		Assert.notNull(catalogService, "CateringCatalog must not be null!");
		Assert.notNull(inventoryService, "UniqueInventory must not be null!");
		Assert.notNull(orderManagement, "OrderManagement must not be null!");
		Assert.notNull(userAccountManagement, "UserAccountManagement must not be null!");
		Assert.notNull(lagerManagement, "Lager must not be null!");
		Assert.notNull(festivalManagement, "FestivalManagement must not be null");
		this.catalogService = catalogService;
		this.inventoryService = inventoryService;
		this.orderManagement = orderManagement;
		this.userAccountManagement = userAccountManagement;
		this.lagerManagement = lagerManagement;
		this.festivalManagement = festivalManagement;
	}

	/**
	 * this method initializes cart
	 * @return new Cart();
	 */
	@ModelAttribute("cart")
	Cart initializeCart() {return new Cart();}

	/**
	 * provides a view of the catering catalog, inventory and cart -> products, amount and prices
	 * @param model
	 * @return "catering"
	 */
	@GetMapping("/cart")
	String chooseCatering(Model model){
		model.addAttribute("festivals", festivalManagement.findAll());
		return "catering-festival";
	}

	@GetMapping("/cart/{cartId}")
	String catering(Model model, @ModelAttribute Cart cart, @PathVariable("cartId") Integer id) {
		model.addAttribute("catalog", catalogService.getAllProducts());
		Map<Product, Quantity> productsQuantities = inventoryService.getAllProductsWithQuantities();
		model.addAttribute("productsQuantities", productsQuantities);
		return "catering";
	}

	/**
	 * method to add products to the cart
	 * @param productId
	 * @param number
	 * @param cart
	 * @return "redirect:/cart"
	 */
	@PostMapping("/cart/{cartId}/add")
	String addFood(@RequestParam("pid")Product.ProductIdentifier productId, @RequestParam("number") int number, @ModelAttribute Cart cart, @PathVariable("cartId") Integer id) {
		Assert.notNull(productId, "ProductId must not be null!");
		int amount = number <= 0 ? 1 : number;
		Food food = catalogService.getProduct(productId).orElseThrow();
		cart.addOrUpdateItem(food, Quantity.of(amount));
		return "redirect:/cart/" + id;
	}

	/**
	 * method to remove a product from the cart
	 * @param productId
	 * @param cart
	 * @return "redirect:/cart"
	 */
	@PostMapping("/cart/{cartId}/remove")
	String removeFood(@RequestParam("pid")String productId, @ModelAttribute Cart cart, @PathVariable("cartId") Integer id) {
		Assert.notNull(productId, "ProductId must not be null!");
		cart.removeItem(productId);
		return "redirect:/cart/" + id;
	}

	/**
	 * method to remove all products from the cart
	 * @param cart
	 * @return "redirect:/cart"
	 */
	@PostMapping("/cart/{cartId}/remove-all")
	String removeAllFood(@ModelAttribute Cart cart, @PathVariable("cartId") Integer id) {
		cart.clear();
		return "redirect:/cart/" + id;
	}

	/**
	 * method to change the amount of the product in the cart
	 * @param productId
	 * @param number
	 * @param cart
	 * @return "redirect:/cart"
	 */
	@PostMapping("/cart/{cartId}/update")
	String updateCart(@RequestParam("pid")String productId, long number,@ModelAttribute Cart cart, @PathVariable("cartId") Integer id){
		Assert.notNull(productId, "ProductId must not be null!");
		long amount = number < 0 ? 1 : number;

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

		return "redirect:/cart/" + id;
	}

	/**
	 * method to buy products in the cart
	 * @param cart
	 * @param model
	 * @param authentication
	 * @param redirectAttributes
	 * @return "redirect:/cart"
	 */
	@PostMapping("/cart/{cartId}/buy")
	@PreAuthorize("hasRole('CATERINGPERSONAL')")
	String buyFood(@ModelAttribute Cart cart, Model model, Authentication authentication, RedirectAttributes redirectAttributes, @PathVariable("cartId") Integer id) {
		if (cart.isEmpty()) {
			model.addAttribute("error", "cart is empty");
			return "redirect:/cart/" + id;
		}

		Optional<UserAccount> optionalUserAccount = userAccountManagement.findByUsername(authentication.getName());

		UserAccount userAccount = optionalUserAccount.orElseThrow(() -> new IllegalArgumentException("Kein Benutzerkonto für den Benutzernamen '" + authentication.getName() + "' gefunden."));

		Order order = new Order(userAccount, Cash.CASH);

		for (CartItem cartItem : cart) {
			var product = cartItem.getProduct();
			var amountToBuy = cartItem.getQuantity();
			var inventoryItem = inventoryService.getInventoryItem(product);


			if (inventoryItem.getQuantity().isLessThan(amountToBuy)) {
				redirectAttributes.addFlashAttribute("error", "Es ist nicht genügend " + product.getName() + " auf Lager.");
				return "redirect:/cart/" + id;
			}
			order.addOrderLine(product, amountToBuy);
		}

		orderManagement.save(order);
		orderManagement.payOrder(order);
		orderManagement.completeOrder(order);
		MonetaryAmount total = order.getTotal();
		cateringTotal += total.getNumber().doubleValueExact();

		cart.clear();
		redirectAttributes.addFlashAttribute("success", "Erfolgreich abgerechnet");
		Lager lager = lagerManagement.findLagerById(id);
		lager.syncWithInventory(inventoryService);
		lager.setCateringRevenue(cateringTotal);
		lagerManagement.getLagerRepository().save(lager);
		lagerManagement.lowStock(id);
		cateringTotal = 0;
		return "redirect:/cart/" + id;
	}
//	@GetMapping("/select_lager_festival")
//	public String showFestivalForm(Model model, CateringController.FestivalCartSubmitForm festivalCartSubmitForm) {
//		model.addAttribute("festivalCartSubmitForm", festivalCartSubmitForm);
//		model.addAttribute("festivalList", festivalManagement.findAll());
//		return "catering";
//	}
//	@PostMapping("/select_lager_festival")
//	public String selectFestival(Model model, @Valid CateringController.FestivalCartSubmitForm festivalCartSubmitForm, Errors result) {
//		model.addAttribute("festivalList", festivalManagement.findAll());
//		model.addAttribute("festivalCartSubmitForm",festivalCartSubmitForm);
//
//		if (result.hasErrors()) {
//			return "catering";
//		}
//		int festivalID;
//
//		try {
//			festivalID = Integer.parseInt(festivalCartSubmitForm.festivalId());
//		} catch (NumberFormatException e) {
//			result.rejectValue("festivalId", "NotAId");
//			return "catering";
//		}
//
//		Festival festival = festivalManagement.findById(festivalID);
//		if (festival == null) {
//			result.rejectValue("festivalId", "NotFound");
//			return "catering";
//		}
//		model.addAttribute("festival", festival);
//		return "catering";
//	}
//	public record FestivalCartSubmitForm(@NotEmpty String festivalId) {}
}


