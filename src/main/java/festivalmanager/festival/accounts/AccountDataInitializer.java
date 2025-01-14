package festivalmanager.festival.accounts;

import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(9)
class AccountDataInitializer implements DataInitializer {

	private final AccountManagement accountManagement;

	/**
	 * constructor for the accountdatainitializer
	 * @param accountManagement
	 */
	public AccountDataInitializer(AccountManagement accountManagement){
		this.accountManagement = accountManagement;
	}

	/**
	 * adds one user for each category to the repository
	 */
	@Override
	@Transactional
	public void initialize() {

		accountManagement.createFestivalUserAccount(
			"manager",
			"123",
			AccountManagement.UserRole.MANAGER,
			Money.of(500, "EUR"));
		accountManagement.createFestivalUserAccount(
			"leiter",
			"123",
			AccountManagement.UserRole.FESTIVALLEITER,
			Money.of(500, "EUR"));
		accountManagement.createFestivalUserAccount(
			"planung",
			"123",
			AccountManagement.UserRole.PLANUNGSTEAMMITGLIED,
			Money.of(500, "EUR"));
		accountManagement.createFestivalUserAccount(
			"sicherheit",
			"123",
			AccountManagement.UserRole.SICHERHEITSPERSONAL,
			Money.of(500, "EUR"));
		accountManagement.createFestivalUserAccount(
			"verkauf",
			"123",
			AccountManagement.UserRole.VERKAUFSMITARBEITER,
			Money.of(500, "EUR"));
		accountManagement.createFestivalUserAccount(
			"catering",
			"123",
			AccountManagement.UserRole.CATERINGPERSONAL,
			Money.of(500, "EUR"));

		System.out.println(accountManagement.findAllFestivalUsers());
	}
}
