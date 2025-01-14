package festivalmanager.festival.lager;

import festivalmanager.catering.CatalogService;
import festivalmanager.catering.Food;
import festivalmanager.catering.InventoryService;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.quantity.Quantity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import static org.salespointframework.core.Currencies.EURO;

@Controller
@PreAuthorize("hasRole('FESTIVALLEITER')|| hasRole('MANAGER')")
public class LagerController {
	private final LagerManagement lagerManagement;
	private final InventoryService inventoryService;
	private final CatalogService catalogService;


	/**
	 * constructor for the LagerController with
	 * @param lagerManagement
	 * @param inventoryService
	 * @param catalogService
	 */

	LagerController(LagerManagement lagerManagement, InventoryService inventoryService, CatalogService catalogService) {
		Assert.notNull(inventoryService, "inventory must not be null");
		Assert.notNull(lagerManagement, "lager must not be null");
		Assert.notNull(catalogService, "catalog must not be null");

		this.lagerManagement = lagerManagement;
		this.inventoryService = inventoryService;
		this.catalogService = catalogService;
	}
	/**
	 *
	 * @param model model
	 * @return "stocks"
	 */
	@GetMapping("/stock")
	String stocks(Model model){
		model.addAttribute("stocks", lagerManagement.getLagerByLeiterId());
		return "stocks";
	}

	/**
	 * provides a view of the lager
	 * @param model model
	 * @return "lager"
	 */
	@GetMapping("/stock/{lagerId}")
	String stock(Model model, @PathVariable("lagerId") Integer id) {
		//lagerManagement.addNewProduct(id, "Standard Produkt", 1.0, 1, 100, 2.99);
		model.addAttribute("inventory", inventoryService.getInventory().findAll());
		model.addAttribute("service", lagerManagement);
		model.addAttribute("stock", lagerManagement.findLagerById(id));
		model.addAttribute("quantity", lagerManagement.getProductQuantityMap(id));
		model.addAttribute("catalog", catalogService.getAllProducts());
		return "lager";
	}

	/**
	 * provides a view to change parameters of the products
	 * @param selectedProduct product
	 * @param model model
	 * @return "edit-lager"
	 */
	@GetMapping("/stock/{lagerId}/edit/{product}")
	String change(@PathVariable("product") Product selectedProduct, @PathVariable("lagerId") Integer lagerId, Model model) {
		Assert.notNull(selectedProduct, "Product must not be null");
		model.addAttribute("selectedproduct", selectedProduct);
		model.addAttribute("stock", lagerManagement.findLagerById(lagerId));
		//model.addAttribute("hasUnreadMessages", true);
		return "edit-lager";
	}

	/**
	 * method to change price of the selected product
	 * @param selectedProduct product
	 * @param price price
	 * @return "redirect:/stock/edit/" + selectedProduct.getId()
	 */
	@PostMapping("/stock/{lagerId}/edit/{product}/change-price")
	String changePrice(@PathVariable("lagerId") Integer id, @PathVariable("product") Product selectedProduct, @RequestParam("price") double price, Model model) {
		Assert.notNull(selectedProduct, "Product must not be null");
		try{
			lagerManagement.updateProductPrice(id, selectedProduct, (Money.of(price, EURO)));
			return "redirect:/stock/" + id + "/edit/" + selectedProduct.getId();
		} catch (IllegalArgumentException e) {
			model.addAttribute("stock", lagerManagement.findLagerById(id));
			model.addAttribute("selectedproduct", selectedProduct);
			model.addAttribute("error", e.getMessage());
		} catch (Exception e) {
			model.addAttribute("stock", lagerManagement.findLagerById(id));
			model.addAttribute("selectedproduct", selectedProduct);
			model.addAttribute("error", "Ein unerwarteter Fehler ist aufgetreten: " + e.getMessage());
		}
		return "edit-lager";
	}

	/**
	 * method to change minimal quantity of the selected product
	 * @param selectedProduct product
	 * @param number new minimal quantity
	 * @return "redirect:/stock/edit/" + selectedProduct.getId()
	 */
	@PostMapping("/stock/{lagerId}/edit/{product}/change-min")
	String changeMinimum(@PathVariable("product") Product selectedProduct,@PathVariable("lagerId") Integer id, @RequestParam("number") int number, Model model) {
		Assert.notNull(selectedProduct, "Product must not be null");
		try{
			lagerManagement.updateMinQuantity(id, selectedProduct, Quantity.of(number));
			lagerManagement.lowStock(id);
			return "redirect:/stock/" + id + "/edit/" + selectedProduct.getId();
		} catch (IllegalArgumentException e) {
			model.addAttribute("stock", lagerManagement.findLagerById(id));
			model.addAttribute("selectedproduct", selectedProduct);
			model.addAttribute("error", e.getMessage());
		} catch (Exception e) {
			model.addAttribute("stock", lagerManagement.findLagerById(id));
			model.addAttribute("selectedproduct", selectedProduct);
			model.addAttribute("error", "Ein unerwarteter Fehler ist aufgetreten: " + e.getMessage());
		}
		return "edit-lager";
	}

