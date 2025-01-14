package festivalmanager.festival.accountancy;

import festivalmanager.festival.accountancy.AccountancyController;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.salespointframework.accountancy.Accountancy;
import org.salespointframework.accountancy.AccountancyEntry;
import org.springframework.data.util.Streamable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
class AccountancyControllerTests {
	@Mock
	private Accountancy mockAccountancy;

	@Mock
	private Model mockModel;

	private AccountancyController accountancyController;

	@Disabled

	void setUp() {
		MockitoAnnotations.initMocks(this);
		accountancyController = new AccountancyController(null, null, null, null, null);
	}
	@Disabled
	@DisplayName("Check if revenue is displayed correctly")
	void checkIfRevenueIsDisplayedCorrectly() {
		// Mock AccountancyEntry for revenue
		Money revenueAmount = Money.of(150.0, "EUR");
		AccountancyEntry revenueEntry = mock(AccountancyEntry.class);
		when(revenueEntry.isRevenue()).thenReturn(true);
		when(revenueEntry.isExpense()).thenReturn(false);
		when(revenueEntry.getValue()).thenReturn(revenueAmount);

		Streamable<AccountancyEntry> mockStreamable = Streamable.of(revenueEntry);
		when(mockAccountancy.findAll()).thenReturn(mockStreamable);

		// Call the controller method
		String viewName = accountancyController.accountancy(mockModel);

		// Verify interactions with the model
		verify(mockModel).addAttribute("revenue", 150.0);
		verify(mockModel).addAttribute("expenses", 0.0);
		verify(mockModel).addAttribute("profit", 150.0);

		assertEquals("accountancy", viewName);
	}

}

