package festivalmanager.accounts;

import festivalmanager.festival.Festival;
import org.apache.catalina.User;
import org.hibernate.sql.model.jdbc.OptionalTableUpdateOperation;
import org.javamoney.moneta.Money;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.util.Streamable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Transactional
public class AccountManagement{

	private final UserAccountManagement userAccountManagement;
	private final FestivalUserRepository festivalUserRepository;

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
	 */
	public AccountManagement(UserAccountManagement userAccountManagement, FestivalUserRepository festivalUserRepository){
		Assert.notNull(userAccountManagement, "UserAccountManagement must not be null!");
		Assert.notNull(festivalUserRepository, "festivalUserRepository must not be null!");

		this.userAccountManagement = userAccountManagement;
		this.festivalUserRepository = festivalUserRepository;
	}

	public FestivalUserAccount createFestivalUserAccount(String username, String password, UserRole userRole, Money salaryPerDay){
		Password.UnencryptedPassword unencryptedPassword = Password.UnencryptedPassword.of(password);

		UserAccount userAccount = userAccountManagement.create(username, unencryptedPassword, userRole.toRole());

		FestivalUserAccount festivalUserAccount = new FestivalUserAccount(userAccount, salaryPerDay);

		System.out.println("Benutzer " + username + " wurde erfolgreich mit der Rolle " + userRole.getRoleName() + " erstellt.");

		return festivalUserRepository.save(festivalUserAccount);
	}

	public Streamable<FestivalUserAccount> findAllFestivalUsers(){ return festivalUserRepository.findAll(); }

	public FestivalUserAccount findByUsername(String username){
		return festivalUserRepository.findByUserAccountUsername(username);
	}

	public void delete(FestivalUserAccount festivalUserAccount){


		//UserAccount userAccount = festivalUserAccount.getUserAccount();

		/*
		List<Role> roles = userAccount.getRoles().stream().toList();

		for(Role role : roles){
			userAccount.remove(role);
		}

		festivalUserAccount.setUserAccount(null);
		*/
		System.out.println("Alle user vorher: ");
		List<FestivalUserAccount> users = festivalUserRepository.findAll().stream().toList();

		for(FestivalUserAccount user : users){

			System.out.print(user.getUserAccount().getUsername() + ", ");

		}

		festivalUserRepository.delete(festivalUserAccount);

		System.out.println("Alle user nachher: ");
		List<FestivalUserAccount> users2 = festivalUserRepository.findAll().stream().toList();

		for(FestivalUserAccount user : users2){

			System.out.print(user.getUserAccount().getUsername() + ", ");

		}

		//userAccountManagement.delete(userAccount);
	}

	public FestivalUserAccount save(FestivalUserAccount festivalUserAccount){
		return festivalUserRepository.save(festivalUserAccount);
	}

	public Optional<FestivalUserAccount> findById(Long id){ return festivalUserRepository.findById(id); }


	public Long getAuthenticatedUserId() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated()) {
			Object principal = authentication.getPrincipal();
			if (principal instanceof UserDetails) {
				UserDetails userDetails = (UserDetails) principal;
				Long userAccount = findByUsername(userDetails.getUsername()).getId();
				return userAccount;
				}
			}
		return Long.valueOf(-1);
	}

	/*
	/**
	 * creates a new userAccount into the accountRepository
	 * @param username
	 * @param password
	 * @param userRole
	 * @return status of the saved new UserAccount


	public UserAccount createUserAccount(String username, String password, UserRole userRole){
		Password.UnencryptedPassword unencryptedPassword = Password.UnencryptedPassword.of(password);
		UserAccount userAccount = userAccountManagement.create(username, unencryptedPassword, userRole.toRole());
		System.out.println("Benutzer " + username + " wurde erfolgreich mit der Rolle " + userRole.getRoleName() + " erstellt.");
		return accountRepository.save(userAccount);
	}

	/**
	 * gives all current users out which are stored in the repository
	 * @return a Iterable of all UserAccounts in the Repo


	public Streamable<UserAccount> findAllUsers() {
		return accountRepository.findAll();
	}

	*/
}
