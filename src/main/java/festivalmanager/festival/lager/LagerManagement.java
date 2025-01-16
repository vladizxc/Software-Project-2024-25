package festivalmanager.festival.lager;


import festivalmanager.festival.accounts.AccountManagement;
import festivalmanager.catering.CatalogService;
import festivalmanager.catering.Food;
import festivalmanager.catering.InventoryService;
import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.util.Assert;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.salespointframework.core.Currencies.EURO;

@Service
public class LagerManagement {
	private Integer nextId;
	private final LagerRepository lagerRepository;
	private final CatalogService catalogService;
	private final InventoryService inventoryService;
	private final Set<LagerWatcher> watchers = new HashSet<>();
	private final Map<Product, Quantity> minStockLevels = new HashMap<>();
	private final Map<Product, Money> prices = new HashMap<>();
	private final AccountManagement accountManagement;
	private final FestivalManagement festivalManagement;

	public LagerManagement(CatalogService catalogService, InventoryService inventoryService, LagerRepository lagerRepository, AccountManagement accountManagement, FestivalManagement festivalManagement) {
		Assert.notNull(lagerRepository, "LagerRepository can not be null!");
		Assert.notNull(catalogService, "CatalogService can not be null!");
		Assert.notNull(inventoryService, "InventoryService can not be null!");
		Assert.notNull(accountManagement, "AccountManagement can not be null!");
		Assert.notNull(festivalManagement, "FestivalManagement can not be null!");
		this.nextId = 0;
		this.catalogService = catalogService;
		this.inventoryService = inventoryService;
		this.lagerRepository = lagerRepository;
		this.accountManagement = accountManagement;
		this.festivalManagement = festivalManagement;
	}

	/**
	 * method that creates a new lager
	 * @param festival festival
	 * @return
	 */
	public Lager createLager(Festival festival) {
		nextId++;
		Lager lager = new Lager(nextId, festival);
		return lagerRepository.save(lager);
	}

	/**
	 * method that returns the lager by its id
	 * @param id id
	 * @return Lager
	 */
	public Lager findLagerById(Integer id) {
		return lagerRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Lager not found!"));
	}

	/**
	 * initializes the lager
	 * @param id
	 */
	public void initializeLager(Integer id) {
		Lager lager = findLagerById(id);
		lagerRepository.save(lager);
	}

	/**
	 * adds a product to the lager
	 * @param id
	 * @param product
	 * @param quantity
	 * @param price
	 * @param minStock
	 */
	public void addProductToLager(Integer id, Product product, Quantity quantity, Money price, Quantity minStock) {
		Lager lager = findLagerById(id);
		lager.getProductQuantityMap().put(product, quantity);
		lager.getPrices().put(product, price);
		lager.getMinStockLevels().put(product, minStock);
		lagerRepository.save(lager);
	}

	/**
	 * updates the productQuantity
	 * @param id
	 * @param productQuantities
	 */
	public void updateProductQuantityMap(Integer id, Map<Product, Quantity> productQuantities) {
		Lager lager = findLagerById(id);
		lager.getProductQuantityMap().putAll(productQuantities);
	}

	/**
	 * method that returns the productQuantityMap from the lager
	 * @param id
	 * @param product
	 * @param newQuantity
	 */
	public void updateProductQuantity(Integer id, Product product, Quantity newQuantity) {
		Lager lager = findLagerById(id);
//		if (!productQuantities.containsKey(product)) {
//			productQuantities.put(product, Quantity.of(0));
//		}
		if(newQuantity.isZeroOrNegative()) {
			throw new IllegalArgumentException("Die Anzahl muss größer als 0 sein!");
		}
		inventoryService.getInventory().findByProduct(product).ifPresent(item -> {
			item.increaseQuantity(newQuantity);
			inventoryService.getInventory().save(item);});

		updateProductQuantityMap(id, inventoryService.getAllProductsWithQuantities());


		double priceOfProduct = lager.getPrice(product).getNumber().doubleValue();
		int newQuantityAsInt = newQuantity.getAmount().intValue();
		double expense = priceOfProduct * newQuantityAsInt;
		lager.setLagerExpenses(expense);
		lagerRepository.save(lager);
	}

