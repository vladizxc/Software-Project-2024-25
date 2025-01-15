package festivalmanager.festival.accountancy;

import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.accountancy.AccountancyController;
import festivalmanager.festival.accounts.AccountManagement;
import festivalmanager.festival.accounts.FestivalUserAccount;
import festivalmanager.festival.lager.LagerManagement;
import festivalmanager.festival.ticket.TicketManagement;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.salespointframework.accountancy.Accountancy;
import org.salespointframework.accountancy.AccountancyEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Streamable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.time.LocalDate;

import static festivalmanager.festival.accounts.AccountManagement.UserRole.FESTIVALLEITER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.salespointframework.core.Currencies.EURO;

@SpringBootTest
@Transactional
class AccountancyControllerTests {

	@Autowired
	private Accountancy accountancy;

	@Autowired
	private FestivalManagement festivalManagement;

	@Autowired
	private TicketManagement ticketManagement;

	@Autowired
	private AccountancyManagement accountancyManagement;

	@Autowired
	private LagerManagement lagerManagement;

	@Autowired
	private AccountManagement accountManagement;

	@Autowired
	private AccountancyController accountancyController;

	@Test
	void testAccountancyController_accountancyIsNull() {
		assertThrows(IllegalArgumentException.class, ()
			-> new AccountancyController(null, festivalManagement, ticketManagement, accountancyManagement, lagerManagement ));
	}

	@Test
	void testAccountancyController_festivalManagementIsNull() {
		assertThrows(IllegalArgumentException.class, ()
			-> new AccountancyController(accountancy, null, ticketManagement, accountancyManagement, lagerManagement ));
	}

	@Test
	void testAccountancyController_ticketManagementIsNull() {
		assertThrows(IllegalArgumentException.class, ()
			-> new AccountancyController(accountancy, festivalManagement, null, accountancyManagement, lagerManagement ));
	}

	@Test
	void testAccountancyController_accountancyManagementIsNull() {
		assertThrows(IllegalArgumentException.class, ()
			-> new AccountancyController(accountancy, festivalManagement, ticketManagement, null, lagerManagement ));
	}

