package festivalmanager.festival.lager;

import festivalmanager.catering.CatalogService;
import festivalmanager.catering.Food;
import festivalmanager.catering.InventoryService;
import festivalmanager.festival.lager.Lager;
import festivalmanager.festival.lager.LagerController;
import festivalmanager.festival.lager.LagerManagement;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.salespointframework.core.Currencies.EURO;

@SpringBootTest
@Transactional
@WithMockUser(roles = {"MANAGER", "FESTIVALLEITER"})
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
		assertThrows(IllegalArgumentException.class, () -> controller.changePrice(1, null, 10, new ExtendedModelMap()));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangePrice_negativePrice() {
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.changePrice(1,
			new Food("Dummy", Money.of(10, EURO)), -1.0, model);

		Assertions.assertEquals("edit-lager", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Der Preis muss größer als 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangePrice_priceIsZero() {
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.changePrice(1, new Food("Dummy", Money.of(10, EURO)), 0.0, model);

		Assertions.assertEquals("edit-lager", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Der Preis muss größer als 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangePrice_validArguments() {
		Model model = new ExtendedModelMap();
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalogService.saveProduct(food);
		controller.changePrice(1, food, 5, model);
		Lager lager = lagerManagement.findLagerById(1);
		Assertions.assertTrue(lagerManagement.getPrices(1).containsKey(food));
		assertEquals(Money.of(5, EURO), lagerManagement.getPrice(lager.getId(), food));

		String returnedView = controller.changePrice(1, food, 5, model);
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals("redirect:/stock/1/edit/" + food.getId(), returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeMinimum_productIsNull() {
		assertThrows(IllegalArgumentException.class, () -> controller.changeMinimum( null, 1, 10, new ExtendedModelMap()));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeMinimum_negativeMinimum() {
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.changeMinimum(
			new Food("Dummy", Money.of(10, EURO)), 1, -1,  model);

		Assertions.assertEquals("edit-lager", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Die Anzahl muss größer als 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeMinimum_minimumIsZero() {
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.changeMinimum(
			new Food("Dummy", Money.of(10, EURO)), 1, 0,  model);

		Assertions.assertEquals("edit-lager", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Die Anzahl muss größer als 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeMinimum_validArguments() {
		Model model = new ExtendedModelMap();
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalogService.saveProduct(food);
		inventoryService.updateProductQuantity(food, 5);
		controller.changeMinimum(food,1, 5, model);
		Lager lager = lagerManagement.findLagerById(1);
		Assertions.assertTrue(lagerManagement.getMinStockLevels(1).containsKey(food));
		Assertions.assertEquals(Quantity.of(5), lager.getMinQuantity(food));

		String returnedView = controller.changeMinimum(food,1, 5, model);
		Assertions.assertNotNull(returnedView);
		Assertions.assertEquals("redirect:/stock/1/edit/" + food.getId(), returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testUpdateQuantity_productIsNull() {
		assertThrows(IllegalArgumentException.class, () -> controller.updateQuantity(null,1, 10, new ExtendedModelMap()));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testUpdateQuantity_negativeQuantity() {
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.updateQuantity(
			new Food("Dummy", Money.of(10, EURO)), 1, -1,  model);

		Assertions.assertEquals("edit-lager", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Die Anzahl muss größer als 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testUpdateQuantity_QuantityIsZero() {
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.updateQuantity(
			new Food("Dummy", Money.of(10, EURO)), 1, 0,  model);

		Assertions.assertEquals("edit-lager", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Die Anzahl muss größer als 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testUpdateQuantity_validArguments() {
		Model model = new ExtendedModelMap();
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalogService.saveProduct(food);
		inventoryService.createNewInventoryItem( food, Quantity.of(5));

		Lager lager = lagerManagement.findLagerById(1);
		//inventoryService.updateProductQuantity(food, 5);
		lager.setPrice(food, Money.of(10, EURO));
		String returnedView = controller.updateQuantity(food,1, 5, model);
		Quantity result = lager.getProductQuantity(food);

		Assertions.assertEquals(Quantity.of(10), result);

		assertEquals("redirect:/stock/1/edit/" + food.getId(), returnedView );
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeSellPrice_productIsNull() {
		assertThrows(IllegalArgumentException.class, () -> controller.changeSellPrice(null, 10, 1, new ExtendedModelMap()));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeSellPrice_negativeSellPrice() {
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.changeSellPrice(
			new Food("Dummy", Money.of(10, EURO)), -1, 1,  model);

		Assertions.assertEquals("edit-lager", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Der Preis darf nicht negativ oder 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeSellPrice_priceIsZero() {
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.changeSellPrice(
			new Food("Dummy", Money.of(10, EURO)), 0, 1,  model);

		Assertions.assertEquals("edit-lager", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Der Preis darf nicht negativ oder 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testChangeSellPrice_validArguments() {
		Model model = new ExtendedModelMap();
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalogService.saveProduct(food);

		String returnedView = controller.changeSellPrice(food, 5, 1, new ExtendedModelMap());
		Money result = (Money) catalogService.getProduct(food.getId()).orElseThrow().getPrice();
		Assertions.assertEquals(Money.of(5, EURO), result);
		assertEquals("redirect:/stock/1/edit/" + food.getId(), returnedView);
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
	void testAddNewProduct_negativePrice(){
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.addNewProduct(model, 1, "Dummy", -1, 1, 1, 1);

		Assertions.assertEquals("add-product", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Werte dürfen nicht negativ oder kleiner als 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testAddNewProduct_ZeroPrice(){
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.addNewProduct(model, 1, "Dummy", 0, 1, 1, 1);

		Assertions.assertEquals("add-product", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Werte dürfen nicht negativ oder kleiner als 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testAddNewProduct_negativeMin(){
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.addNewProduct(model, 1, "Dummy", 1, -1, 1, 1);

		Assertions.assertEquals("add-product", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Werte dürfen nicht negativ oder kleiner als 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testAddNewProduct_ZeroMin(){
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.addNewProduct(model, 1, "Dummy", 1, 0, 1, 1);

		Assertions.assertEquals("add-product", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Werte dürfen nicht negativ oder kleiner als 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testAddNewProduct_negativeQuantity(){
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.addNewProduct(model, 1, "Dummy", 1, 1, -1, 1);

		Assertions.assertEquals("add-product", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Werte dürfen nicht negativ oder kleiner als 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testAddNewProduct_ZeroQuantity(){
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.addNewProduct(model, 1, "Dummy", 1, 1, 0, 1);

		Assertions.assertEquals("add-product", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Werte dürfen nicht negativ oder kleiner als 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testAddNewProduct_negativeSellPrice(){
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.addNewProduct(model, 1, "Dummy", 1, 1, 1, -1);

		Assertions.assertEquals("add-product", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Werte dürfen nicht negativ oder kleiner als 0 sein!", model.getAttribute("error"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testAddNewProduct_ZeroSellPrice(){
		ExtendedModelMap model = new ExtendedModelMap();
		String view = controller.addNewProduct(model, 1, "Dummy", 1, 1, 1, 0);

		Assertions.assertEquals("add-product", view);

		Assertions.assertTrue(model.containsAttribute("error"));
		Assertions.assertEquals("Werte dürfen nicht negativ oder kleiner als 0 sein!", model.getAttribute("error"));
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
