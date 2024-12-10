package festivalmanager.lager;

import festivalmanager.catering.CateringCatalog;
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

	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final CateringCatalog cateringCatalog;
	private final Lager lager;
	private final Watcher watcher;

	/**
	 * constructor for LagerDatainitializer
	 * @param inventory inventory
	 * @param cateringCatalog catalog
	 * @param lager lager
	 * @param watcher watcher(Subscriber)
	 */
	public LagerInitializer(UniqueInventory<UniqueInventoryItem> inventory, CateringCatalog cateringCatalog, Lager lager, Watcher watcher) {
		Assert.notNull(inventory, "Inventory cannot be null");
		Assert.notNull(cateringCatalog, "Catalog cannot be null");
		Assert.notNull(lager, "Lager cannot be null");
		Assert.notNull(watcher, "Watcher cannot be null");
		this.inventory = inventory;
		this.cateringCatalog = cateringCatalog;
		this.lager = lager;
		this.watcher = watcher;
	}

	/**
	 * initialises lager with products and their quantities
	 * also, adds a watcher(Subscriber) for the lager
	 */
	@Override
	public void initialize() {
		lager.addWatcher(watcher);
		cateringCatalog.findAll().forEach(food -> {
			if (inventory.findByProduct(food).isEmpty()) {
				inventory.save(new UniqueInventoryItem(food, Quantity.of(10)));
			}
			lager.setMinQuantity(food, Quantity.of(3));
			lager.setPrice(food, Money.of(0.30, EURO));
		});
	}
}