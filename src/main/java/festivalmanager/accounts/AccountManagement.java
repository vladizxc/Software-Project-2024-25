package festivalmanager.accounts;

import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

@Service
@Transactional
public class AccountManagement {

	private final UserAccountManagement userAccountManagement;
	private final AccountRepository accountRepository;

	public enum UserRole{
		MANAGER("MANAGER"),
		FESTIVALLEITER("FESTIVALLEITER"),
		PLANUNGSTEAMMITGLIED("PLANUNGSTEAMMITGLIED"),
		SICHERHEITSPERSONAL("SICHERHEITSPERSONAL"),
		VERKAUFSMITARBEITER("VERKAUFSMITARBEITER"),
		CATERINGPERSONAL("CATERINGPERSONAL");

		private final String roleName;

		UserRole(String roleName){
			this.roleName = roleName;
		}

		public String getRoleName(){
			return roleName;
		}

		public Role toRole(){
			return Role.of(roleName);
		}
	}

	public AccountManagement(UserAccountManagement userAccountManagement, AccountRepository accountRepository){
		Assert.notNull(userAccountManagement, "UserAccountManagement must not be null!");
		Assert.notNull(accountRepository, "UserAccountManagement must not be null!");

		this.userAccountManagement = userAccountManagement;
		this.accountRepository = accountRepository;
	}

	public UserAccount createUserAccount(String username, String password, UserRole userRole){
		Password.UnencryptedPassword unencryptedPassword = Password.UnencryptedPassword.of(password);
		UserAccount userAccount = userAccountManagement.create(username, unencryptedPassword, userRole.toRole());
		System.out.println("Benutzer " + username + " wurde erfolgreich mit der Rolle " + userRole.getRoleName() + " erstellt.");
		return accountRepository.save(userAccount);
	}

	public Iterable<UserAccount> findAllUsers() {
		return accountRepository.findAll();
	}

}
