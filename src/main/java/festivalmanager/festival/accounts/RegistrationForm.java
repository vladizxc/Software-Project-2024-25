package festivalmanager.festival.accounts;

import jakarta.validation.constraints.NotEmpty;
import festivalmanager.festival.accounts.AccountManagement.UserRole;

public class RegistrationForm extends UserForm{
	/**
	 * constructor for the RegistrationForm which extends UserForm
	 * @param username
	 * @param password
	 * @param role
	 */
	public RegistrationForm(@NotEmpty String username,
							@NotEmpty String password,
							@NotEmpty UserRole role,
							@NotEmpty Number salaryPerDay) {
		super(username, password, role, salaryPerDay);
	}
}
