package festivalmanager.accounts;

import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

@Service
@Transactional
public class AccountManagement {

	private final UserAccountManagement userAccountManagement;
	private final AccountRepository accountRepository;

	/**
	 * initiates the roles for the users
	 */
	public enum UserRole{
		MANAGER("MANAGER"),
		FESTIVALLEITER("FESTIVALLEITER"),
		PLANUNGSTEAMMITGLIED("PLANUNGSTEAMMITGLIED"),
		SICHERHEITSPERSONAL("SICHERHEITSPERSONAL"),
		VERKAUFSMITARBEITER("VERKAUFSMITARBEITER"),
		CATERINGPERSONAL("CATERINGPERSONAL");

		private final String roleName;

		/**
		 * constructor for the UserRole
		 * @param roleName
		 */
		UserRole(String roleName){
			this.roleName = roleName;
		}

		/**
		 * role-getter
		 * @return the role
		 */
		public String getRoleName(){
			return roleName;
		}

		/**
		 * setter for Role
		 * @return status of the changed role
		 */
		public Role toRole(){
			return Role.of(roleName);
		}
	}

	/**
	 * constructor for the AccountManagement with userAccountManagement and the accountRepository
	 * @param userAccountManagement
	 * @param accountRepository
	 */

	public AccountManagement(UserAccountManagement userAccountManagement, AccountRepository accountRepository){
		Assert.notNull(userAccountManagement, "UserAccountManagement must not be null!");
		Assert.notNull(accountRepository, "UserAccountManagement must not be null!");

		this.userAccountManagement = userAccountManagement;
		this.accountRepository = accountRepository;
	}

	/**
	 * creates a new userAccount into the accountRepository
	 * @param username
	 * @param password
	 * @param userRole
	 * @return status of the saved new UserAccount
	 */

	public UserAccount createUserAccount(String username, String password, UserRole userRole){
		Password.UnencryptedPassword unencryptedPassword = Password.UnencryptedPassword.of(password);
		UserAccount userAccount = userAccountManagement.create(username, unencryptedPassword, userRole.toRole());
		System.out.println("Benutzer " + username + " wurde erfolgreich mit der Rolle " + userRole.getRoleName() + " erstellt.");
		return accountRepository.save(userAccount);
	}

	/**
	 * gives all current users out which are stored in the repository
	 * @return a Iterable of all UserAccounts in the Repo
	 */

	public Streamable<UserAccount> findAllUsers() {
		return accountRepository.findAll();
	}

}
