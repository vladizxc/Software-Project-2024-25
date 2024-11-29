package festivalmanager.lager;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import festivalmanager.catering.CateringCatalog;
import festivalmanager.cateringstand.CateringController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.data.util.Streamable;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Map;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LagerControllerIntegrationsTest {


	@Mock
	private UniqueInventory<UniqueInventoryItem> mockInventory;

	@Mock
	private Lager mockLager;

	@Mock
	private CateringCatalog mockCatalog;

	@InjectMocks
	private LagerController lagerController;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		lagerController = new LagerController(mockInventory, mockLager, mockCatalog);
		mockMvc = MockMvcBuilders.standaloneSetup(lagerController).build();
	}

	@Test
	@DisplayName("Checks if constructor throws IllegalArgumentExceptions if arguments are null")
	void constructorTest() throws Exception {
		assertThrows(IllegalArgumentException.class, () -> new LagerController(null, mockLager, mockCatalog));
		assertThrows(IllegalArgumentException.class, () -> new LagerController(mockInventory, null, mockCatalog));
		assertThrows(IllegalArgumentException.class, () -> new LagerController(mockInventory, mockLager, null));
		assertThrows(IllegalArgumentException.class, () -> new LagerController(null, null, null));
	}

	@Test
	void stockTest() throws Exception {
		when(mockInventory.findAll()).thenReturn(Streamable.empty());
		when(mockCatalog.findAll()).thenReturn(Streamable.empty());
		when(mockLager.getProductQuantityMap()).thenReturn(Map.of());

		mockMvc.perform(get("/stock"))
			.andExpect(status().isOk())
			.andExpect(view().name("lager"))
			.andExpect(model().attributeExists("inventory"))
			.andExpect(model().attributeExists("stock"))
			.andExpect(model().attributeExists("quantity"))
			.andExpect(model().attributeExists("catalog"));

		verify(mockInventory, times(1)).findAll();
		verify(mockCatalog, times(1)).findAll();
	}

}


