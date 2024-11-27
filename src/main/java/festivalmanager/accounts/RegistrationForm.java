package festivalmanager.accounts;

import jakarta.validation.constraints.NotEmpty;
import festivalmanager.accounts.AccountManagement.UserRole;

public class RegistrationForm extends UserForm{
	public RegistrationForm(@NotEmpty String username, @NotEmpty String password, @NotEmpty UserRole role) {
		super(username, password, role);
	}
}
