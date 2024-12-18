package festivalmanager.festival.lager;

import festivalmanager.catering.CatalogService;
import festivalmanager.catering.Food;
import festivalmanager.catering.InventoryService;
import festivalmanager.festival.lager.Lager;
import festivalmanager.festival.lager.LagerManagement;
import festivalmanager.festival.lager.LagerWatcher;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.salespointframework.core.Currencies.EURO;
@SpringBootTest
@Transactional
public class LagerUnitTest {


	@Autowired
	private LagerManagement lagerManagement;
	@Autowired
	private InventoryService inventoryService;
	@Autowired
	private CatalogService catalogService;
	Lager lager;

	@BeforeEach
	void setUp() {
		lager = lagerManagement.findLagerById(1);
	}

	@Test
	void testLagerConstructor_FestivalIsNull() {
		Executable executable = () -> new Lager(1, null);
		assertThrows(IllegalArgumentException.class, executable, "Festival must not be null");
	}

	@Test
	void testLagerConstructor_IDIsNull() {
		Executable executable = () -> new Lager(0, null);
		assertThrows(IllegalArgumentException.class, executable, "Id must not be null");
	}

	@Test
	void testLagerConstructor_validArguments() {
		assertNotNull(lager);
	}

	//test disabled because map is not empty after initializer
	@Test
	@Disabled
	void testGetProductQuantityMap_emptyMap() {
		Map<Product, Quantity> result = lagerManagement.getProductQuantityMap(1);
		assertNotNull(result);
		assertTrue(result.isEmpty());
	}

	@Test
	void testGetProductQuantityMap() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalogService.saveProduct(food);
		long productCount = catalogService.getAllProducts().stream().count();
		UniqueInventoryItem item = new UniqueInventoryItem(food, Quantity.of(10));
		lagerManagement.updateProductQuantity(1, item.getProduct(), Quantity.of(10));

		Map<Product, Quantity> result = lagerManagement.getProductQuantityMap(1);

