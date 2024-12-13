package festivalmanager.lager;

import festivalmanager.catering.CatalogService;
import festivalmanager.catering.CateringCatalog;
import festivalmanager.catering.InventoryService;
import org.hibernate.dialect.function.InverseDistributionFunction;
import org.javamoney.moneta.Money;
import org.springframework.util.Assert;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Component;

import static org.salespointframework.core.Currencies.EURO;

@Component
public class LagerInitializer implements DataInitializer {

	private final InventoryService inventory;

	private final LagerManagement lagerManagement;
	private final CatalogService catalogService;
	private final Watcher watcher;
	/**
	 * constructor for LagerDatainitializer
	 * @param inventory inventory
	 * @param cateringCatalog catalog
	 * @param lager lager
	 * @param watcher watcher(Subscriber)
	 */
	public LagerInitializer(InventoryService inventory,CatalogService catalogService, Watcher watcher, LagerManagement lagerManagement) {
		Assert.notNull(inventory, "Inventory cannot be null");
		Assert.notNull(catalogService, "Catalog cannot be null");
		Assert.notNull(watcher, "Watcher cannot be null");
		this.inventory = inventory;
		this.watcher = watcher;
		this.lagerManagement = lagerManagement;
		this.catalogService = catalogService;
	}

	/**
	 * initialises lager with products and their quantities
	 * also, adds a watcher(Subscriber) for the lager
	 */
	@Override
	public void initialize() {
		lagerManagement.addWatcher(watcher);
		catalogService.getAllProducts().forEach(food -> {
			if (inventory.findAll().isEmpty()) {
				inventory.updateProductQuantity(food, 10);
			}
			lagerManagement.updateMinQuantity(1,food, Quantity.of(3));
			lagerManagement.updateProductQuantity(1, food, Quantity.of(10));
			lagerManagement.updateProductPrice(1,food, Money.of(0.30, EURO));
		});
	}
}