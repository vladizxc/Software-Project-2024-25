package festivalmanager.lager;

import festivalmanager.catering.CateringCatalog;
import festivalmanager.catering.Food;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.util.HashMap;
import java.util.Map;

import static org.salespointframework.core.Currencies.EURO;

@Component
public class Lager {
	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final CateringCatalog cateringCatalog;
	private final Map<Product, Quantity> productQuantityMap = new HashMap<>();
	private final Map<Product, Quantity> minStockLevels = new HashMap<>();
	private final Map<Product, Money> prices = new HashMap<>();

	public Lager(UniqueInventory<UniqueInventoryItem> inventory, CateringCatalog cateringCatalog) {
		Assert.notNull(inventory, "Inventory cannot be null");
		Assert.notNull(cateringCatalog, "Catalog cannot be null");
		this.inventory = inventory;
		this.cateringCatalog = cateringCatalog;
	}

	public Map<Product, Quantity> getProductQuantityMap() {
		cateringCatalog.findAll().forEach(product -> {
			inventory.findByProduct(product).ifPresent(item -> {
				productQuantityMap.put(product, item.getQuantity());
			});
		});
		return productQuantityMap;
	}

	public Quantity getProductQuantity(Product product) {
		Assert.notNull(product, "Product cannot be null");
		return productQuantityMap.get(product);
	}

	public void setMinQuantity(Product product, Quantity minQuantity) {
		Assert.notNull(product, "Product cannot be null");
		Assert.notNull(minQuantity, "Quantity cannot be null");
		minStockLevels.put(product, minQuantity);
	}

	public Quantity getMinQuantity(Product product) {
		Assert.notNull(product, "Product cannot be null");
		return minStockLevels.get(product);
	}

	public Map<Product, Quantity> getMinStockLevels() {
		return minStockLevels;
	}

	public void setPrice(Product product, Money price) {
		Assert.notNull(product, "Product cannot be null");
		Assert.notNull(price, "Price cannot be null");
		prices.put(product, price);
	}

	public Money getPrice(Product product) {
		Assert.notNull(product, "Product cannot be null");
		return prices.get(product);
	}

	public Map<Product, Money> getPrices() {
		return prices;
	}

	public void addNewProduct(String name, double price, int min, int quantity, double sellPrice) {
		if(name == null || name.isEmpty()) {
			throw new IllegalArgumentException("Name cannot be null or empty");
		}
		if (price <= 0 || min <= 0 || quantity <= 0 || sellPrice <= 0) {
			throw new IllegalArgumentException("arguments cannot be null or negative");
		}
		Food food = new Food(name, Money.of(sellPrice, EURO));
		cateringCatalog.save(food);
		inventory.save(new UniqueInventoryItem(food, Quantity.of(quantity)));
		this.setPrice(food, Money.of(price, EURO));
		this.setMinQuantity(food, Quantity.of(min));
	}

}