	/**
	 * method that returns the quantity of a product
	 * @param id lagerId
	 * @param product product
	 * @return
	 */
	public Quantity getQuantity(Integer id, Product product) {
		Assert.notNull(product, "Product cannot be null");
		Lager lager = findLagerById(id);
		return lager.getProductQuantity(product);
	}

	/**
	 * method that returns the prices of the products
	 * @param id lagerId
	 * @param product product
	 * @return Money
	 */
	public Money getPrice(Integer id, Product product) {
		Assert.notNull(product, "Product cannot be null");
		Lager lager = findLagerById(id);
		return lager.getPrice(product);
	}

	/**
	 * method that returns the prices of the products
	 * @param id lagerId
	 * @return Map<Product, Money>
	 */
	public Map<Product, Money> getPrices(Integer id) {
		Lager lager = findLagerById(id);
		return lager.getPrices();
	}
	/**
	 * method that allows to change the price of the product
	 * @param id lagerId
	 * @param product product
	 * @param newPrice new price
	 */
	public void updateProductPrice(Integer id, Product product, Money newPrice) {
		Lager lager = findLagerById(id);
		Map<Product, Money> prices = lager.getPrices();
		if(newPrice.isLessThanOrEqualTo(Money.of(0, EURO))) {
			throw new IllegalArgumentException("Der Preis muss größer als 0 sein!");
		}
		if (!prices.containsKey(product)) {
			prices.put(product, Money.of(0.30, EURO));
		}
		prices.put(product, newPrice);
		lagerRepository.save(lager);
	}

	/**
	 * method that checks if the product is below the minimal quantity and notifies the watchers
	 * @param id lagerId
	 */
	public void checkAndNotify(Integer id) {
		Lager lager = findLagerById(id);
		this.lowStock(id);
	}

	/**
	 * method that returns the productQuantityMap from the lager
	 * @param id lagerId
	 */
	public Map<Product, Quantity> getProductQuantityMap(Integer id) {
		Lager lager = findLagerById(id);
		return lager.getProductQuantityMap();
	}

	/**
	 * method that allows to add new product to the lager
	 * @param id lagerId
	 * @param name name
	 * @param price price
	 * @param min minimal Quantity
	 * @param quantity quantity
	 * @param sellPrice sell price
	 */

	public void addNewProduct(Integer id, String name, double price, int min, int quantity, double sellPrice) {
		if (name == null || name.isEmpty()) {
			throw new IllegalArgumentException("Name darf nicht leer sein!");
		}
		if (price <= 0 || min <= 0 || quantity <= 0 || sellPrice <= 0) {
			throw new IllegalArgumentException("Werte dürfen nicht negativ oder kleiner als 0 sein!");
		}
		Lager lager = findLagerById(id);
		Food food = new Food(name, Money.of(sellPrice, EURO));
		catalogService.saveProduct(food);
		inventoryService.createNewInventoryItem(food, Quantity.of(quantity));
		updateProductPrice(id, food, Money.of(price, EURO));
		updateProductQuantityMap(id, inventoryService.getAllProductsWithQuantities());
		updateMinQuantity(id, food, Quantity.of(min));
	}

	/**
	 * method that allows to set the minimum quantity of a product
	 * @param product product
	 * @param minQuantity minimal quantity of it
	 */
	public void updateMinQuantity(Integer id, Product product, Quantity minQuantity) {
		Assert.notNull(product, "Product cannot be null");
		Assert.notNull(minQuantity, "Quantity cannot be null");
		if(minQuantity.isZeroOrNegative()) {
			throw new IllegalArgumentException("Die Anzahl muss größer als 0 sein!");
		}
		Lager lager = findLagerById(id);
		Map<Product, Quantity> minStockLevels = lager.getMinStockLevels();
		if (!minStockLevels.containsKey(product)) {
			minStockLevels.put(product, Quantity.of(5));
		}
		lager.getMinStockLevels().put(product, minQuantity);
		checkAndNotify(id);
		lagerRepository.save(lager);
	}

