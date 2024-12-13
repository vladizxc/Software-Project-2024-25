package festivalmanager.lager;

import festivalmanager.catering.CatalogService;
import festivalmanager.catering.CateringCatalog;
import festivalmanager.catering.Food;
import festivalmanager.catering.InventoryService;
import festivalmanager.cateringstand.CateringController;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.salespointframework.core.Currencies.EURO;

@SpringBootTest
@Transactional
public class LagerControllerTest {

	@Autowired
	private LagerManagement lagerManagement;
	@Autowired
	private InventoryService inventoryService;

	@Autowired
	private CatalogService catalogService;

	@Autowired
	private LagerController controller;

	@BeforeEach
	void setUp() {
		Lager lager = lagerManagement.findLagerById(1);

	}

	@Test
	void testLagerController_inventoryServiceIsNull() {
		assertThrows(IllegalArgumentException.class, () -> new LagerController(lagerManagement, null, catalogService));
	}

	@Test
	void testLagerController_lagerManagementIsNull() {
		assertThrows(IllegalArgumentException.class, () -> new LagerController(null, inventoryService, catalogService));
	}

	@Test
	void testLagerController_cateringServiceIsNull() {
		assertThrows(IllegalArgumentException.class, () -> new LagerController(lagerManagement, inventoryService, null));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testStock() {
		Model model = new ExtendedModelMap();
		String returnedView = controller.stock(model, 1);
		Assertions.assertNotNull(returnedView);
		Assertions.assertTrue(model.containsAttribute("stock"));
		Assertions.assertTrue(model.containsAttribute("inventory"));
		Assertions.assertTrue(model.containsAttribute("catalog"));
		Assertions.assertTrue(model.containsAttribute("quantity"));
		Assertions.assertEquals("lager", returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChange_productIsNull() {
		Model model = new ExtendedModelMap();
		assertThrows(IllegalArgumentException.class, () -> controller.change(null, 1, model));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChange_validProduct() {
		Model model = new ExtendedModelMap();
		Food food = new Food("Dummy", Money.of(10, EURO));
		String returnedView = controller.change(food, 1, model);
		Assertions.assertNotNull(returnedView);
		Assertions.assertTrue(model.containsAttribute("selectedproduct"));
		Assertions.assertTrue(model.containsAttribute("stock"));
		Assertions.assertEquals("edit-lager", returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangePrice_productIsNull() {
		assertThrows(IllegalArgumentException.class, () -> controller.changePrice(1, null, 10));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangePrice_negativePrice() {
		assertThrows(IllegalArgumentException.class, () -> controller.changePrice(1, new Food("Dummy", Money.of(10, EURO)), -1));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangePrice_priceIsZero() {
		assertThrows(IllegalArgumentException.class, () -> controller.changePrice(1, new Food("Dummy", Money.of(10, EURO)), 0));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangePrice_validArguments() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalogService.saveProduct(food);
		controller.changePrice(1, food, 5);
		Lager lager = lagerManagement.findLagerById(1);
		Assertions.assertTrue(lagerManagement.getPrices(1).containsKey(food));
		assertEquals(Money.of(5, EURO), lagerManagement.getPrice(lager.getId(), food));

		String returnedView = controller.changePrice(1, food, 5);
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals("redirect:/stock/1/edit/" + food.getId(), returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeMinimum_productIsNull() {
		assertThrows(IllegalArgumentException.class, () -> controller.changeMinimum( null, 1, 10));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeMinimum_negativeMinimum() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		assertThrows(IllegalArgumentException.class, () -> controller.changeMinimum(food, 1, -1));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeMinimum_minimumIsZero() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		assertThrows(IllegalArgumentException.class, () -> controller.changeMinimum(food,1, 0));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeMinimum_validArguments() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		controller.changeMinimum(food,1, 5);
		Lager lager = lagerManagement.findLagerById(1);
		Assertions.assertTrue(lagerManagement.getMinStockLevels(1).containsKey(food));
		Assertions.assertEquals(Quantity.of(5), lager.getMinQuantity(food));

		String returnedView = controller.changeMinimum(food,1, 5);
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals("redirect:/stock/1/edit/" + food.getId(), returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testUpdateQuantity_productIsNull() {
		assertThrows(IllegalArgumentException.class, () -> controller.updateQuantity(null,1, 10));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testUpdateQuantity_negativeQuantity() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		assertThrows(IllegalArgumentException.class, () -> controller.updateQuantity(food, 1, -1));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testUpdateQuantity_QuantityIsZero() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		assertThrows(IllegalArgumentException.class, () -> controller.updateQuantity(food, 1, 0));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testUpdateQuantity_validArguments() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalogService.saveProduct(food);
		Lager lager = lagerManagement.findLagerById(1);
		UniqueInventoryItem item = new UniqueInventoryItem(food, Quantity.of(5));
		inventoryService.updateProductQuantity(item.getProduct(), 5);

		String returnedView = controller.updateQuantity(food,1, 10);
		Quantity result = lager.getProductQuantity(food);

		Assertions.assertEquals(Quantity.of(10), result);

		assertEquals("redirect:/stock/1/edit/" + food.getId(), returnedView );
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeSellPrice_productIsNull() {
		assertThrows(IllegalArgumentException.class, () -> controller.changeSellPrice(null, 10, 1));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeSellPrice_negativeSellPrice() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		assertThrows(IllegalArgumentException.class, () -> controller.changeSellPrice(food, -1, 1));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeSellPrice_priceIsZero() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		assertThrows(IllegalArgumentException.class, () -> controller.changeSellPrice(food, 0, 1));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeSellPrice_validArguments() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalogService.saveProduct(food);

		String returnedView = controller.changeSellPrice(food, 5, 1);
		Money result = (Money) catalogService.getProduct(food.getId()).orElseThrow().getPrice();
		Assertions.assertEquals(Money.of(5, EURO), result);
		assertEquals("redirect:/stock/1/edit/" + food.getId(), returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testDelete_productIsNull() {
		assertThrows(IllegalArgumentException.class, () -> controller.deleteProduct(null, 1));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testDelete_validProduct() {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalogService.saveProduct(food);
		String returnedView = controller.deleteProduct(food, 1);
		Assertions.assertEquals(Optional.empty(),catalogService.getProduct(food.getId()));
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals("redirect:/stock/1", returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testBackToLagerFromEdit(){
		Model model = new ExtendedModelMap();
		String returnedView = controller.backToLagerFromEdit(model, 1);
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals("redirect:/stock/1", returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testAddInterface(){
		String returnedView = controller.addInterface(1);
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals("add-product", returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testAddNewProduct_nameIsNull(){
		Model model = new ExtendedModelMap();
		assertThrows(IllegalArgumentException.class, () -> controller.addNewProduct(model, null, null,1,  1, 1, 1));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testAddNewProduct_negativArguments(){
		Model model = new ExtendedModelMap();
		String returnedView = controller.addNewProduct(model,1, "Dummy", -1, -1, -1, -1);
		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("add-product", returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testAddNewProduct_zeroArguments(){
		Model model = new ExtendedModelMap();
		String returnedView = controller.addNewProduct(model, 1, "Dummy", 0, 0, 0, 0);
		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("add-product", returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testAddNewProduct_minimalArguments(){
		Model model = new ExtendedModelMap();
		String returnedView = controller.addNewProduct(model,1, "Dummy", 0.01, 1, 1, 0.01);
		Assertions.assertFalse(model.containsAttribute("error"));
		Assertions.assertEquals("redirect:/stock/1", returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testAddNewProduct_validArguments(){
		Model model = new ExtendedModelMap();

		String returnedView = controller.addNewProduct(model, 1, "Dummy", 1, 1, 1, 1);

		Assertions.assertFalse(model.containsAttribute("error"));
		Assertions.assertEquals("redirect:/stock/1", returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testBackToLagerFromAdd(){
		Model model = new ExtendedModelMap();
		String returnedView = controller.backToLagerFromAdd(model, 1);
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals("redirect:/stock/1", returnedView);
	}
}
