package festivalmanager.accounts;

import festivalmanager.accounts.AccountManagement.UserRole;

public class UserForm {

	private final String username, password;
	private UserRole role;

	public UserForm(String username, String password, UserRole role){
		this.username = username;
		this.password = password;
		this.role = role;
	}

	public String getUsername(){
		return this.username;
	}

	public String getPassword(){
		return this.password;
	}

	public UserRole getRole(){
		return this.role;
	}
}
