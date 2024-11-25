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


	public AccountController(UserAccountManagement userAccountManagement, AccountManagement accountManagement) {
		this.userAccountManagement = userAccountManagement;
		this.accountManagement = accountManagement;
	}

	@GetMapping("/")
	public String index() {

		Authentication auth = SecurityContextHolder.getContext().getAuthentication(); //holt die aktuelle Authentifizierungsinstanz

		if (auth != null && auth.isAuthenticated()	//Überprüft, ob Nutzer authentifiziert ist
			&& !auth.getAuthorities().stream()
			.anyMatch(authentication -> authentication.getAuthority().equals("ROLE_ANONYMOUS"))) {		//Überprüft, dass Nutzer nicht anonym ist

			if (auth.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_CATERINGPERSONAL"))) {
				return "redirect:/cart";
			}

			// Benutzer ist eingeloggt
			return "redirect:/default-dashboard";
		} else {
			// Benutzer ist nicht eingeloggt
			return "redirect:/login";
		}
	}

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


	@GetMapping("/manager-dashboard")
	@PreAuthorize("hasRole('MANAGER')")
	public String managerDashboard(Authentication authentication, Model model) {

		String username = authentication.getName();

		model.addAttribute("message", "Hallo " + username);
		model.addAttribute("accounts", userAccountManagement.findAll());
		UserAccount manager = userAccountManagement.findByUsername("manager").orElse(null);

		return "manager_dashboard";
	}

	@PostMapping("/remove/{id}")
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

	@GetMapping("/register")
	@PreAuthorize("hasRole('MANAGER')")
	String showRegistrationForm(Model model, RegistrationForm form){
		model.addAttribute("roles", AccountManagement.UserRole.values());
		model.addAttribute("registrationForm", form);
		return "register";
	}

	@PostMapping("/register")
	@PreAuthorize("hasRole('MANAGER')")
	String handleRegistration(@Valid RegistrationForm form, Errors result){
		if(result.hasErrors()){
			return "register";
		}

		accountManagement.createUserAccount(form.getUsername(), form.getPassword(), form.getRole());

		return "redirect:/";
	}

	@GetMapping("/edit/{id}")
	@PreAuthorize("hasRole('MANAGER')")
	String showEditForm(Model model, EditForm form, @PathVariable("id") UserAccount.UserAccountIdentifier userId){
		model.addAttribute("editForm", form);
		System.out.println(userId + "userId");
		currentIdentifier = userId;
		return "edit_user";

	}

	@PostMapping("/edit/{id}")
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
