package festivalmanager.festival.accounts;

import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.area.Area;
import jakarta.validation.Valid;
import org.javamoney.moneta.Money;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.util.Streamable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;


@Controller
public class AccountController {

	private final UserAccountManagement userAccountManagement;
	private final AccountManagement accountManagement;
	private final FestivalManagement festivalManagement;

	/**
	 * inititates the controller to manage accounts
	 * @param userAccountManagement
	 * @param accountManagement
	 */
	public AccountController(UserAccountManagement userAccountManagement, AccountManagement accountManagement, FestivalManagement festivalManagement) {
		this.userAccountManagement = userAccountManagement;
		this.accountManagement = accountManagement;
		this.festivalManagement = festivalManagement;
	}

	/**
	 * checks which permissions the user has
	 * @return "redirect:/cart" if the user is a caterer, "redirect:/default-dashboard" if
	 * the user is logged in, "redirect:/login" if the user isn't logged in
	 */
	@GetMapping("/")
	public String index() {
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
	String removeAccount(@PathVariable("id") Long userId, Authentication authentication, Model model) {

		FestivalUserAccount festivalUserAccount = accountManagement.findById(userId).orElse(null);
		String username = authentication.getName();

		//check if user is assigned to a festival
		List<Festival> festivals = festivalManagement.findAll().stream().toList();

		for(Festival festival : festivals) {

			//check if user is an assigned festivalleiter
			if (festival.getLeiterId().equals(festivalUserAccount.getId())) {
				model.addAttribute("error", "Löschen nicht möglich! Mitarbeiter ist einem Festival zugeordnet.");
				model.addAttribute("message", "Hallo " + username);
				model.addAttribute("accounts", accountManagement.findAllFestivalUsers());
				return "accounts/accounts";
			}

			List<Area> areas = festival.getAreas();

			for (Area area : areas) {
				if (area.getAssignedUsers().contains(festivalUserAccount)) {
					model.addAttribute("error", "Löschen nicht möglich! Mitarbeiter ist einem Festival zugeordnet.");
					model.addAttribute("message", "Hallo " + username);
					model.addAttribute("accounts", accountManagement.findAllFestivalUsers());
					return "accounts/accounts";
				}
			}

		}

		//check if user is active user (if so -> don't let him delete)
		if(username.equals(festivalUserAccount.getUserAccount().getUsername())){
			model.addAttribute("error", "Eigenen Acccount löschen nicht möglich! Frage einen anderen Manager.");
			model.addAttribute("message", "Hallo " + username);
			model.addAttribute("accounts", accountManagement.findAllFestivalUsers());
			return "accounts/accounts";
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
			model.addAttribute("error", "Benutzername ist bereits vergeben!");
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

	@PostMapping("/account/search")
	@PreAuthorize("hasRole('MANAGER')")
	String searchUsers(@RequestParam("search") String search, Model model){
		System.out.println(search);
		Streamable<FestivalUserAccount> users = accountManagement.findAllFestivalUsers();
		List<FestivalUserAccount> searchedUsers	= new ArrayList<>();
		for (FestivalUserAccount festivalUserAccount : users) {
			String name = festivalUserAccount.getUserAccount().getUsername();
			if (name.contains(search)) {
				searchedUsers.add(accountManagement.findByUsername(name));
			}
		}
		model.addAttribute("searchedUsers", searchedUsers);
		model.addAttribute("accounts", accountManagement.findAllFestivalUsers());
		System.out.println(searchedUsers.stream());
		System.out.println(accountManagement.findAllFestivalUsers() + "hallo");
 		return "accounts/accounts";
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
			String editResult = editUserName(form, model, festivalUserAccount);
			if (editResult != null) {
				return editResult;
			}
		}

		if(!form.getPassword().isEmpty()){
			String editResult = editPassword(form, model, festivalUserAccount);
			if (editResult != null) {
				return editResult;
			}
		}

		if(form.getSalaryPerDay() != null) {
			String editResult = editSalary(form, model, festivalUserAccount);
			if (editResult != null) {
				return editResult;
			}
		}

		return "redirect:/accounts";
	}

	private String editUserName(EditForm form, Model model, FestivalUserAccount festivalUserAccount) {
		if(!accountManagement.findByUsername(form.getUsername()).equals(null)){
			addModelAttributesEdit(model, form, festivalUserAccount);
			model.addAttribute("error", "Benutzername ist bereits vergeben!");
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
		return null;
	}

	private String editPassword(EditForm form, Model model, FestivalUserAccount festivalUserAccount) {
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
		return null;
	}

	private String editSalary(EditForm form, Model model, FestivalUserAccount festivalUserAccount) {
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
		return null;
	}

	/**
	 * function to prevent repeating code for the softfails
	 * @param model
	 * @param form
	 * @param festivalUserAccount
	 */
	private void addModelAttributesEdit(Model model, EditForm form, FestivalUserAccount festivalUserAccount){
		model.addAttribute("editForm", form);
		model.addAttribute("userName", festivalUserAccount.getUserAccount().getUsername());
		model.addAttribute("currentSalary", festivalUserAccount.getSalaryPerDayNumber().toString());
		model.addAttribute("userId", festivalUserAccount.getId());
	}

	/**
	 * function to prevent repeating code for the softfails
	 * @param model
	 * @param form
	 */
	private void addModelAttributesRegister(Model model, RegistrationForm form){
		model.addAttribute("roles", AccountManagement.UserRole.values());
		model.addAttribute("registrationForm", form);
	}


}
