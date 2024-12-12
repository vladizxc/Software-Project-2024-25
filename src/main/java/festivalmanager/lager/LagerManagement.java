package festivalmanager.lager;


import festivalmanager.catering.CatalogService;
import festivalmanager.catering.Food;
import festivalmanager.catering.InventoryService;
import festivalmanager.festival.Festival;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.util.Assert;
import org.springframework.stereotype.Service;


import java.util.Map;

import static org.salespointframework.core.Currencies.EURO;

@Service
public class LagerManagement {
	private Integer nextId;
	private final LagerRepository lagerRepository;
	private final CatalogService catalogService;
	private final InventoryService inventoryService;

	@Bean
	public LagerManagement lagerManagement() {
		return new LagerManagement(catalogService, inventoryService, lagerRepository);
	}


	public LagerManagement(CatalogService catalogService, InventoryService inventoryService, LagerRepository lagerRepository) {
		Assert.notNull(lagerRepository, "LagerRepository can not be null!");
		this.nextId = 0;
		this.catalogService = catalogService;
		this.inventoryService = inventoryService;
		this.lagerRepository = lagerRepository;
	}

	public Lager createLager(Festival festival) {
		nextId++;
		Lager lager = new Lager(nextId, festival);
		return lagerRepository.save(lager);
	}
	public Lager findLagerById(Integer id) {
		return lagerRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Lager not found!"));
	}
	public void addProductToLager(Integer id, Product product, Quantity quantity, Money price, Quantity minStock) {
		Lager lager = findLagerById(id);
		this.getProductQuantityMap().put(product, quantity);
		lager.getPrices().put(product, price);
		lager.getMinStockLevels().put(product, minStock);
		lagerRepository.save(lager);
	}
	public void updateProductQuantity(Integer id, Product product, Quantity newQuantity) {
		Lager lager = findLagerById(id);
		Map<Product, Quantity> productQuantities = this.getProductQuantityMap();

		if (!productQuantities.containsKey(product)) {
			throw new IllegalArgumentException("Product not found!");
		}
		productQuantities.put(product, newQuantity);
		lagerRepository.save(lager);
	}
	public void updateProductPrice(Integer id, Product product, Money newPrice) {
		Lager lager = findLagerById(id);
		Map<Product, Money> prices = lager.getPrices();

		if (!prices.containsKey(product)) {
			throw new IllegalArgumentException("Product not found!");
		}
		prices.put(product, newPrice);
		lagerRepository.save(lager);
	}
	public void checkAndNotify(Integer id) {
		Lager lager = findLagerById(id);
		lager.lowStock();
	}


	public Map<Product, Quantity> getProductQuantityMap() {
		return inventoryService.getAllProductsWithQuantities();
	}

	public void addNewProduct(Integer id, String name, double price, int min, int quantity, double sellPrice) {
		if(name == null || name.isEmpty()) {
			throw new IllegalArgumentException("Name cannot be null or empty");
		}
		if (price <= 0 || min <= 0 || quantity <= 0 || sellPrice <= 0) {
			throw new IllegalArgumentException("arguments cannot be null or negative");
		}
		Lager lager = findLagerById(id);
		Food food = new Food(name, Money.of(sellPrice, EURO));
		catalogService.saveProduct(food);
		inventoryService.updateProductQuantity(food, quantity);
		lager.setPrice(food, Money.of(price, EURO));
		lager.setMinQuantity(food, Quantity.of(min));
	}
	public void deleteProduct(Integer id, Food product) {
		Lager lager = findLagerById(id);
		catalogService.deleteProduct(product);
	}
}
