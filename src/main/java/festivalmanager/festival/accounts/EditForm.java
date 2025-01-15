package festivalmanager.festival.accounts;

public class EditForm extends UserForm {

	/**
	 * constructor for the EditForm, which extends UserForm
	 * @param username
	 * @param password
	 * @param role
	 */
	public EditForm(String username, String password, AccountManagement.UserRole role) {
		super(username, password, role);
	}
}
