package festivalmanager.lager;


import festivalmanager.accounts.AccountManagement;
import festivalmanager.catering.CatalogService;
import festivalmanager.catering.Food;
import festivalmanager.catering.InventoryService;
import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import jakarta.persistence.ElementCollection;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.util.Assert;
import org.springframework.stereotype.Service;


import java.util.*;

import static festivalmanager.accounts.AccountManagement.UserRole.FESTIVALLEITER;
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

	public Lager createLager(Festival festival) {
		nextId++;
		Lager lager = new Lager(nextId, festival);
		return lagerRepository.save(lager);
	}

	public Lager findLagerById(Integer id) {
		return lagerRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Lager not found!"));
	}

	public void initializeLager(Integer id) {
		Lager lager = findLagerById(id);
		lagerRepository.save(lager);
	}

	public void addProductToLager(Integer id, Product product, Quantity quantity, Money price, Quantity minStock) {
		Lager lager = findLagerById(id);
		lager.getProductQuantityMap().put(product, quantity);
		lager.getPrices().put(product, price);
		lager.getMinStockLevels().put(product, minStock);
		lagerRepository.save(lager);
	}

	public void updateProductQuantity(Integer id, Product product, Quantity newQuantity) {
		Lager lager = findLagerById(id);
		Map<Product, Quantity> productQuantities = lager.getProductQuantityMap();

		if (!productQuantities.containsKey(product)) {
			productQuantities.put(product, Quantity.of(10));
		}
		productQuantities.put(product, newQuantity);
		lagerRepository.save(lager);
	}

	public Quantity getQuantity(Integer id, Product product) {
		Assert.notNull(product, "Product cannot be null");
		Lager lager = findLagerById(id);
		return lager.getProductQuantity(product);
	}

	public Money getPrice(Integer id, Product product) {
		Assert.notNull(product, "Product cannot be null");
		Lager lager = findLagerById(id);
		return lager.getPrice(product);
	}
	public Map<Product, Money> getPrices(Integer id) {
		Lager lager = findLagerById(id);
		return lager.getPrices();
	}

	public void updateProductPrice(Integer id, Product product, Money newPrice) {
		Lager lager = findLagerById(id);
		Map<Product, Money> prices = lager.getPrices();

		if (!prices.containsKey(product)) {
			prices.put(product, Money.of(0.30, EURO));
		}
		prices.put(product, newPrice);
		lagerRepository.save(lager);
	}

	public void checkAndNotify(Integer id) {
		Lager lager = findLagerById(id);
		this.lowStock();
	}

	public Map<Product, Quantity> getProductQuantityMap(Integer id) {
		Lager lager = findLagerById(id);
		return lager.getProductQuantityMap();
	}

	public void addNewProduct(Integer id, String name, double price, int min, int quantity, double sellPrice) {
		if (name == null || name.isEmpty()) {
			throw new IllegalArgumentException("Name cannot be null or empty");
		}
		if (price <= 0 || min <= 0 || quantity <= 0 || sellPrice <= 0) {
			throw new IllegalArgumentException("arguments cannot be null or negative");
		}
		Lager lager = findLagerById(id);
		Food food = new Food(name, Money.of(sellPrice, EURO));
		catalogService.saveProduct(food);
		inventoryService.updateProductQuantity(food, quantity);
		updateProductPrice(id, food, Money.of(price, EURO));
		updateProductQuantity(id, food, Quantity.of(quantity));
		updateMinQuantity(id, food, Quantity.of(min));
	}

	//TODO kann nicht funktionieren
	public void deleteProduct(Integer id, Food product) {
		Lager lager = findLagerById(id);
		catalogService.deleteProduct(product);
	}
	/**
	 * method that allows to set for
	 * @param product product
	 * @param minQuantity minimal quantity of it
	 */
	public void updateMinQuantity(Integer id, Product product, Quantity minQuantity) {
		Assert.notNull(product, "Product cannot be null");
		Assert.notNull(minQuantity, "Quantity cannot be null");
		Lager lager = findLagerById(id);
		Map<Product, Quantity> minStockLevels = lager.getMinStockLevels();
		if (!minStockLevels.containsKey(product)) {
			minStockLevels.put(product, Quantity.of(5));
		}
		lager.getMinStockLevels().put(product, minQuantity);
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

	public Map<Product, Quantity> getMinStockLevels(Integer id) {
		Lager lager = findLagerById(id);
		return lager.getMinStockLevels();
	}
	/**
	 * method that checks if any of the products on lager below their minimal Quantity.
	 * If that is a case, watchers(festivalleiter) will be notified.
	 * A part of the Observer Pattern
	 */
	public void lowStock() {
		for (Map.Entry<Product, Quantity> entry : inventoryService.getAllProductsWithQuantities().entrySet()) {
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
}



