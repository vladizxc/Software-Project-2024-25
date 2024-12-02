package festivalmanager.cateringstand;

import static org.hamcrest.Matchers.hasItems;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.salespointframework.core.Currencies.EURO;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;


import festivalmanager.catering.CateringCatalog;
import festivalmanager.catering.Food;
import festivalmanager.cateringstand.CateringController;
import festivalmanager.lager.Lager;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.util.Streamable;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class CateringControllerUnitTest {
	@Mock
	private CateringCatalog mockCatalog;

	@Mock
	private UniqueInventory<UniqueInventoryItem> mockInventory;

	@Mock
	private OrderManagement<Order> orderManagement;

	@Mock
	private UserAccountManagement userAccountManagement;

	@Mock
	private Lager lager;

	@InjectMocks
	private CateringController cateringController;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		cateringController = new CateringController(mockCatalog, mockInventory, orderManagement, userAccountManagement, lager);
		mockMvc = MockMvcBuilders.standaloneSetup(cateringController).build();
	}

	@Test
	void cateringControllerTest() throws Exception {
		when(mockCatalog.findAll()).thenReturn(Streamable.empty());
		mockMvc.perform(get("/cart")).andExpect(status().isOk());
	}

	@Test
	@DisplayName("Checks if constructor throws NullPointerException if one if the parameter is null")
	void constructorTest(){
		assertThrows(IllegalArgumentException.class, () -> new CateringController(null, null, null, null, null));
		assertThrows(IllegalArgumentException.class, () -> new CateringController(mockCatalog, null, null, null, null));
		assertThrows(IllegalArgumentException.class, () -> new CateringController(null, mockInventory, null, null, null));
		assertThrows(IllegalArgumentException.class, () -> new CateringController(null, null, orderManagement, null, null));
		assertThrows(IllegalArgumentException.class, () -> new CateringController(null, null, null, userAccountManagement, null));
		assertThrows(IllegalArgumentException.class, () -> new CateringController(null, null, null, null, lager));
	}
	//TODO bearbeiten
	@Test
	@Disabled
	void cateringTest() throws Exception {
		Food bratwurst = new Food("Bratwurst", Money.of(4.99, EURO));
		Food crepe = new Food("Crêpe", Money.of(5.99, EURO));
		when(mockCatalog.findAll()).thenReturn(Streamable.of(bratwurst, crepe));

		UniqueInventoryItem item1 = new UniqueInventoryItem(bratwurst, Quantity.of(10));
		UniqueInventoryItem item2 = new UniqueInventoryItem(bratwurst, Quantity.of(10));
		when(mockInventory.findByProduct(bratwurst)).thenReturn(Optional.of(item1));
		when(mockInventory.findByProduct(crepe)).thenReturn(Optional.of(item2));

		mockMvc.perform(get("/cart")).
				andExpect(status().isOk()).
				andExpect(view().name("festivalmanager/catering")).
				andExpect(model().attributeExists("catalog")).
				andExpect(model().attributeExists("productsQuantities")).
				andExpect(model().attribute("catalog", hasItems(bratwurst, crepe)));
	}


	@Test
	@DisplayName("Checks if product added to cart / amount 2")
	void addFoodTest1() throws Exception {
		Food food = new Food("Bratwurst", Money.of(4.99, EURO));
		when(mockCatalog.findById(any())).thenReturn(Optional.of(food));

		Cart cart = new Cart();

		mockMvc.perform(post("/cart/add").
				param("pid", "12345").
				param("number", "2").
				sessionAttr("cart", cart)).
			andExpect(status().is3xxRedirection()).
			andExpect(redirectedUrl("/cart"));

		verify(mockCatalog, times(1)).findById(any());
		assertEquals(2, cart.getNumberOfItems());
	}

	@Test
	@DisplayName("Checks if product added to cart if number is zero")
	void addFoodTest2() throws Exception {
		Food food = new Food("Bratwurst", Money.of(4.99, EURO));
		when(mockCatalog.findById(any())).thenReturn(Optional.of(food));

		Cart cart = new Cart();

		mockMvc.perform(post("/cart/add").
				param("pid", "12345").
				param("number", "0").
				sessionAttr("cart", cart)).
			andExpect(status().is3xxRedirection()).
			andExpect(redirectedUrl("/cart"));

		verify(mockCatalog, times(1)).findById(any());
		assertEquals(1, cart.getNumberOfItems());
	}

	@Test
	@DisplayName("Checks if product added to cart if number is negative")
	void addFoodTest3() throws Exception {
		Food food = new Food("Bratwurst", Money.of(4.99, EURO));
		when(mockCatalog.findById(any())).thenReturn(Optional.of(food));

		Cart cart = new Cart();

		mockMvc.perform(post("/cart/add").
				param("pid", "12345").
				param("number", "-1").
				sessionAttr("cart", cart)).
			andExpect(status().is3xxRedirection()).
			andExpect(redirectedUrl("/cart"));

		verify(mockCatalog, times(1)).findById(any());
		assertEquals(1, cart.getNumberOfItems());
	}

	@Test
	@DisplayName("Checks if product added to cart if number is greater than 5")
	void addFoodTest4() throws Exception {
		Food food = new Food("Bratwurst", Money.of(4.99, EURO));
		when(mockCatalog.findById(any())).thenReturn(Optional.of(food));

		Cart cart = new Cart();

		mockMvc.perform(post("/cart/add").
				param("pid", "12345").
				param("number", "6").
				sessionAttr("cart", cart)).
			andExpect(status().is3xxRedirection()).
			andExpect(redirectedUrl("/cart"));

		verify(mockCatalog, times(1)).findById(any());
		assertEquals(1, cart.getNumberOfItems());
	}

	//TODO: Beenden
	@Test
	@DisplayName("Checks if after deleting redirects to cart")
	void removeFoodTest() throws Exception {
		Cart cart = new Cart();
		Food food = new Food("Bratwurst", Money.of(4.99, EURO));
		cart.addOrUpdateItem(food, Quantity.of(10));
		mockMvc.perform(post("/cart/remove").
				param("pid", "123").
				sessionAttr("cart", cart)).
			andExpect(status().is3xxRedirection()).
			andExpect(redirectedUrl("/cart"));

	}


	@Test
	@DisplayName("Checks if after deleting redirects to cart")
	void removeAllFoodTest() throws Exception {
		Cart cart = new Cart();

		mockMvc.perform(post("/cart/remove-all").
				sessionAttr("cart", cart)).
			andExpect(status().is3xxRedirection()).
			andExpect(redirectedUrl("/cart"));

		assertEquals(0, cart.getNumberOfItems());
	}

	//TODO: Beenden
	@Test
	@DisplayName("Checks if quantity updated right")
	void updateCartTest1() throws Exception {
		Cart cart = new Cart();
		Food food = new Food("Bratwurst", Money.of(4.99, EURO));
		Product.ProductIdentifier productId = food.getId();
		cart.addOrUpdateItem(food, Quantity.of(2));

		mockMvc.perform(post("/cart/update").
				param("pid", productId.toString()).
				param("number", "2").
				sessionAttr("cart", cart)).
			andExpect(status().is3xxRedirection()).
			andExpect(redirectedUrl("/cart"));


	}

	//TODO buyFoodTests implementieren

}