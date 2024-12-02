package festivalmanager.accounts;

import jakarta.validation.Valid;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Optional;

@Controller
public class AccountController {

	private final UserAccountManagement userAccountManagement;
	private final AccountManagement accountManagement;
	private UserAccount.UserAccountIdentifier currentIdentifier;

	/**
	 * inititates the controller to manage accounts
	 * @param userAccountManagement
	 * @param accountManagement
	 */
	public AccountController(UserAccountManagement userAccountManagement, AccountManagement accountManagement) {
		this.userAccountManagement = userAccountManagement;
		this.accountManagement = accountManagement;
	}

	/**
	 * checks which permissions the user has
	 * @return "redirect:/cart" if the user is a caterer, "redirect:/default-dashboard" if
	 * the user is logged in, "redirect:/login" if the user isn't logged in
	 */

	@GetMapping("/")
	public String index() {

		Authentication auth = SecurityContextHolder.getContext().getAuthentication(); //gets current authentificationinstance

		if (auth != null && auth.isAuthenticated()	//checks if user is authenticated
			&& !auth.getAuthorities().stream()
			.anyMatch(authentication -> authentication.getAuthority().equals("ROLE_ANONYMOUS"))) {		//checks if user is anonymous

			if (auth.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_CATERINGPERSONAL"))) {
				return "redirect:/cart";
			}

			// user is logged in
			return "redirect:/default-dashboard";
		} else {
			// user is not logged in
			return "redirect:/login";
		}
	}

	/**
	 * redirects the user to his dashboard, depending on permissions and roles
	 * @param authentication
	 * @param model
	 * @return "redirect:/manager-dashboard" if the user is a manager, "default_dashboard" if the user is not a manager
	 */

	@GetMapping("/default-dashboard")
	@PreAuthorize("isAuthenticated()")
	public String homePage(Authentication authentication, Model model) {
		String username = authentication.getName();
		UserAccount userAccount = userAccountManagement.findByUsername(username).orElse(null);

		if (userAccount != null && userAccount.hasRole(Role.of("MANAGER"))) {
			return "redirect:/manager-dashboard";
		}

		model.addAttribute("message", "Hallo " + username);
		return "default_dashboard";
	}

	/**
	 * initiates the manager-dashboard
	 * @param authentication
	 * @param model
	 * @return "manager_dashboard"
	 */

	@GetMapping("/manager-dashboard")
	@PreAuthorize("hasRole('MANAGER')")
	public String managerDashboard(Authentication authentication, Model model) {

		String username = authentication.getName();

		model.addAttribute("message", "Hallo " + username);
		model.addAttribute("accounts", userAccountManagement.findAll());
		UserAccount manager = userAccountManagement.findByUsername("manager").orElse(null);

		return "manager_dashboard";
	}

	/**
	 * removes user-account
	 * @param userId
	 * @return "redirect:/manager-dashboard
	 */

	@PostMapping("/account/{id}/remove")
	@PreAuthorize("hasRole('MANAGER')")
	String removeAccount(@PathVariable("id") UserAccount.UserAccountIdentifier userId) {

		Optional<UserAccount> optAccount = userAccountManagement.get(userId);

		if(optAccount.get() == null){
			//Fehler o.ä. ausgeben [WORK]
			return "redirect:/manager-dashboard";
		}

		UserAccount account = optAccount.get();

		if(account.hasRole(Role.of("MANAGER"))){
			//Fehler ausgeben [WORK]
			return "redirect:/manager-dashboard";
		}

		userAccountManagement.delete(account);

		return "redirect:/manager-dashboard";
	}

	/**
	 * shows the registrationform and adds the models
	 * @param model
	 * @param form
	 * @return "register"
	 */

	@GetMapping("/account/register")
	@PreAuthorize("hasRole('MANAGER')")
	String showRegistrationForm(Model model, RegistrationForm form){
		model.addAttribute("roles", AccountManagement.UserRole.values());
		model.addAttribute("registrationForm", form);
		return "accounts/register";
	}

	/**
	 * handles the process of creating a user with given parameters
	 * @param form
	 * @param result
	 * @return "register" if errors occure, "redirect:/" if the account was created
	 */

	@PostMapping("/account/register")
	@PreAuthorize("hasRole('MANAGER')")
	String handleRegistration(@Valid RegistrationForm form, Errors result){
		if(result.hasErrors()){
			return "accounts/register";
		}

		accountManagement.createUserAccount(form.getUsername(), form.getPassword(), form.getRole());

		return "redirect:/manager-dashboard";
	}

	/**
	 * shows editform and adds the models
	 * @param model
	 * @param form
	 * @param userId
	 * @return "edit_user"
	 */

	@GetMapping("/account/{id}/edit")
	@PreAuthorize("hasRole('MANAGER')")
	String showEditForm(Model model, EditForm form, @PathVariable("id") UserAccount.UserAccountIdentifier userId){
		model.addAttribute("editForm", form);
		System.out.println(userId + "userId");
		currentIdentifier = userId;
		return "accounts/edit_user";
	}

	/**
	 * edits the user with the given parameters, can be just one value or both
	 * @param form
	 * @param userId
	 * @return "redirect:/manager-dashboard"
	 */

	@PostMapping("/account/{id}/edit")
	@PreAuthorize("hasRole('MANAGER')")
	String editUser (@Valid EditForm form, @PathVariable("id") UserAccount.UserAccountIdentifier userId) {
		Optional<UserAccount> optAccount = userAccountManagement.get(currentIdentifier);

		System.out.println(form.getPassword() + ", " + form.getUsername() + " - Jasper" + currentIdentifier);
		if(optAccount.get() == null){
			return "redirect:/";
		}
		UserAccount cAccount = optAccount.get();

		if (!form.getUsername().isEmpty()) {
			cAccount.setUsername(form.getUsername());
			userAccountManagement.save(cAccount);
		}
		if (!form.getPassword().isEmpty()){
			userAccountManagement.changePassword(cAccount, Password.UnencryptedPassword.of(form.getPassword()));
		}
		currentIdentifier = null;
		return "redirect:/manager-dashboard";
	}

}
