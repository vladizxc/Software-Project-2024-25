package festivalmanager.lager;

import festivalmanager.catering.CateringCatalog;
import festivalmanager.catering.Food;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import static org.salespointframework.core.Currencies.EURO;

@Controller
@PreAuthorize("hasRole('FESTIVALLEITER')")
public class LagerController {
	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final Lager lager;
	private final CateringCatalog catalog;

	/**
	 * constructor for the LagerController with
	 * @param inventory inventory
	 * @param lager lager
	 * @param catalog catalog
	 */
	public LagerController(UniqueInventory<UniqueInventoryItem> inventory, Lager lager, CateringCatalog catalog) {
		Assert.notNull(inventory, "inventory must not be null");
		Assert.notNull(lager, "lager must not be null");
		Assert.notNull(catalog, "catalog must not be null");
		this.inventory = inventory;
		this.lager = lager;
		this.catalog = catalog;
	}

	/**
	 * provides a view of the lager
	 * @param model model
	 * @return "lager"
	 */
	@GetMapping("/stock")
	String stock(Model model) {
		model.addAttribute("inventory", inventory.findAll());
		model.addAttribute("stock", lager);
		model.addAttribute("quantity", lager.getProductQuantityMap());
		model.addAttribute("catalog", catalog.findAll());
		return "lager";
	}

	/**
	 * provides a view to change parameters of the products
	 * @param selectedProduct product
	 * @param model model
	 * @return "edit-lager"
	 */
	@GetMapping("/stock/edit/{product}")
	String change(@PathVariable("product") Product selectedProduct, Model model) {
		Assert.notNull(selectedProduct, "Product must not be null");
		model.addAttribute("selectedproduct", selectedProduct);
		model.addAttribute("stock", lager);
		//model.addAttribute("hasUnreadMessages", true);
		return "edit-lager";
	}

	/**
	 * method to change price of the selected product
	 * @param selectedProduct product
	 * @param price price
	 * @return "redirect:/stock/edit/" + selectedProduct.getId()
	 */
	@PostMapping("/stock/edit/{product}/change-price")
	String changePrice(@PathVariable("product") Product selectedProduct, @RequestParam("price") double price) {
		Assert.notNull(selectedProduct, "Product must not be null");
		if(price <= 0) {
			throw new IllegalArgumentException("Price must be greater than zero");
		}
		lager.setPrice(selectedProduct, Money.of(price, EURO));
		return "redirect:/stock/edit/" + selectedProduct.getId();
	}

	/**
	 * method to change minimal quantity of the selected product
	 * @param selectedProduct product
	 * @param number new minimal quantity
	 * @return "redirect:/stock/edit/" + selectedProduct.getId()
	 */
	@PostMapping("/stock/edit/{product}/change-min")
	String changeMinimum(@PathVariable("product") Product selectedProduct, @RequestParam("number") int number){
		Assert.notNull(selectedProduct, "Product must not be null");
		if(number <= 0) {
			throw new IllegalArgumentException("Number must be greater than zero");
		}
		lager.setMinQuantity(selectedProduct, Quantity.of(number));
		lager.lowStock();
		return "redirect:/stock/edit/" + selectedProduct.getId();
	}

	/**
	 * method to change quantity of the selected product
	 * @param selectedProduct product
	 * @param number new quantity
	 * @return "redirect:/stock/edit/" + selectedProduct.getId()
	 */
	@PostMapping("/stock/edit/{product}/change-quantity")
	String updateQuantity(@PathVariable("product") Product selectedProduct, @RequestParam("number") int number) {
		Assert.notNull(selectedProduct, "Product must not be null");
		if(number <= 0) {
			throw new IllegalArgumentException("Number must be greater than zero");
		}
		inventory.findByProduct(selectedProduct).ifPresent(inventoryItem -> {
			inventoryItem.increaseQuantity(Quantity.of(number));
			inventory.save(inventoryItem);});
		lager.lowStock();
		return "redirect:/stock/edit/" + selectedProduct.getId();
	}

	/**
	 * method to change sell-price of the selected product
	 * @param selectedProduct product
	 * @param price new sell-price
	 * @return "redirect:/stock/edit/" + selectedProduct.getId()
	 */
	@PostMapping("/stock/edit/{product}/change-sellprice")
	String changeSellPrice(@PathVariable("product") Food selectedProduct, @RequestParam("price") double price) {
		Assert.notNull(selectedProduct, "Product must not be null");
		if(price <= 0) {
			throw new IllegalArgumentException("Price must be greater than zero");
		}
		selectedProduct.setPrice(Money.of(price, EURO));
		catalog.save(selectedProduct);
		return "redirect:/stock/edit/" + selectedProduct.getId();
	}

	/**
	 * method to delete selected product
	 * @param selectedProduct product
	 * @return "redirect:/stock"
	 */
	@PostMapping("/stock/edit/{product}/delete")
	String deleteProduct(@PathVariable("product") Food selectedProduct) {
		Assert.notNull(selectedProduct, "Product must not be null");
		inventory.findByProduct(selectedProduct).ifPresent(inventoryItem -> inventory.delete(inventoryItem));
		catalog.delete(selectedProduct);
		return "redirect:/stock";
	}

	/**
	 * method to go back to the lager view after editing
	 * @param model model
	 * @return "redirect:/stock"
	 */
	@PostMapping("/stock/edit/{product}/back")
	String backToLagerFromEdit(Model model) {
		return "redirect:/stock";
	}

	/**
	 * provides a view for adding a new product
	 * @return "add-product"
	 */
	@PostMapping("/stock/add")
	String addInterface(){
		return "add-product";
	}

	/**
	 * method to add new product with
	 * @param model model
	 * @param name name
	 * @param price price
	 * @param min min
	 * @param quantity quantity
	 * @param sellPrice sell-price
	 * to the lager
	 * @return "redirect:/stock"
	 */
	@PostMapping("/stock/add/new")
	String addNewProduct(Model model, @RequestParam("name") String name, @RequestParam("price") double price, @RequestParam("min") int min, @RequestParam("quantity") int quantity, @RequestParam("sellprice") double sellPrice) {
		Assert.notNull(name, "Name must not be null");
		if (price <= 0 || min <= 0 || quantity <= 0 || sellPrice <= 0) {
			model.addAttribute("error", "Alle Werte müssen gültig sein.");
			return "add-product";
		}
		lager.addNewProduct(name, price, min, quantity, sellPrice);
		return "redirect:/stock";
	}

	/**
	 * method to go back to lager view after adding a new product
	 * @param model model
	 * @return "redirect:/stock"
	 */
	@PostMapping("/stock/add/back")
	String backToLagerFromAdd(Model model) {
		return "redirect:/stock";
	}
}
