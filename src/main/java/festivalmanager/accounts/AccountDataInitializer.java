package festivalmanager.accounts;

import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(10)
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

		accountManagement.createUserAccount("manager", "123", AccountManagement.UserRole.MANAGER);
		accountManagement.createUserAccount("leiter", "123", AccountManagement.UserRole.FESTIVALLEITER);
		accountManagement.createUserAccount("planung", "123", AccountManagement.UserRole.PLANUNGSTEAMMITGLIED);
		accountManagement.createUserAccount("sicherheit", "123", AccountManagement.UserRole.SICHERHEITSPERSONAL);
		accountManagement.createUserAccount("verkauf", "123", AccountManagement.UserRole.VERKAUFSMITARBEITER);
		accountManagement.createUserAccount("catering", "123", AccountManagement.UserRole.CATERINGPERSONAL);

		System.out.println(accountManagement.findAllUsers());
	}

}