	/**
	 * method to change quantity of the selected product
	 * @param selectedProduct product
	 * @param number new quantity
	 * @return "redirect:/stock/{id}/edit/" + selectedProduct.getId()
	 */
	@PostMapping("/stock/{lagerId}/edit/{product}/change-quantity")
	String updateQuantity(@PathVariable("product") Product selectedProduct,@PathVariable("lagerId") Integer id, @RequestParam("number") int number, Model model) {
		Assert.notNull(selectedProduct, "Product must not be null");
		try{
			lagerManagement.updateProductQuantity(id, selectedProduct, Quantity.of(number));
			Lager lager = lagerManagement.findLagerById(id);
			lager.updateBoughtProducts(selectedProduct, number);
			lagerManagement.getLagerRepository().save(lager);
			return "redirect:/stock/" + id + "/edit/" + selectedProduct.getId();
		}  catch (IllegalArgumentException e) {
			model.addAttribute("stock", lagerManagement.findLagerById(id));
			model.addAttribute("selectedproduct", selectedProduct);
			model.addAttribute("error", e.getMessage());
		} catch (Exception e) {
			model.addAttribute("stock", lagerManagement.findLagerById(id));
			model.addAttribute("selectedproduct", selectedProduct);
			model.addAttribute("error", "Ein unerwarteter Fehler ist aufgetreten: " + e.getMessage());
		}
		return "edit-lager";
	}

	/**
	 * method to change sell-price of the selected product
	 * @param selectedProduct product
	 * @param price new sell-price
	 * @return "redirect:/stock/edit/" + selectedProduct.getId()
	 */
	@PostMapping("/stock/{lagerId}/edit/{product}/change-sellprice")
	String changeSellPrice(@PathVariable("product") Food selectedProduct, @RequestParam("price") double price, @PathVariable("lagerId") Integer id, Model model) {
		Assert.notNull(selectedProduct, "Product must not be null");
		if(price <= 0 ) {
			model.addAttribute("stock", lagerManagement.findLagerById(id));
			model.addAttribute("selectedproduct", selectedProduct);
			model.addAttribute("error", "Der Preis darf nicht negativ oder 0 sein!");
			return "edit-lager";
		}
		selectedProduct.setPrice(Money.of(price, EURO));
		catalogService.saveProduct(selectedProduct);
		return "redirect:/stock/"+ id + "/edit/" + selectedProduct.getId();
	}


	/**
	 * method to go back to the lager view after editing
	 * @param model model
	 * @return "redirect:/stock"
	 */
	@PostMapping("/stock/{lagerId}/edit/{product}/back")
	String backToLagerFromEdit(Model model,@PathVariable("lagerId") Integer id ) {
		return "redirect:/stock/" + id;
	}

	/**
	 * provides a view for adding a new product
	 * @return "add-product"
	 */
	@GetMapping("/stock/{lagerId}/add")
	String addInterface(@PathVariable("lagerId") Integer id){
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
	@PostMapping("/stock/{lagerId}/add/new")
	String addNewProduct(Model model,@PathVariable("lagerId") Integer id,  @RequestParam("name") String name, @RequestParam("price") double price, @RequestParam("min") int min, @RequestParam("quantity") int quantity, @RequestParam("sellprice") double sellPrice) {
		Assert.notNull(name, "Name must not be null");
		try {
			lagerManagement.addNewProduct(id, name, price, min, quantity, sellPrice);
			return "redirect:/stock/" + id;
		} catch (IllegalArgumentException e) {
			model.addAttribute("error", e.getMessage());
		} catch (Exception e) {
			model.addAttribute("error", "Ein unerwarteter Fehler ist aufgetreten: " + e.getMessage());
		}
		return "add-product";
	}

	/**
	 * method to go back to lager view after adding a new product
	 * @param model model
	 * @return "redirect:/stock"
	 */
	@PostMapping("/stock/{lagerId}/add/back")
	String backToLagerFromAdd(Model model, @PathVariable("lagerId") Integer id) {
		return "redirect:/stock/" + id;
	}
}
