package festivalmanager.lager;

import festivalmanager.catering.CatalogService;
import festivalmanager.catering.CateringCatalog;
import festivalmanager.catering.Food;
import festivalmanager.catering.InventoryService;
import festivalmanager.festival.Festival;
import jakarta.persistence.*;
import org.intellij.lang.annotations.JdkConstants;
import org.javamoney.moneta.Money;
import org.jetbrains.annotations.NotNull;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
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

@Entity
public class Lager {
	@Id
	private int id;
	@ElementCollection
	private final Map<Product, Quantity> productQuantityMap = new HashMap<>();
	@ElementCollection
	private final Map<Product, Quantity> minStockLevels = new HashMap<>();
	@ElementCollection
	private final Map<Product, Money> prices = new HashMap<>();
	private final Set<LagerWatcher> watchers = new HashSet<>();
	@OneToOne(cascade = CascadeType.ALL)
	private Festival festival;

	protected Lager() {

	}

	@Autowired
	public Lager(int id, Festival festival) {
		this.id = id;
		this.festival = festival;

	}

	/**
	 * method that returns a map with Product(Food, Price) as Key and Quantity of the product as Value
	 * @return productQuantityMap
	 */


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

	/**
	 * method that allows to synchronize the productQuantityMap with the inventory
	 * @param inventory inventory
	 * is important for the buyFood() method in the cateringController
	 */
	public void syncWithInventory(@NotNull InventoryService inventoryService) {
		productQuantityMap.clear();
		inventoryService.findAll().forEach(item -> {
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

	public Integer getId() {
		return id;
	}
}
