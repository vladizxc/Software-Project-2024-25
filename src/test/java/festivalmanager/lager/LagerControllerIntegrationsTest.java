package festivalmanager.lager;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.salespointframework.core.Currencies.EURO;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import festivalmanager.catering.CatalogService;
import festivalmanager.catering.CateringCatalog;
import festivalmanager.catering.Food;
import festivalmanager.catering.InventoryService;
import festivalmanager.cateringstand.CateringController;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Streamable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LagerControllerIntegrationsTest {


	@Mock
	private InventoryService mockInventory;

	@Mock
	private LagerManagement mockLager;

	@Mock
	private CatalogService mockCatalog;

	@InjectMocks
	private LagerController lagerController;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		lagerController = new LagerController(mockLager, mockInventory, mockCatalog);
		mockMvc = MockMvcBuilders.standaloneSetup(lagerController).build();
	}

	@Test
	@DisplayName("Checks if constructor throws IllegalArgumentExceptions if arguments are null")
	void constructorTest() throws Exception {
		assertThrows(IllegalArgumentException.class, () -> new LagerController(null,mockInventory, mockCatalog));
		assertThrows(IllegalArgumentException.class, () -> new LagerController( mockLager,null , mockCatalog));
		assertThrows(IllegalArgumentException.class, () -> new LagerController( mockLager, mockInventory, null));
		assertThrows(IllegalArgumentException.class, () -> new LagerController(null, null, null));
	}

	@Test
	void stockTest() throws Exception {
		when(mockInventory.findAll()).thenReturn(Streamable.empty());
		when(mockCatalog.getAllProducts()).thenReturn(Streamable.empty());
		when(mockLager.getProductQuantityMap(1)).thenReturn(Map.of());

		mockMvc.perform(get("/stock"))
			.andExpect(status().isOk())
			.andExpect(view().name("lager"))
			.andExpect(model().attributeExists("inventory"))
			.andExpect(model().attributeExists("stock"))
			.andExpect(model().attributeExists("quantity"))
			.andExpect(model().attributeExists("catalog"));

		verify(mockInventory, times(1)).findAll();
		verify(mockCatalog, times(1)).getAllProducts();
	}

	@Test
	@Disabled
	void changeTest() throws Exception {
		Food food = new Food("Dummy", Money.of(10, EURO));
		when(mockCatalog.getAllProducts()).thenReturn(Streamable.of(food));

		var id = mockCatalog.getAllProducts().stream().findFirst().orElseThrow().getId();

		mockMvc.perform(get("/stock/edit/" + id))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("selectedproduct"))
			.andExpect(model().attributeExists("stock"))
			.andExpect(view().name("edit-lager"));
	}


	@Test
	void backToLagerFromAddTest() throws Exception {
		mockMvc.perform(post("/stock/add/back"))
			.andExpect(status().is3xxRedirection()).
			andExpect(view().name("redirect:/stock"));
	}

	@Test
	void backToLagerFromEditTest() throws Exception {
		Food food = new Food("Dummy", Money.of(10, EURO));
		when(mockCatalog.getAllProducts()).thenReturn(Streamable.of(food));
		var id = mockCatalog.getAllProducts().stream().findFirst().orElseThrow().getId();
		mockMvc.perform(post("/stock/edit/"+ id + "/back"))
			.andExpect(status().is3xxRedirection()).andExpect(view().name("redirect:/stock"));
	}

}


