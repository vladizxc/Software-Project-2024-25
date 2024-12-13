package festivalmanager.cateringstand;


import festivalmanager.catering.CatalogService;
import festivalmanager.catering.CateringCatalog;
import festivalmanager.catering.Food;
import festivalmanager.catering.InventoryService;
import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.ticket.TicketController;
import festivalmanager.festival.ticket.TicketForm;
import festivalmanager.lager.Lager;
import festivalmanager.lager.LagerManagement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.salespointframework.catalog.Catalog;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.money.MonetaryAmount;
import java.util.Map;
import java.util.Optional;

@Controller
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
	 * @param cart
	 * @return "catering"
	 */
	@GetMapping("/cart")
	String catering(Model model, @ModelAttribute Cart cart, CateringController.FestivalCartSubmitForm festivalCartSubmitForm) {
		//model.addAttribute("festivalList", festivalManagement.findAll());
		model.addAttribute("catalog", catalogService.getAllProducts());
		//Integer festivalID = Integer.parseInt(festivalCartSubmitForm.festivalId);
		Map<Product, Quantity> productsQuantities = lagerManagement.getProductQuantityMap(1);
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
	@PostMapping("/cart/add")
	String addFood(@RequestParam("pid")Product.ProductIdentifier productId, @RequestParam("number") int number, @ModelAttribute Cart cart) {
		Assert.notNull(productId, "ProductId must not be null!");
		int amount = number <= 0 || number > 5 ? 1 : number;
		Food food = catalogService.getProduct(productId).orElseThrow();
		cart.addOrUpdateItem(food, Quantity.of(amount));
		return "redirect:/cart";
	}

	/**
	 * method to remove a product from the cart
	 * @param productId
	 * @param cart
	 * @return "redirect:/cart"
	 */
	@PostMapping("/cart/remove")
	String removeFood(@RequestParam("pid")String productId, @ModelAttribute Cart cart) {
		Assert.notNull(productId, "ProductId must not be null!");
		cart.removeItem(productId);
		return "redirect:/cart";
	}

	/**
	 * method to remove all products from the cart
	 * @param cart
	 * @return "redirect:/cart"
	 */
	@PostMapping("/cart/remove-all")
	String removeAllFood(@ModelAttribute Cart cart) {
		cart.clear();
		return "redirect:/cart";
	}

	/**
	 * method to change the amount of the product in the cart
	 * @param productId
	 * @param number
	 * @param cart
	 * @return "redirect:/cart"
	 */
	@PostMapping("/cart/update")
	String updateCart(@RequestParam("pid")String productId, long number,@ModelAttribute Cart cart){
		Assert.notNull(productId, "ProductId must not be null!");
		long amount = number < 0 || number > 5 ? 1 : number;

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

	/**
	 * method to buy products in the cart
	 * @param cart
	 * @param model
	 * @param authentication
	 * @param redirectAttributes
	 * @return "redirect:/cart"
	 */
	@PostMapping("/cart/buy")
	@PreAuthorize("hasRole('CATERINGPERSONAL')")
	String buyFood(@ModelAttribute Cart cart, Model model, Authentication authentication, RedirectAttributes redirectAttributes, CateringController.FestivalCartSubmitForm festivalCartSubmitForm) {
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
			var inventoryItem = inventoryService.getInventoryItem(product);


			if (inventoryItem.getQuantity().isLessThan(amountToBuy)) {
				redirectAttributes.addFlashAttribute("error", "Es ist nicht genügend " + product.getName() + " auf Lager.");
				return "redirect:/cart";
			}
			order.addOrderLine(product, amountToBuy);
		}
		/*
		orderManagement.save(order);
		orderManagement.payOrder(order);
		orderManagement.completeOrder(order);
		*/
		MonetaryAmount total = order.getTotal();
		cateringTotal += total.getNumber().doubleValueExact();
		Integer festivalID = Integer.parseInt(festivalCartSubmitForm.festivalId);
		cart.clear();
		redirectAttributes.addFlashAttribute("success", "Erfolgreich abgerechnet");
		Lager lager = lagerManagement.findLagerById(festivalID);
		lager.syncWithInventory(inventoryService);
		lager.setCateringRevenue(cateringTotal);
		lagerManagement.lowStock(festivalID);
		cateringTotal = 0;
		return "redirect:/cart";
	}
	@GetMapping("/select_lager_festival")
	public String showFestivalForm(Model model, CateringController.FestivalCartSubmitForm festivalCartSubmitForm) {
		model.addAttribute("festivalCartSubmitForm", festivalCartSubmitForm);
		model.addAttribute("festivalList", festivalManagement.findAll());
		return "catering";
	}
	@PostMapping("/select_lager_festival")
	public String selectFestival(Model model, @Valid CateringController.FestivalCartSubmitForm festivalCartSubmitForm, Errors result) {
		model.addAttribute("festivalList", festivalManagement.findAll());
		model.addAttribute("festivalCartSubmitForm",festivalCartSubmitForm);

		if (result.hasErrors()) {
			return "catering";
		}
		int festivalID;

		try {
			festivalID = Integer.parseInt(festivalCartSubmitForm.festivalId());
		} catch (NumberFormatException e) {
			result.rejectValue("festivalId", "NotAId");
			return "catering";
		}

		Festival festival = festivalManagement.findById(festivalID);
		if (festival == null) {
			result.rejectValue("festivalId", "NotFound");
			return "catering";
		}
		model.addAttribute("festival", festival);
		return "catering";
	}
	public record FestivalCartSubmitForm(@NotEmpty String festivalId) {}
}