	@Test
	void testAccountancyController_lagerManagementIsNull() {
		assertThrows(IllegalArgumentException.class, ()
			-> new AccountancyController(accountancy, festivalManagement, ticketManagement, accountancyManagement, null));
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testAccountancy(){
		Model model = new ExtendedModelMap();
		String returnedView = accountancyController.accountancy(model);
		Assertions.assertNotNull(returnedView);
		Assertions.assertTrue(model.containsAttribute("festivals"));
		Assertions.assertEquals("accountancy", returnedView);
	}

	@Test
	@WithMockUser(roles = "MANAGER")
	void testShowAccountancyGeneral(){
		Model model = new ExtendedModelMap();

		double totalSalaryOfEmployees = 0;
		double totalPriceOfResources = 0;
		double totalPriceOfArtists = 0;
		double totalProfitDayTickets = 0;
		double totalProfitCampTickets = 0;
		double totalProfitTickets = 0;
		double totalExpenseCatering = 0;
		double totalRevenueCatering = 0;
		double totalProfitCatering = 0;

		String returnedView = accountancyController.showAccountancyGeneral(model);
		Assertions.assertNotNull(returnedView);
		Assertions.assertTrue(model.containsAttribute("totalSalaryOfEmployees"));
		Assertions.assertTrue(model.containsAttribute("totalPriceOfResources"));
		Assertions.assertTrue(model.containsAttribute("totalPriceOfArtists"));
		Assertions.assertTrue(model.containsAttribute("totalProfitDayTickets"));
		Assertions.assertTrue(model.containsAttribute("totalProfitCampTickets"));
		Assertions.assertTrue(model.containsAttribute("totalExpenseCatering"));
		Assertions.assertTrue(model.containsAttribute("totalRevenueCatering"));
		Assertions.assertTrue(model.containsAttribute("totalProfitCatering"));
		Assertions.assertTrue(model.containsAttribute("totalProfitTickets"));

		Double[] tickets = {totalProfitDayTickets, totalProfitCampTickets};
		Assertions.assertTrue(model.containsAttribute("tickets"));

		double totalSpendings = totalPriceOfArtists + totalPriceOfResources + totalSalaryOfEmployees + totalRevenueCatering;
		Double[] totalSpendingsAsList = {totalPriceOfArtists, totalPriceOfResources, totalSalaryOfEmployees, totalRevenueCatering};
		Assertions.assertTrue(model.containsAttribute("totalSpendings"));
		Assertions.assertTrue(model.containsAttribute("totalSpendingsAsList"));

		double totalEarnings = totalProfitTickets + totalProfitCatering;
		Double[] totalEarningsAsList = {totalExpenseCatering, totalRevenueCatering};
		Assertions.assertTrue(model.containsAttribute("totalEarnings"));
		Assertions.assertTrue(model.containsAttribute("totalEarningsAsList"));

		double total = totalEarnings - totalSpendings;
		Assertions.assertTrue(model.containsAttribute("total"));

		Assertions.assertEquals("accountancy_general" , returnedView);
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED", "FESTIVALLEITER"})
	void testShowFestivalAccountancy(){
		Model model = new ExtendedModelMap();

		String returnedView = accountancyController.showFestivalAccountancy(model, 1);

		Assertions.assertNotNull(returnedView);

		Assertions.assertTrue(model.containsAttribute("festival"));
		Assertions.assertTrue(model.containsAttribute("employees"));
		Assertions.assertTrue(model.containsAttribute("employeeNames"));
		Assertions.assertTrue(model.containsAttribute("employeeSalaries"));
		Assertions.assertTrue(model.containsAttribute("festivalDuration"));
		Assertions.assertTrue(model.containsAttribute("totalSalary"));
		Assertions.assertTrue(model.containsAttribute("tickets"));
		Assertions.assertTrue(model.containsAttribute("ticketProfit"));
		Assertions.assertTrue(model.containsAttribute("dayTicketProfit"));
		Assertions.assertTrue(model.containsAttribute("campTicketProfit"));
		Assertions.assertTrue(model.containsAttribute("dayTicketCount"));
		Assertions.assertTrue(model.containsAttribute("campTicketCount"));
		Assertions.assertTrue(model.containsAttribute("ticketProfits"));
		Assertions.assertTrue(model.containsAttribute("resources"));
		Assertions.assertTrue(model.containsAttribute("resourcesNames"));
		Assertions.assertTrue(model.containsAttribute("resourceCosts"));
		Assertions.assertTrue(model.containsAttribute("resourcesCosts"));
		Assertions.assertTrue(model.containsAttribute("totalPriceResources"));
		Assertions.assertTrue(model.containsAttribute("artists"));
		Assertions.assertTrue(model.containsAttribute("artistsNames"));
		Assertions.assertTrue(model.containsAttribute("artistCost"));
		Assertions.assertTrue(model.containsAttribute("artistsCost"));
		Assertions.assertTrue(model.containsAttribute("totalArtistPrice"));
		Assertions.assertTrue(model.containsAttribute("totalRevenueCatering"));
		Assertions.assertTrue(model.containsAttribute("totalProfitCatering"));
		Assertions.assertTrue(model.containsAttribute("soldProducts"));
		Assertions.assertTrue(model.containsAttribute("productPrices"));
		Assertions.assertTrue(model.containsAttribute("productsCost"));
		Assertions.assertTrue(model.containsAttribute("lager"));
		Assertions.assertTrue(model.containsAttribute("allBoughtProducts"));
		Assertions.assertTrue(model.containsAttribute("boughtProductsCosts"));
		Assertions.assertTrue(model.containsAttribute("boughtProductsPrices"));
		Assertions.assertTrue(model.containsAttribute("boughtProductsNames"));
		Assertions.assertTrue(model.containsAttribute("totalExpenseCatering"));
		Assertions.assertTrue(model.containsAttribute("totalSpendings"));
		Assertions.assertTrue(model.containsAttribute("totalEarnings"));
		Assertions.assertTrue(model.containsAttribute("total"));
		Assertions.assertTrue(model.containsAttribute("totalSpendingsAsList"));
		Assertions.assertTrue(model.containsAttribute("totalEarningsAsList"));
		Assertions.assertEquals("accountancy_festival" , returnedView);
	}
}