		assertNotNull(result);
		assertEquals(productCount, result.size());
		assertEquals(Quantity.of(10), result.get(food));

	}

	@Test
	void testGetProductQuantity_productIsNull() {
		assertThrows(IllegalArgumentException.class, () -> lager.getProductQuantity(null));
	}

	@Test
	void testGetProductQuantity_productIsValid() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalogService.saveProduct(food);
		UniqueInventoryItem item = new UniqueInventoryItem(food, Quantity.of(10));
		inventoryService.getInventory().save(item);
		inventoryService.updateProductQuantity(item.getProduct(), 1);
		lager.syncWithInventory(inventoryService);

		assertNotNull(lager.getProductQuantity(food));
	}

	@Test
	void testGetProductQuantity_productNotFound() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		Quantity result = lager.getProductQuantity(food);
		assertNull(result);
	}

	@Test
	void testSetMinQuantity_productIsNull() {
		assertThrows(IllegalArgumentException.class, () -> lager.setMinQuantity(null, Quantity.of(10)));
	}

	@Test
	void testSetMinQuantity_quantityIsNull() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		assertThrows(IllegalArgumentException.class, () -> lager.setMinQuantity(food, null));
	}

	@Test
	void testSetMinQuantity_validArguments() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		lager.setMinQuantity(food, Quantity.of(5));
		Quantity resultQuantity = lager.getMinQuantity(food);
		assertEquals(Quantity.of(5), resultQuantity);
	}

	@Test
	void testGetMinQuantity_productIsNull() {
		assertThrows(IllegalArgumentException.class, () -> lager.getMinQuantity(null));
	}

	@Test
	void testGetMinQuantity_productIsValid() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		lager.setMinQuantity(food, Quantity.of(5));
		Quantity resultQuantity = lager.getMinQuantity(food);
		assertEquals(Quantity.of(5), resultQuantity);
	}

	@Test
	void testSetMinQuantity_productNotInMinStockLevels() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		Quantity result = lager.getMinQuantity(food);
		assertNull(result);
	}

	@Test
	void testGetMinStockLevels_isEmpty() {
		Map<Product, Quantity> result = lagerManagement.getMinStockLevels(1);
		assertNotNull(result);
	}

	@Test
	void testGetMaxStockLevels_notEmpty() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		lager.setMinQuantity(food, Quantity.of(5));
		Map<Product, Quantity> result = lagerManagement.getMinStockLevels(1);
		assertNotNull(result);
		assertFalse(result.isEmpty());
	}

	@Test
	void testSetPrice_productIsNull() {
		assertThrows(IllegalArgumentException.class, () -> lager.setPrice(null, Money.of(10, EURO)));
	}

	@Test
	void testSetPrice_priceIsNull() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		assertThrows(IllegalArgumentException.class, () -> lager.setPrice(food, null));
	}

	@Test
	void testSetPrice_validArguments() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		lager.setPrice(food, Money.of(5, EURO));
		Money result = lagerManagement.getPrice(1, food);
		assertEquals(Money.of(5, EURO), result);
	}

	@Test
	void testGetPrice_productIsNull() {
		assertThrows(IllegalArgumentException.class, () -> lagerManagement.getPrice(1,null));
	}

	@Test
	void testGetPrice_productIsValid() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		lager.setPrice(food, Money.of(5, EURO));
		Money result = lagerManagement.getPrice(1, food);
		assertEquals(Money.of(5, EURO), result);
	}

	@Test
	void testGetPrice_productNotFound() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		Money result = lagerManagement.getPrice(1, food);
		assertNull(result);
	}

	@Test
	void testGetPrices_isEmpty() {
		lagerManagement.getPrices(1);
		assertNotNull(lagerManagement.getPrices(1));
	}

	@Test
	void testGetPrices_isNotEmpty() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		lager.setPrice(food, Money.of(5, EURO));
		Map<Product, Money> result = lagerManagement.getPrices(1);
		assertNotNull(result);
		assertFalse(result.isEmpty());
	}

	@Test
	void testAddNewProduct_emptyString() {
		assertThrows(IllegalArgumentException.class, () -> lagerManagement.addNewProduct(1, null, 1, 1, 1, 1));
	}

	@Test
	void testAddNewProduct_negativeArguments() {
		assertThrows(IllegalArgumentException.class, () -> lagerManagement.addNewProduct(1, "Dummy", -1, -1, -1, -1));
	}

	@Test
	void testAddNewProduct_zeroArguments() {
		assertThrows(IllegalArgumentException.class, () -> lagerManagement.addNewProduct(1, "Dummy", 0, 0, 0, 0));
	}

	@Test
	void testAddNewProduct_validArguments() {
		int productCount = lagerManagement.getProductQuantityMap(1).size();
		int priceCount = lagerManagement.getPrices(1).size();
		int stockLevelCount = lagerManagement.getMinStockLevels(1).size();

		lagerManagement.addNewProduct(1,"Dummy",1, 1, 1, 1);

		assertEquals(productCount + 1, lagerManagement.getProductQuantityMap(1).size(), "Product quantity map should contain one more product.");
		assertEquals(priceCount+ 1, lagerManagement.getPrices(1).size(), "Prices map should contain one product.");
		assertEquals(stockLevelCount + 1, lagerManagement.getMinStockLevels(1).size(), "Min stock levels should contain one product.");

		Product addedProduct = lagerManagement.getProductQuantityMap(1)
			.keySet()
			.stream()
			.filter(product -> product.getName().equals("Dummy"))
			.iterator().next();
		assertEquals("Dummy", addedProduct.getName());
		assertEquals(Quantity.of(1), lager.getProductQuantity(addedProduct));
		assertEquals(Money.of(1, EURO), lagerManagement.getPrice(1, addedProduct));
		assertEquals(Quantity.of(1), lager.getMinQuantity(addedProduct));
	}


	@Test
	void testSyncWithInventory_validArguments() {
		inventoryService.getAllProductsWithQuantities().keySet().forEach(inventoryService::removeProduct);
		Food food = new Food("Dummy", Money.of(1, EURO));
		catalogService.saveProduct(food);
		UniqueInventoryItem item = new UniqueInventoryItem(food, Quantity.of(10));
		inventoryService.getInventory().save(item);
		inventoryService.updateProductQuantity(item.getProduct(), 10);

		lager.syncWithInventory(inventoryService);
		System.out.println(inventoryService.findAll().stream().count());
		Map<Product, Quantity> result = lagerManagement.getProductQuantityMap(1);
		assertEquals(1, result.size());
		assertEquals(Quantity.of(20), result.get(food));
	}


	@Test
	void testNotifyWatchers() {

		class TestLagerWatcher implements LagerWatcher {
			private boolean notified = false;

			@Override
			public void stockBelowMinimum() {
				notified = true;
			}

			public boolean isNotified() {
				return notified;
			}
		}

		TestLagerWatcher watcher1 = new TestLagerWatcher();
		TestLagerWatcher watcher2 = new TestLagerWatcher();

		lagerManagement.addWatcher(watcher1);
		lagerManagement.addWatcher(watcher2);

		lagerManagement.notifyWatchers();

		assertTrue(watcher1.isNotified());
		assertTrue(watcher2.isNotified());
	}

	@Test
	void testAddWatcher_watcherIsNull(){
		assertThrows(IllegalArgumentException.class, () -> lagerManagement.addWatcher(null));
	}

	@Test
	void testAddWatcher_validWatcher(){
		class TestLagerWatcher implements LagerWatcher {
			private boolean notified = false;

			@Override
			public void stockBelowMinimum() {
				notified = true;
			}

			public boolean isNotified() {
				return notified;
			}
		}
		int watcherCount = lagerManagement.getWatchers().size();
		TestLagerWatcher watcher1 = new TestLagerWatcher();
		lagerManagement.addWatcher(watcher1);
		assertNotNull(lagerManagement.getWatchers());
		assertEquals(watcherCount + 1, lagerManagement.getWatchers().size());
	}

	@Test
	void testRemoveWatcher_watcherIsNull(){
		assertThrows(IllegalArgumentException.class, () -> lagerManagement.addWatcher(null));
	}

	@Test
	void testRemoveWatcher_validWatcher(){
		class TestLagerWatcher implements LagerWatcher {
			private boolean notified = false;

			@Override
			public void stockBelowMinimum() {
				notified = true;
			}

			public boolean isNotified() {
				return notified;
			}
		}
		TestLagerWatcher watcher1 = new TestLagerWatcher();
		lagerManagement.addWatcher(watcher1);
		assertNotNull(lagerManagement.getWatchers());
		int watcherCount = lagerManagement.getWatchers().size();

		lagerManagement.removeWatcher(watcher1);
		assertNotNull(lagerManagement.getWatchers());
		assertEquals(watcherCount - 1, lagerManagement.getWatchers().size());
	}

	//test disabled because not empty after initializer
	@Test
	@Disabled
	void testGetWatchers_isEmpty() {
		lagerManagement.getWatchers();
		assertNotNull(lagerManagement.getWatchers());
		assertEquals(0, lagerManagement.getWatchers().size());
	}

	@Test
	void testGetWatchers_isNotEmpty() {
		class TestLagerWatcher implements LagerWatcher {
			private boolean notified = false;

			@Override
			public void stockBelowMinimum() {
				notified = true;
			}

			public boolean isNotified() {
				return notified;
			}
		}
		TestLagerWatcher watcher1 = new TestLagerWatcher();
		lagerManagement.addWatcher(watcher1);
		assertNotNull(lagerManagement.getWatchers());
		assertFalse(lagerManagement.getWatchers().isEmpty());
	}
}
