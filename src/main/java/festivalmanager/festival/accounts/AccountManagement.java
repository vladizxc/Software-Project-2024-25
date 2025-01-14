package festivalmanager.festival.accounts;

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

import java.util.Optional;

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
	public AccountManagement(UserAccountManagement userAccountManagement,
							 FestivalUserRepository festivalUserRepository){
		Assert.notNull(userAccountManagement, "UserAccountManagement must not be null!");
		Assert.notNull(festivalUserRepository, "festivalUserRepository must not be null!");

		this.userAccountManagement = userAccountManagement;
		this.festivalUserRepository = festivalUserRepository;
	}

	/**
	 * creates and saves a new festivaluseraccount in the userAccountManagement and the festivalUserRepository
	 * @param username
	 * @param password
	 * @param userRole
	 * @param salaryPerDay
	 * @return festivalUserRepository
	 */
	public FestivalUserAccount createFestivalUserAccount(String username, String password, UserRole userRole, Money salaryPerDay){
		Password.UnencryptedPassword unencryptedPassword = Password.UnencryptedPassword.of(password);

		UserAccount userAccount = userAccountManagement.create(username, unencryptedPassword, userRole.toRole());

		FestivalUserAccount festivalUserAccount = new FestivalUserAccount(userAccount, salaryPerDay);

		System.out.println("Benutzer " + username
			+ " wurde erfolgreich mit der Rolle "
			+ userRole.getRoleName() + " erstellt.");

		return festivalUserRepository.save(festivalUserAccount);
	}

	/**
	 * finds all festivalUsers in the festivalUserRepository
	 * @return all festival Users
	 */
	public Streamable<FestivalUserAccount> findAllFestivalUsers(){ return festivalUserRepository.findAll(); }

	/**
	 * finds a User by his Username
	 * @param username
	 * @return festivalUser
	 */
	public FestivalUserAccount findByUsername(String username){
		return festivalUserRepository.findByUserAccountUsername(username);
	}

	/**
	 * deletes festivalUser in the festivalUserRepository
	 * @param festivalUserAccount
	 */
	public void delete(FestivalUserAccount festivalUserAccount){
		festivalUserRepository.delete(festivalUserAccount);
	}

	/**
	 * saves a FestivalUserAccount in the festivalUserRepository
	 * @param festivalUserAccount
	 * @return status of save
	 */
	public FestivalUserAccount save(FestivalUserAccount festivalUserAccount){
		return festivalUserRepository.save(festivalUserAccount);
	}

	/**
	 * finds FestivalUserAccount by given id
	 * @param id
	 * @return Optional<FestivalUserAccount>
	 */
	public Optional<FestivalUserAccount> findById(Long id){ return festivalUserRepository.findById(id); }

	/**
	 * get Authenticated User
	 * @return useraccount if correct, Long.valueOf(-1) if not
	 */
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
}
