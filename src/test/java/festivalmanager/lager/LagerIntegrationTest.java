package festivalmanager.lager;

import festivalmanager.catering.CateringCatalog;
import festivalmanager.catering.Food;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.salespointframework.core.Currencies.EURO;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class LagerIntegrationTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	CateringCatalog catalog;

	@Autowired
	UniqueInventory<UniqueInventoryItem> mockInventory;

	@Autowired
	Lager mockLager;

	private LagerController lagerController;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		lagerController = new LagerController(mockInventory, mockLager, catalog);
	}

	@Test
	@Disabled
	@WithMockUser(roles="FESTIVALLEITER")
	void changeTest() throws Exception {
		Food food = new Food("Dummy", Money.of(10, EURO));
		catalog.save(food);

		var id = food.getId();

		mvc.perform(get("/stock/edit/" + id))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("selectedproduct"))
			.andExpect(model().attributeExists("stock"))
			.andExpect(view().name("edit-lager"));
	}


}
