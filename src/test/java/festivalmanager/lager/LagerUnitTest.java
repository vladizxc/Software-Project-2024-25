package festivalmanager.lager;

import festivalmanager.catering.CateringCatalog;
import festivalmanager.catering.Food;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.data.util.Streamable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.salespointframework.core.Currencies.EURO;

public class LagerUnitTest {
	@Mock
	private UniqueInventory<UniqueInventoryItem> inventory;

	@Mock
	private CateringCatalog cateringCatalog;

	@Mock
	private Map<Product, Quantity> productQuantityMap = new HashMap<>();

	@Mock
	private Map<Product, Quantity> minStockLevels = new HashMap<>();

	@Mock
	private Map<Product, Money> prices = new HashMap<>();

	private Lager lager;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.initMocks(this);
		lager = new Lager(inventory, cateringCatalog);
	}

	@Test
	@DisplayName("Checks if constructor throws NullpointerException if arguments are null")
	void cunstructorNullpointerException() {
		assertThrows(IllegalArgumentException.class, () -> new Lager(null, cateringCatalog));
		assertThrows(IllegalArgumentException.class, () -> new Lager(inventory, null));
		assertThrows(IllegalArgumentException.class, () -> new Lager(null, null));
	}

	@Test
	@DisplayName("Checks if getProductQuantity throws NullPointerException if arguments are null")
	void getProductQuantityNullPointerException(){
		assertThrows(IllegalArgumentException.class, () -> lager.getProductQuantity(null));
	}

	@Test
	@Disabled
	@DisplayName("Checks if setMinQuantity throws NullPointerException if arguments are null")
	void setMinQuantityNullPointerException(){
		assertThrows(IllegalArgumentException.class, () -> lager.setMinQuantity(null, Quantity.of(10)));
		assertThrows(IllegalArgumentException.class, () -> lager.setMinQuantity(new Food("Dummy", Money.of(10, EURO)), null));
		assertThrows(IllegalArgumentException.class, () -> lager.setMinQuantity(null, null));

	}

	@Test
	@DisplayName("Checks if getMinQuantity throws NullPointerException if arguments are null")
	void getMinQuantityNullPointerException(){
		assertThrows(IllegalArgumentException.class, () -> lager.getMinQuantity(null));
	}

	@Test
	@DisplayName("Checks if getPrice throws NullPointerExceptions if arguments are null")
	void getPriceNullPointerException(){
		assertThrows(IllegalArgumentException.class, () -> lager.getPrice(null));
	}

	@Test
	void setPriceNullPointerException(){
		assertThrows(IllegalArgumentException.class, () -> lager.setPrice(null, Money.of(10, EURO)));
		assertThrows(IllegalArgumentException.class, () -> lager.setPrice(new Food("Dummy", Money.of(10, EURO)), null));
		assertThrows(IllegalArgumentException.class, () -> lager.setPrice(null, null));
	}

	@Test
	void addNewProductNullPointerException1(){
		assertThrows(IllegalArgumentException.class, () -> lager.addNewProduct(null, 0, 0 , 0, 0));
	}

}
