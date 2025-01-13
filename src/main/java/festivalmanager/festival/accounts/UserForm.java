package festivalmanager.festival.accounts;

import festivalmanager.festival.accounts.AccountManagement.UserRole;

public class UserForm {

	private final String username, password;
	private UserRole role;
	private Number salaryPerDay;

	/**
	 * constructor for the UserForm
	 * @param username
	 * @param password
	 * @param role
	 */
	public UserForm(String username, String password, UserRole role, Number salaryPerDay){
		this.username = username;
		this.password = password;
		this.role = role;
		this.salaryPerDay = salaryPerDay;
	}

	/**
	 * getter for the username
	 * @return the username
	 */
	public String getUsername(){
		return this.username;
	}

	/**
	 * getter for the current password
	 * @return the current password
	 */
	public String getPassword(){
		return this.password;
	}

	/**
	 * getter for the current UserRole
	 * @return the current UserRoles
	 */
	public UserRole getRole(){
		return this.role;
	}

	/**
	 * getter for the salary for the day
	 * @return salaryPerDay
	 */
	public Number getSalaryPerDay(){ return this.salaryPerDay; }
}
