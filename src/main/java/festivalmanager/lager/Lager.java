package festivalmanager.lager;

import festivalmanager.catering.CateringCatalog;
import festivalmanager.catering.Food;
import org.javamoney.moneta.Money;
import org.jetbrains.annotations.NotNull;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.salespointframework.core.Currencies.EURO;

/**
 * class that provides the whole logic of the Lager.
 * Also, a part of the Observer-Pattern (Publisher)
 */
@Component
public class Lager {
	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final CateringCatalog cateringCatalog;
	private final Map<Product, Quantity> productQuantityMap = new HashMap<>();
	private final Map<Product, Quantity> minStockLevels = new HashMap<>();
	private final Map<Product, Money> prices = new HashMap<>();
	private final Set<LagerWatcher> watchers = new HashSet<>();

	/**
	 * constructor for Lager
	 * @param inventory
	 * @param cateringCatalog
	 */
	public Lager(UniqueInventory<UniqueInventoryItem> inventory, CateringCatalog cateringCatalog) {
		Assert.notNull(inventory, "Inventory cannot be null");
		Assert.notNull(cateringCatalog, "Catalog cannot be null");
		this.inventory = inventory;
		this.cateringCatalog = cateringCatalog;
	}

	/**
	 * method that returns a map with Product(Food, Price) as Key and Quantity of the product as Value
	 * @return productQuantityMap
	 */
	public Map<Product, Quantity> getProductQuantityMap() {
		cateringCatalog.findAll().forEach(product -> {
			inventory.findByProduct(product).ifPresent(item -> {
				productQuantityMap.put(product, item.getQuantity());
			});
		});
		return productQuantityMap;
	}

	/**
	 * method that returns for
	 * @param product
	 * Quantity of it
	 * @return productQuantityMap.get(product)
	 */
	public Quantity getProductQuantity(Product product) {
		Assert.notNull(product, "Product cannot be null");
		return productQuantityMap.get(product);
	}

	/**
	 * method that allows to set for
	 * @param product product
	 * @param minQuantity minimal quantity of it
	 */
	public void setMinQuantity(Product product, Quantity minQuantity) {
		Assert.notNull(product, "Product cannot be null");
		Assert.notNull(minQuantity, "Quantity cannot be null");
		minStockLevels.put(product, minQuantity);
	}

	/**
	 * method that returns for
	 * @param product its minimal quantity
	 * @return minStockLevels.get(product)
	 */
	public Quantity getMinQuantity(Product product) {
		Assert.notNull(product, "Product cannot be null");
		return minStockLevels.get(product);
	}

	/**
	 * method that returns a map with Product(Food, Price) as Key and minimal quantity of the product as Value
	 * @return minStockLevels
	 */
	public Map<Product, Quantity> getMinStockLevels() {
		return minStockLevels;
	}

	/**
	 * method that allows to set for
	 * @param product product
	 * @param price its price
	 */
	public void setPrice(Product product, Money price) {
		Assert.notNull(product, "Product cannot be null");
		Assert.notNull(price, "Price cannot be null");
		prices.put(product, price);
	}

	/**
	 * method that returns a price of
	 * @param product product
	 * @return prices.get(product)
	 */
	public Money getPrice(Product product) {
		Assert.notNull(product, "Product cannot be null");
		return prices.get(product);
	}

	/**
	 * method that returns a map with Product(Food, Price) as Key and price of the product as Value
	 * @return prices
	 */
	public Map<Product, Money> getPrices() {
		return prices;
	}

	/**
	 * method that allows to add new product to the lager
	 * @param name name
	 * @param price price
	 * @param min minimal Quantity
	 * @param quantity Quantity
	 * @param sellPrice sell-price of the product
	 */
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

	/**
	 * method that allows to synchronize the productQuantityMap with the inventory
	 * @param inventory inventory
	 * is important for the buyFood() method in the cateringController
	 */
	public void syncWithInventory(@NotNull UniqueInventory<UniqueInventoryItem> inventory) {
		productQuantityMap.clear();
		inventory.findAll().forEach(item -> {
			productQuantityMap.put(item.getProduct(), item.getQuantity()); // Füge aktuelle Daten hinzu
		});
	}

	/**
	 * method that checks if any of the products on lager below their minimal Quantity.
	 * If that is a case, watchers(festivalleiter) will be notified.
	 * A part of the Observer Pattern
	 */
	public void lowStock() {
		for (Map.Entry<Product, Quantity> entry : productQuantityMap.entrySet()) {
			Product product = entry.getKey();
			Quantity quantity = entry.getValue();
			Quantity minQuantity = minStockLevels.get(product);

			if (minQuantity != null && quantity.isLessThan(minQuantity)) {
				notifyWatchers();
			}
		}
	}

	/**
	 * method to notify all the watchers (Subscribers).
	 * part of the Observer Pattern
	 */
	public void notifyWatchers() {
		for (LagerWatcher watcher : watchers) {
			watcher.stockBelowMinimum();
		}
	}

	/**
	 * method to add watcher (Subscriber)
	 * @param watcher watcher
	 * @return watchers.add(watcher)
	 */
	public boolean addWatcher(LagerWatcher watcher) {
		Assert.notNull(watcher, "Watcher cannot be null");
		return watchers.add(watcher);
	}

	/**
	 * method to remove watcher (Subscriber)
	 * @param watcher watcher
	 * @return watchers.remove(watcher)
	 */
	public boolean removeWatcher(LagerWatcher watcher) {
		Assert.notNull(watcher, "Watcher cannot be null");
		return watchers.remove(watcher);
	}

	/**
	 * method that returns set of the all watchers (Subscriber)
	 * @return watchers
	 */
	public Set<LagerWatcher> getWatchers() {
		return watchers;
	}
}
