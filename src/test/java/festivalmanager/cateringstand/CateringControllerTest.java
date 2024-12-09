package festivalmanager.cateringstand;

import festivalmanager.catering.CateringCatalog;
import festivalmanager.catering.Food;
import festivalmanager.lager.Lager;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.salespointframework.core.Currencies.EURO;

@SpringBootTest
@Transactional
public class CateringControllerTest {

	@Autowired
	private CateringCatalog catalog;

	@Autowired
	private UniqueInventory<UniqueInventoryItem> inventory;

	@Autowired
	private Lager lager;

	@Autowired
	private OrderManagement<Order> orderManagement;

	@Autowired
	private UserAccountManagement userAccountManagement;

	@Autowired
	private CateringController controller;

	@BeforeEach
	void setUp() {
		controller.initializeCart();
	}

	@Test
	void testCateringController_catalogIsNull() {
		assertThrows(IllegalArgumentException.class, () -> new CateringController(null, inventory, orderManagement, userAccountManagement, lager));
	}

	@Test
	void testCateringController_inventoryIsNull() {
		assertThrows(IllegalArgumentException.class, () -> new CateringController(catalog, null, orderManagement, userAccountManagement, lager));
	}

	@Test
	void testCateringController_orderManagementIsNull() {
		assertThrows(IllegalArgumentException.class, () -> new CateringController(catalog, inventory, null, userAccountManagement, lager));
	}

	@Test
	void testCateringController_userAccountManagementIsNull() {
		assertThrows(IllegalArgumentException.class, () -> new CateringController(catalog, inventory, orderManagement, null, lager));
	}

	@Test
	void testCateringController_lagerIsNull() {
		assertThrows(IllegalArgumentException.class, () -> new CateringController(catalog, inventory, orderManagement, null, lager));
	}

	@Test
	void testCatering() {
		Model model = new ExtendedModelMap();

		String returnedView = controller.catering(model, new Cart());

		Assertions.assertNotNull(returnedView);
		Assertions.assertTrue(model.containsAttribute("catalog"));
		Assertions.assertTrue(model.containsAttribute("productsQuantities"));
		Assertions.assertEquals("catering", returnedView);
	}

	@Test
	void testAddFood_productIdIsNull() {
		assertThrows(IllegalArgumentException.class, () -> controller.addFood(null, 1, new Cart()));
	}

	@Test
	void testAddFood_negativQuantity() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalog.save(food);
		Cart cart = new Cart();

		String returnedView = controller.addFood(food.getId(), -1, cart );
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals(Quantity.of(1), cart.getQuantity(food.getId()));
		Assertions.assertEquals("redirect:/cart", returnedView);
	}

	@Test
	void testAddFood_zeroQuantity() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalog.save(food);
		Cart cart = new Cart();

		String returnedView = controller.addFood(food.getId(), 0, cart );
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals(Quantity.of(1), cart.getQuantity(food.getId()));
		Assertions.assertEquals("redirect:/cart", returnedView);
	}

	@Test
	void testAddFood_QuantityGreaterThanFive() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalog.save(food);
		Cart cart = new Cart();

		String returnedView = controller.addFood(food.getId(), 6, cart );
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals(Quantity.of(1), cart.getQuantity(food.getId()));
		Assertions.assertEquals("redirect:/cart", returnedView);
	}

	@Test
	void testAddFood_validQuantity() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalog.save(food);
		Cart cart = new Cart();

		String returnedView = controller.addFood(food.getId(), 2, cart );
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals(Quantity.of(2), cart.getQuantity(food.getId()));
		Assertions.assertEquals("redirect:/cart", returnedView);
	}

	@Test
	void testRemoveFood_productIdIsNull() {
		assertThrows(IllegalArgumentException.class, () -> controller.removeFood(null, new Cart()));
	}

	@Test
	void testRemoveFood_validProductId() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalog.save(food);
		Cart cart = new Cart();
		cart.addOrUpdateItem(food, Quantity.of(1));


		Assertions.assertEquals(1, cart.getNumberOfItems());
		String returnedView = controller.removeFood(cart.stream().findFirst().orElseThrow().getId(), cart);
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals(0, cart.getNumberOfItems());
		Assertions.assertEquals("redirect:/cart", returnedView);
	}

	@Test
	void removeAllFood() {
		Food food1 = new Food("Dummy1", Money.of(10, EURO));
		Food food2 = new Food("Dummy2", Money.of(10, EURO));
		catalog.save(food1);
		catalog.save(food2);
		Cart cart = new Cart();
		controller.addFood(food1.getId(),1, cart);
		controller.addFood(food2.getId(),1, cart);

		Assertions.assertEquals(2, cart.getNumberOfItems());

		String returnedView = controller.removeAllFood(cart);
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals(0, cart.getNumberOfItems());
		Assertions.assertEquals("redirect:/cart", returnedView);
	}

	@Test
	void testUpdateCart_productIdIsNull() {
		Cart cart = new Cart();
		assertThrows(IllegalArgumentException.class, () -> controller.updateCart(null, 1, cart) );
	}

	@Test
	void testUpdateCart_negativQuantity() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalog.save(food);
		Cart cart = new Cart();
		cart.addOrUpdateItem(food, Quantity.of(1));
		assertEquals(Quantity.of(1), cart.getQuantity(food.getId()));

		String returnedView = controller.updateCart(cart.stream().findFirst().orElseThrow().getId(), -1, cart);
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals(Quantity.of(1), cart.getQuantity(food.getId()));
		Assertions.assertEquals("redirect:/cart", returnedView);
	}

	@Test
	void testUpdateCart_QuantityIsZero() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalog.save(food);
		Cart cart = new Cart();
		cart.addOrUpdateItem(food, Quantity.of(1));
		assertEquals(Quantity.of(1), cart.getQuantity(food.getId()));

		String returnedView = controller.updateCart(cart.stream().findFirst().orElseThrow().getId(), 0, cart);
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals(Quantity.of(0), cart.getQuantity(food.getId()));
		Assertions.assertEquals("redirect:/cart", returnedView);
	}

	@Test
	void testUpdateCart_QuantityGreaterThanFive() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalog.save(food);
		Cart cart = new Cart();
		cart.addOrUpdateItem(food, Quantity.of(1));
		assertEquals(Quantity.of(1), cart.getQuantity(food.getId()));

		String returnedView = controller.updateCart(cart.stream().findFirst().orElseThrow().getId(), 6, cart);
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals(Quantity.of(1), cart.getQuantity(food.getId()));
		Assertions.assertEquals("redirect:/cart", returnedView);
	}

	@Test
	void testUpdateCart_increaseQuantity() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalog.save(food);
		Cart cart = new Cart();
		cart.addOrUpdateItem(food, Quantity.of(1));
		assertEquals(Quantity.of(1), cart.getQuantity(food.getId()));

		String returnedView = controller.updateCart(cart.stream().findFirst().orElseThrow().getId(), 3, cart);
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals(Quantity.of(3), cart.getQuantity(food.getId()));
		Assertions.assertEquals("redirect:/cart", returnedView);
	}

	@Test
	void testUpdateCart_decreaseQuantity() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalog.save(food);
		Cart cart = new Cart();
		cart.addOrUpdateItem(food, Quantity.of(3));
		assertEquals(Quantity.of(3), cart.getQuantity(food.getId()));

		String returnedView = controller.updateCart(cart.stream().findFirst().orElseThrow().getId(), 1, cart);
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals(Quantity.of(1), cart.getQuantity(food.getId()));
		Assertions.assertEquals("redirect:/cart", returnedView);
	}

	//TODO tests für BuyFood()
}
