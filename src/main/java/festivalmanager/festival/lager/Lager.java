package festivalmanager.festival.lager;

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
	@ElementCollection
	private final Map<Product, Integer> soldProducts = new HashMap<>();
	@ElementCollection
	private final Map<Product, Integer> boughtProducts = new HashMap<>();

	@OneToOne(cascade = CascadeType.ALL)
	private Festival festival;
	private double lagerExpenses;
	private double cateringRevenue;

	protected Lager() {

	}

	@Autowired
	public Lager(int id, Festival festival) {
		Assert.notNull(festival, "Festival must not be null");
		this.id = id;
		this.festival = festival;
		this.lagerExpenses = 0;
		this.cateringRevenue = 0;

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
	 * method that allows to synchronize the productQuantityMap with the inventory
	 * @param inventoryService inventoryService
	 * is important for the buyFood() method in the cateringController
	 */
	public void syncWithInventory(@NotNull InventoryService inventoryService) {
		productQuantityMap.clear();
		inventoryService.findAll().forEach(item -> {
			productQuantityMap.put(item.getProduct(), item.getQuantity()); // Füge aktuelle Daten hinzu
		});


	}

	/**
	 * a method to get buy-price of the product
	 * @param product
	 * @return a number in money
	 */
	public Money getPrice(Product product){
		Assert.notNull(product, "Product cannot be null");
		return prices.get(product);
	}

	/**
	 * a method to get products with their current quantities
	 * @return map product-quantity
	 */
	public Map<Product, Quantity> getProductQuantityMap() {
		return productQuantityMap;
	}

	/**
	 * a method to get products with their buy prices
	 * @return map product-money
	 */
	public Map<Product, Money> getPrices() {
		return prices;
	}

	/**
	 * a method to get products with their minimal quantities
	 * @return map product-quantity
	 */
	public Map<Product, Quantity> getMinStockLevels() {
		return minStockLevels;
	}

	/**
	 * getter for lager id
	 * @return int id
	 */
	public Integer getId() {
		return this.id;
	}

	/**
	 * method to get quantity of product
	 * @param product
	 * @return quantity
	 */
	public Quantity getQuantity(Product product){
		return productQuantityMap.get(product);
	}

	/**
	 * method to update the sold-product-map: counts how many products were sold
	 * @param product
	 * @param quantity
	 */
	public void updateSoldProducts(Product product, Quantity quantity) {
		int oldAmount = 0;
		if (soldProducts.containsKey(product)) {
			oldAmount = soldProducts.get(product);
			int newAmount = oldAmount + quantity.getAmount().intValue();
			this.soldProducts.put(product, newAmount);
		};
		int newAmount = oldAmount + quantity.getAmount().intValue();
		this.soldProducts.put(product, newAmount);
	}

	/**
	 * method to get all sold products with amount
	 * @return map product-amount
	 */
	public Map<Product, Integer> getSoldProducts() {
		return soldProducts;
	}

	/**
	 * method to update bought-products-map: counts how many products were bought for lager
	 * @param product
	 * @param number
	 */
	public void updateBoughtProducts(Product product, int number) {
		int oldAmount = 0;
		if (boughtProducts.containsKey(product)) {
			oldAmount = boughtProducts.get(product);
			int newAmount = oldAmount + number;
			this.boughtProducts.put(product, newAmount);
		};
		int newAmount = oldAmount + number;
		this.boughtProducts.put(product, newAmount);
	}

	/**
	 * method to get all bought products with amount
	 * @return map product-amount
	 */
	public Map<Product, Integer> getBoughtProducts() {
		return boughtProducts;
	}

	/**
	 * setter for lager expenses
	 * @param lagerExpenses
	 */
	public void setLagerExpenses(double lagerExpenses) {
		this.lagerExpenses += lagerExpenses;
	}

	/**
	 * getter for lager expenses
	 * @return lager expenses
	 */
	public double getLagerExpenses() {
		return lagerExpenses;
	}

	/**
	 * setter for catering revenue
	 * @param cateringRevenue
	 */
	public void setCateringRevenue(double cateringRevenue) {
		this.cateringRevenue += cateringRevenue;
	}

	/**
	 * getter for catering revenue
	 * @return catering revenue
	 */
	public double getCateringRevenue() {
		return cateringRevenue;
	}
}


