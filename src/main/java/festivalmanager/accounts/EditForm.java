package festivalmanager.accounts;

import org.javamoney.moneta.Money;

public class EditForm extends UserForm {

	/**
	 * constructor for the EditForm, which extends UserForm
	 * @param username
	 * @param password
	 * @param role
	 */
	public EditForm(String username, String password, AccountManagement.UserRole role, Number salaryPerDay) {
		super(username, password, role, salaryPerDay);
	}
}
