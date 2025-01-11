package festivalmanager.accounts;

import jakarta.validation.Valid;
import org.hibernate.engine.jdbc.spi.SqlExceptionHelper;
import org.javamoney.moneta.Money;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class AccountController {

	private final UserAccountManagement userAccountManagement;
	private final AccountManagement accountManagement;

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

		/*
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
		 */
		return "redirect:/default-dashboard";
	}

	/**
	 * getmapping for the login Page
	 * @param model
	 * @return "redirect:/login"
	 */
	@GetMapping("/login")
	public String getLoginPage(Model model){return "redirect:/login";}

	/**
	 * redirects the user to his dashboard, depending on permissions and roles
	 * @param model
	 * @return "redirect:/manager-dashboard" if the user is a manager, "default_dashboard" if the user is not a manager
	 */
	@GetMapping("/default-dashboard")
	public String homePage(Model model) {
		return "default_dashboard";
	}

	/**
	 * initiates the manager-dashboard
	 * @param authentication
	 * @param model
	 * @return "manager_dashboard"
	 */
	@GetMapping("/accounts")
	@PreAuthorize("hasRole('MANAGER')")
	public String managerDashboard(Authentication authentication, Model model) {

		String username = authentication.getName();

		model.addAttribute("message", "Hallo " + username);
		model.addAttribute("accounts", accountManagement.findAllFestivalUsers());
		UserAccount manager = userAccountManagement.findByUsername("manager").orElse(null);

		return "accounts/accounts";
	}

	/**
	 * removes user-account
	 * @param userId
	 * @return "redirect:/manager-dashboard
	 */
	@PostMapping("/account/{id}/remove")
	@PreAuthorize("hasRole('MANAGER')")
	String removeAccount(@PathVariable("id") Long userId) {

		FestivalUserAccount festivalUserAccount = accountManagement.findById(userId).orElse(null);

		//wenn null -> fehler ausgeben

		if(festivalUserAccount.getUserAccount().hasRole(Role.of("MANAGER"))){
			//Fehler ausgeben [WORK]
			return "redirect:/accounts";
		}

		accountManagement.delete(festivalUserAccount);

		return "redirect:/accounts";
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
	 * @return "register" if errors occure, "redirect:/" if the account was created
	 */
	@PostMapping("/account/register")
	@PreAuthorize("hasRole('MANAGER')")
	String handleRegistration(@Valid RegistrationForm form, Model model){

		Money salaryPerDay = Money.of(form.getSalaryPerDay(), "EUR");

		if(form.getSalaryPerDay().doubleValue() <= 0){
			model.addAttribute("error", "Das Gehalt darf nicht 0 oder negativ sein!");
			addModelAttributesRegister(model, form);
			return "accounts/register";
		}

		try {
			accountManagement.createFestivalUserAccount(form.getUsername(), form.getPassword(), form.getRole(), salaryPerDay);
		}catch(java.lang.IllegalArgumentException e){
			//name ist schon vergeben
			model.addAttribute("error", e.getMessage());
			addModelAttributesRegister(model, form);
			return "accounts/register";
		}catch(Exception e){
			model.addAttribute("error", "Ein unerwarteter Fehler ist aufgetreten: " + e.getMessage());
			addModelAttributesRegister(model, form);
			return "accounts/register";
		}

		return "redirect:/accounts";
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
	String showEditForm(Model model, EditForm form, @PathVariable("id") Long userId){
		FestivalUserAccount festivalUserAccount = accountManagement.findById(userId).orElse(null);

		if(festivalUserAccount == null){
			//Fehler, dass account leer
			return "redirect:/accounts";
		}

		model.addAttribute("editForm", form);
		model.addAttribute("userName", festivalUserAccount.getUserAccount().getUsername());
		model.addAttribute("currentSalary", festivalUserAccount.getSalaryPerDayNumber().toString());
		model.addAttribute("userId", festivalUserAccount.getId());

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
	String editUser(@Valid EditForm form, @PathVariable("id") Long userId, Model model) {

		FestivalUserAccount festivalUserAccount = accountManagement.findById(userId).orElse(null);

		if (!form.getUsername().isEmpty()) {

			if(!accountManagement.findByUsername(form.getUsername()).equals(null)){
				addModelAttributesEdit(model, form, festivalUserAccount);
				model.addAttribute("error", "Es existiert bereits ein Benutzer mit diesem Namen!");
				return "accounts/edit_user";
			}

			try {
				festivalUserAccount.getUserAccount().setUsername(form.getUsername());
			}catch(java.lang.IllegalArgumentException e){
				model.addAttribute("error", e.getMessage());
				addModelAttributesEdit(model, form, festivalUserAccount);
				return "accounts/edit_user";
			}catch(Exception e){
				model.addAttribute("error", "Ein unerwarteter Fehler ist aufgetreten: " + e.getMessage());
				addModelAttributesEdit(model, form, festivalUserAccount);
				return "accounts/edit_user";
			}

			accountManagement.save(festivalUserAccount);
		}

		if(!form.getPassword().isEmpty()){

			try {
				userAccountManagement.changePassword(festivalUserAccount.getUserAccount(), Password.UnencryptedPassword.of(form.getPassword()));
			}catch(java.lang.IllegalArgumentException e){
				model.addAttribute("error", e.getMessage());
				addModelAttributesEdit(model, form, festivalUserAccount);
				return "accounts/edit_user";
			}catch(Exception e){
				model.addAttribute("error", "Ein unerwarteter Fehler ist aufgetreten: " + e.getMessage());
				addModelAttributesEdit(model, form, festivalUserAccount);
				return "accounts/edit_user";
			}
		}

		if(form.getSalaryPerDay() != null){
			Money newSalary = Money.of(form.getSalaryPerDay(), "EUR");

			//check if input is zero or negative
			if(form.getSalaryPerDay().doubleValue() <= 0){
				model.addAttribute("error", "Das Gehalt darf nicht 0 oder negativ sein!");
				addModelAttributesEdit(model, form, festivalUserAccount);
				return "accounts/edit_user";
			}

			try {
				festivalUserAccount.setSalaryPerDay(newSalary);
			}catch(java.lang.IllegalArgumentException e){
				model.addAttribute("error", e.getMessage());
				addModelAttributesEdit(model, form, festivalUserAccount);
				return "accounts/edit_user";
			}catch(Exception e){
				model.addAttribute("error", "Ein unerwarteter Fehler ist aufgetreten: " + e.getMessage());
				addModelAttributesEdit(model, form, festivalUserAccount);
				return "accounts/edit_user";
			}

			accountManagement.save(festivalUserAccount);
		}

		return "redirect:/accounts";
	}

	private void addModelAttributesEdit(Model model, EditForm form, FestivalUserAccount festivalUserAccount){
		model.addAttribute("editForm", form);
		model.addAttribute("userName", festivalUserAccount.getUserAccount().getUsername());
		model.addAttribute("currentSalary", festivalUserAccount.getSalaryPerDayNumber().toString());
		model.addAttribute("userId", festivalUserAccount.getId());
	}

	private void addModelAttributesRegister(Model model, RegistrationForm form){
		model.addAttribute("roles", AccountManagement.UserRole.values());
		model.addAttribute("registrationForm", form);
	}

	/**
	 * handels any IllegalExceptions
	 * @param ex
	 * @return returns a message of this Exception
	 */
	/*
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
	}
	 */

}
