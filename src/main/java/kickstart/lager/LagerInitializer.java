package kickstart.lager;

import kickstart.catering.CateringCatalog;
import kotlin.jvm.internal.MagicApiIntrinsics;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.springframework.util.Assert;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static org.salespointframework.core.Currencies.EURO;

@Component
public class LagerInitializer implements DataInitializer {

	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final CateringCatalog cateringCatalog;
	private final Lager lager;


	public LagerInitializer(UniqueInventory<UniqueInventoryItem> inventory, CateringCatalog cateringCatalog, Lager lager) {
		Assert.notNull(inventory, "Inventory cannot be null");
		Assert.notNull(cateringCatalog, "Catalog cannot be null");
		Assert.notNull(lager, "Lager cannot be null");
		this.inventory = inventory;
		this.cateringCatalog = cateringCatalog;
		this.lager = lager;

	}

	@Override
	public void initialize() {
		cateringCatalog.findAll().forEach(food -> {
			if (inventory.findByProduct(food).isEmpty()) {
				inventory.save(new UniqueInventoryItem(food, Quantity.of(10)));
			}
			lager.setMinQuantity(food, Quantity.of(3));
			lager.setPrice(food, Money.of(0.30, EURO));
		});
	}
}