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

	public LagerController(UniqueInventory<UniqueInventoryItem> inventory, Lager lager, CateringCatalog catalog) {
		Assert.notNull(inventory, "inventory must not be null");
		Assert.notNull(lager, "lager must not be null");
		Assert.notNull(catalog, "catalog must not be null");
		this.inventory = inventory;
		this.lager = lager;
		this.catalog = catalog;
	}

	@GetMapping("/stock")
	String stock(Model model) {
		model.addAttribute("inventory", inventory.findAll());
		model.addAttribute("stock", lager);
		model.addAttribute("quantity", lager.getProductQuantityMap());
		model.addAttribute("catalog", catalog.findAll());
		return "lager";
	}

	@GetMapping("/stock/edit/{product}")
	String change(@PathVariable("product") Product selectedProduct, Model model) {
		Assert.notNull(selectedProduct, "Product must not be null");
		model.addAttribute("selectedproduct", selectedProduct);
		model.addAttribute("stock", lager);
		return "edit-lager";
	}

	@PostMapping("/stock/edit/{product}/change-price")
	String changePrice(@PathVariable("product") Product selectedProduct, @RequestParam("price") double price) {
		Assert.notNull(selectedProduct, "Product must not be null");
		if(price <= 0) {
			throw new IllegalArgumentException("Price must be greater than zero");
		}
		lager.setPrice(selectedProduct, Money.of(price, EURO));
		return "redirect:/stock/edit/" + selectedProduct.getId();
	}

	@PostMapping("/stock/edit/{product}/change-min")
	String changeMinimum(@PathVariable("product") Product selectedProduct, @RequestParam("number") int number){
		Assert.notNull(selectedProduct, "Product must not be null");
		if(number <= 0) {
			throw new IllegalArgumentException("Number must be greater than zero");
		}
		lager.setMinQuantity(selectedProduct, Quantity.of(number));
		return "redirect:/stock/edit/" + selectedProduct.getId();
	}

	@PostMapping("/stock/edit/{product}/change-quantity")
	String updateQuantity(@PathVariable("product") Product selectedProduct, @RequestParam("number") int number) {
		Assert.notNull(selectedProduct, "Product must not be null");
		if(number <= 0) {
			throw new IllegalArgumentException("Number must be greater than zero");
		}
		inventory.findByProduct(selectedProduct).ifPresent(inventoryItem -> {
			inventoryItem.increaseQuantity(Quantity.of(number));
			inventory.save(inventoryItem);});

		return "redirect:/stock/edit/" + selectedProduct.getId();
	}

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

	@PostMapping("/stock/edit/{product}/delete")
	String deleteProduct(@PathVariable("product") Food selectedProduct) {
		Assert.notNull(selectedProduct, "Product must not be null");
		inventory.findByProduct(selectedProduct).ifPresent(inventoryItem -> inventory.delete(inventoryItem));
		catalog.delete(selectedProduct);
		return "redirect:/stock";
	}

	@PostMapping("/stock/edit/{product}/back")
	String backToLagerFromEdit(Model model) {
		return "redirect:/stock";
	}

	@PostMapping("/stock/add")
	String addInterface(){
		return "add-product";
	}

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

	@PostMapping("/stock/add/back")
	String backToLagerFromAdd(Model model) {
		return "redirect:/stock";
	}
}