	/**
	 * method that returns for
	 * @param product its minimal quantity
	 * @return minStockLevels.get(product)
	 */
	public Quantity getMinQuantity(Integer id, Product product) {
		Assert.notNull(product, "Product cannot be null");
		Lager lager = findLagerById(id);
		return lager.getMinStockLevels().get(product);
	}

	/**
	 * method that returns a map with Product(Food, Price) as Key and minimal quantity of the product as Value
	 * @param id lagerId
	 * @return
	 */
	public Map<Product, Quantity> getMinStockLevels(Integer id) {
		Lager lager = findLagerById(id);
		return lager.getMinStockLevels();
	}
	/**
	 * method that checks if any of the products on lager below their minimal Quantity.
	 * If that is a case, watchers(festivalleiter) will be notified.
	 * A part of the Observer Pattern
	 */
	public void lowStock(Integer id) {
		Lager lager = findLagerById(id);
		for (Map.Entry<Product, Quantity> entry : lager.getProductQuantityMap().entrySet()) {
			Product product = entry.getKey();
			Quantity quantity = entry.getValue();
			Quantity minQuantity = lager.getMinStockLevels().get(product);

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
	 *
	 * @param watcher watcher
	 * @return watchers.add(watcher)
	 */
	public boolean addWatcher(LagerWatcher watcher) {
		Assert.notNull(watcher, "Watcher cannot be null");
		return watchers.add(watcher);
	}

	/**
	 * method to remove watcher (Subscriber)
	 *
	 * @param watcher watcher
	 * @return watchers.remove(watcher)
	 */
	public boolean removeWatcher(LagerWatcher watcher) {
		Assert.notNull(watcher, "Watcher cannot be null");
		return watchers.remove(watcher);
	}

	/**
	 * method that returns set of the all watchers (Subscriber)
	 *
	 * @return watchers
	 */
	public Set<LagerWatcher> getWatchers() {
		return watchers;
	}

	/**
	 * method to get all Lager to wich the leiter was assigned
	 * @return list with lager
	 */
	public List<Lager> getLagerByLeiterId(){
		Long leiterId = accountManagement.getAuthenticatedUserId();

		List<Integer> allLagerId = festivalManagement.findLagerIdsByLeiterId(leiterId);

		List<Lager> allLager = new ArrayList<>();
		for(Integer id : allLagerId){
			Lager lager = findLagerById(id);
			allLager.add(lager);
		}
		return allLager;
	}

	/**
	 * getter for lager expenses of the lager
	 * @param id
	 * @return lager expenses
	 */
	public double getCateringExpenses(int id){
		Lager lager = findLagerById(id);
		return lager.getLagerExpenses();
	}

	/**
	 * getter for catering revenue of the lager
	 * @param id
	 * @return catering revenue
	 */
	public double getCateringRevenue(int id){
		Lager lager = findLagerById(id);
		return lager.getCateringRevenue();
	}

	/**
	 * getter for catering profit
	 * @param id
	 * @return catering profit
	 */
	public double getCateringProfit(int id){
		Lager lager = findLagerById(id);
		double lagerExpenses = lager.getLagerExpenses();
		double cateringRevenue = lager.getCateringRevenue();
		return cateringRevenue - lagerExpenses;
	}

	/**
	 * method to synchronize lager with the inventory
	 * @param id
	 */
	public void syncWithInventory(Integer id) {
		Lager lager = findLagerById(id);
		lager.getProductQuantityMap().clear();
		UniqueInventory<UniqueInventoryItem> inventory = inventoryService.getInventory();
		inventory.findAll().forEach(item -> {
			lager.getProductQuantityMap().put(item.getProduct(), item.getQuantity());
		});
	}

	/**
	 * getter for lager repository
	 * @return lager repository
	 */
	public LagerRepository getLagerRepository() {
		return lagerRepository;
	}
}



