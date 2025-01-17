package festivalmanager.festival;

import festivalmanager.festival.accounts.AccountManagement;
import festivalmanager.festival.area.Area;
import festivalmanager.location.Location;
import festivalmanager.location.LocationRepository;
import festivalmanager.festival.resources.ResourceManagement;
import jakarta.validation.Valid;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Streamable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * handles festival related requests to the server
 */
@Controller
public class FestivalController {

	private final FestivalManagement festivalManagement;
	private static final String UPLOAD_DIR = "uploads/";
	private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	private final UserAccountManagement userAccountManagement;
	private final ResourceManagement resourceManagement;
	private final LocationRepository locationRepository;
	private final AccountManagement accountManagement;

	/**
	 * Autowired constructor
	 * @param festivalManagement
	 */
	@Autowired
	public FestivalController(FestivalManagement festivalManagement, UserAccountManagement userAccountManagement, ResourceManagement resourceManagement, LocationRepository locationRepository, AccountManagement accountManagement) {
		this.festivalManagement = festivalManagement;
		this.userAccountManagement = userAccountManagement;
		this.resourceManagement = resourceManagement;
		this.locationRepository = locationRepository;
		this.accountManagement = accountManagement;
	}


	/**
	 * gets the festivalPlan to be editted by a FESTIVALLEITER or viewed
	 * @maps "/festivalPlan/{id}"
	 * @param id int festival
	 * @param model
	 * @return "festival/festival_plan"
	 */
	@GetMapping("/festivalPlan/{id}")
	public String getFestivalPlanById(@PathVariable("id") int id, Model model) {
		Festival festival = festivalManagement.findById(id);

		model.addAttribute("festival", festival);
		model.addAttribute("areas", festival.getAreas());

		return "festival/festival_plan";
	}

	/**
	 * gets the List of Festivals to choose a Plan
	 * @maps "/festivalPlan"
	 * @param model
	 * @return "festival/festival_plan"
	 */
	@GetMapping("/festivalPlan")
	public String getFestivalPlanById(Model model) {
		model.addAttribute("festivals", festivalManagement.findAll());

		return "festival/festival_plan";
	}

	/**
	 * gets the Festival creation dialogue
	 * @maps "/festival/create"
	 * @param model
	 * @return "festival/festival_create"
	 */
	@GetMapping("/festival/create")
	public String getFestivalCreator(Model model, FestivalCreateForm festivalCreateForm) {
		model.addAttribute("leiter",
			accountManagement
				.findAllFestivalUsers()
				.stream()
				.filter(account -> account.getUserAccount().getRoles().toList().contains(Role.of("FESTIVALLEITER")))
				.toList());
		System.out.println(model.getAttribute("leiter"));
		model.addAttribute("locations", locationRepository.findAll());
		return "festival/festival_create";
	}

	/**
	 * redirects edite dialogue for no id
	 * @maps "festival/edit"
	 * @param model
	 * @return "redirect:/festival/create"
	 */
	@GetMapping("festival/edit")
	public String getFestivalEditor(Model model) {
		Streamable<Festival> festivals = festivalManagement.findAll();
		model.addAttribute("festivals", festivals);

		return "festival/festival_edit";
	}

	/**
	 * gets festival edit dialogue
	 * @maps "festival/edit/{id}"
	 * @param model
	 * @param id int festival
	 * @return "festival/festival_edit"
	 */
	@GetMapping("festival/edit/{id}")
	public String getFestivalEditor(Model model, @PathVariable("id") int id) {
		Streamable<Festival> festivals = festivalManagement.findAll();
		Festival festival = festivalManagement.findById(id);
		model.addAttribute("festival", festival);
		model.addAttribute("festivals", festivals);
		model.addAttribute("areas", festival.getAreas());
		if (!model.containsAttribute("dayTicketPrice")) {
			model.addAttribute("dayTicketPrice", festival.getDayTicketPrice());
		}
		if (!model.containsAttribute("campTicketPrice")) {
			model.addAttribute("campTicketPrice", festival.getCampTicketPrice());
		}

		model.addAttribute("leiter", accountManagement.findAllFestivalUsers()
				.filter(festivalUser -> festivalUser.getUserAccount().getRoles().toList().contains(Role.of("FESTIVALLEITER"))));
		model.addAttribute("locations", locationRepository.findAll());
		return "festival/festival_edit";
	}


	/**
	 * creates a new festival
	 * @maps "/festival/create"
	 * @param festivalCreateForm String startDate, String endDate, String name, Long location, Integer festivalLeiter
	 * @return "redirect:edit/"+newId
	 */
	@PostMapping("/festival/create")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String createFestival(@Valid FestivalCreateForm festivalCreateForm, Errors result, Model model) {
		try{
			LocalDate test1 = LocalDate.parse(festivalCreateForm.getStartDate(), formatter);
			LocalDate test2 = LocalDate.parse(festivalCreateForm.getEndDate(), formatter);
		}catch (Exception e){
			model.addAttribute("error","bitte valides Datum eingeben");
			return getFestivalCreator(model, festivalCreateForm);
		}
		if (festivalCreateForm.getName().trim().isEmpty()) {
			model.addAttribute("error","Bitte Namen eingeben");
			return getFestivalCreator(model, festivalCreateForm);
		}
		if (festivalCreateForm.getLeiterWage().doubleValue() <= 0.0){
			model.addAttribute("error","Festivalleiter muss bezahlt werden");
			return getFestivalCreator(model, festivalCreateForm);
		}
		LocalDate localDateOfStartDate = LocalDate.parse(festivalCreateForm.getStartDate(), formatter);
		LocalDate localDateOfEndDate = LocalDate.parse(festivalCreateForm.getEndDate(), formatter);
		try {
			Festival festival = festivalManagement.newFestival(localDateOfStartDate, localDateOfEndDate, festivalCreateForm.getName(), festivalCreateForm.getLocation(), festivalCreateForm.getFestivalLeiter(), 0.0, 0.0, festivalCreateForm.getLeiterWage());
			return "redirect:edit/" + festival.getId();
		} catch (IllegalArgumentException e){
			model.addAttribute("error", e.getMessage());
			return getFestivalCreator(model, festivalCreateForm);
		}



	}

	/**
	 * deletes Map of current festival
	 * @maps "/festivalPlan/deleteMap"
	 * @param id int festival
	 * @return "redirect:/festivalPlan/" + id
	 */
	@PostMapping("/festivalPlan/deleteMap")
	@PreAuthorize("hasAnyRole('FESTIVALLEITER')|| hasRole('MANAGER')")
	public String deleteMap(@RequestParam("id") int id) {
		Festival festival = festivalManagement.findById(id);
		if (festival != null) {
			festival.deleteMap();
		}
		return "redirect:/festivalPlan/" + id;
	}

	/**
	 * deletes Map of current festival
	 * @maps "/festival/edit/deleteMap"
	 * @param id int festival
	 * @return "redirect:/festival/edit/" + id
	 */
	@PostMapping("/festival/edit/deleteMap")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String editDeleteMap(@RequestParam("id") int id) {
		Festival festival = festivalManagement.findById(id);
		if (festival != null) {
			festival.deleteMap();
		}
		return "redirect:/festival/edit/" + id;
	}

	/**
	 * updates a festival
	 * @param id int festival
	 * @param startDate String
	 * @param endDate String
	 * @param name String
	 * @param location Integer
	 * @param festivalLeiter UserAccount.UserAccountIdentifier
	 * @return "redirect:/festival/edit/" + id
	 */
	@PostMapping("/festival/update_festival")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String updateFestival(@RequestParam("id") int id,
							 @RequestParam("start") String startDate,
							 @RequestParam("end") String endDate,
							 @RequestParam("name") String name,
							 @RequestParam("locationId") Integer location,
							 @RequestParam("leiterId") Long festivalLeiter,
							 @RequestParam("leiterWage") Number leiterWage
								,Model model) {
		Festival festival = festivalManagement.findById(id);
		try{
			LocalDate test1 = LocalDate.parse(startDate, formatter);
			LocalDate test2 = LocalDate.parse(endDate, formatter);
		}catch (Exception e){
			model.addAttribute("error","Bitte valides Datum eingeben");
			return getFestivalEditor(model, id);
		}
		if (name.trim().isEmpty()) {
			model.addAttribute("error","Bitte Namen eingeben");
			return getFestivalEditor(model, id);
		}
		if (leiterWage.doubleValue() <= 0.0){
			model.addAttribute("error","Festivalleiter muss bezahlt werden");
			return getFestivalEditor(model, id);
		}
		if (festival != null) {
			LocalDate localDateOfStartDate = LocalDate.parse(startDate, formatter);
			LocalDate localDateOfEndDate = LocalDate.parse(endDate, formatter);
			festival.setStartDate(localDateOfStartDate);
			festival.setEndDate(localDateOfEndDate);
			festival.setName(name);
			festival.setLocation(location);
			festival.setLeiter(festivalLeiter);
			festival.setLeiterWage(Money.of(leiterWage, "EUR"));
			try {
			festivalManagement.updateFestival(festival);
			} catch (IllegalArgumentException e) {
				model.addAttribute("error", e.getMessage());
				return getFestivalEditor(model, id);
			}
		}
		return "redirect:/festival/edit/" + id;
	}


	/**
	 * uploads a new image for the current festival
	 * @maps "/festivalPlan/upload"
	 * @param file
	 * @param id int festival
	 * @param redirectAttributes
	 * @return "redirect:/festivalPlan/" + id
	 */
	@PostMapping("/festivalPlan/upload")
	@PreAuthorize("hasAnyRole('FESTIVALLEITER')")
	public String uploadFestivalPlanImage(@RequestParam("file") MultipartFile file,
										  @RequestParam("id") int id,
										  RedirectAttributes redirectAttributes) {
		if (file.isEmpty()) {
			redirectAttributes.addFlashAttribute("message", "upload a photo");
			return "redirect:/festivalPlan/" + id;
		}

		try {
			String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
			Path path = Paths.get(UPLOAD_DIR + fileName);


			// make sure dir exists
			Files.createDirectories(path.getParent());

			Files.write(path, file.getBytes());

			Festival festival = festivalManagement.findById(id);
			if (festival != null) {
				festival.deleteMap();
				festival.setMapPath("uploads/" + fileName);
				festivalManagement.updateFestival(festival);
			}

			redirectAttributes.addFlashAttribute("message", "uploaded: " + fileName);

		} catch (IOException e) {
			e.printStackTrace();
			redirectAttributes.addFlashAttribute("message", "failed: " + e.getMessage());
		}

		return "redirect:/festivalPlan/" + id;
	}

	/**
	 * edits the price of the festivaltickets
	 * @param dayTicketPrice
	 * @param campTicketPrice
	 * @param id
	 * @param redirectAttributes
	 * @return "redirect:/festival/edit/" + id
	 */
	@PostMapping("festival/edit/ticketPrice")
	public String editFestivalTicketPrice(@RequestParam(value = "dayticketPrice", required = false) Double dayTicketPrice,
										  @RequestParam(value = "campticketPrice", required = false) Double campTicketPrice,
										  @RequestParam("id") int id,
										  RedirectAttributes redirectAttributes,
										  Model model) {
		Festival festival = festivalManagement.findById(id);
		if (dayTicketPrice != null) {
			if (dayTicketPrice<=0){
				model.addAttribute("price_error","Preis muss über 0 sein");
				return getFestivalEditor(model, id);
			}
			festival.setDayTicketPrice(dayTicketPrice);
			redirectAttributes.addFlashAttribute("dayTicketPrice", dayTicketPrice);
		}
		if (campTicketPrice != null) {
			if (campTicketPrice<=0){
				model.addAttribute("price_error","Preis muss über 0 sein");
				return getFestivalEditor(model, id);
			}
			festival.setCampTicketPrice(campTicketPrice);
			redirectAttributes.addFlashAttribute("campTicketPrice", campTicketPrice);
		}
		festivalManagement.updateFestival(festival);

		return "redirect:/festival/edit/" + id;
	}


	/**
	 * uploads a new image for the current festival
	 * @maps "/festival/edit/upload"
	 * @param file MultipartFile
	 * @param id int festival
	 * @param redirectAttributes
	 * @return "redirect:/festival/edit/" + id
	 */
	@PostMapping("/festival/edit/upload")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String editUploadFestivalPlanImage(@RequestParam("file") MultipartFile file,
										  @RequestParam("id") int id,
										  RedirectAttributes redirectAttributes) {
		if (file.isEmpty()) {
			redirectAttributes.addFlashAttribute("message", "upload a photo");
			return "redirect:/festivalPlan/" + id;
		}

		try {
			String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
			Path path = Paths.get(UPLOAD_DIR + fileName);


			// make sure dir exists
			Files.createDirectories(path.getParent());

			Files.write(path, file.getBytes());

			Festival festival = festivalManagement.findById(id);
			if (festival != null) {
				festival.deleteMap();
				festival.setMapPath("uploads/" + fileName);
				festivalManagement.updateFestival(festival);
			}

			redirectAttributes.addFlashAttribute("message", "uploaded: " + fileName);

		} catch (IOException e) {
			e.printStackTrace();
			redirectAttributes.addFlashAttribute("message", "failed: " + e.getMessage());
		}

		return "redirect:/festival/edit/" + id;
	}

	/**
	 * gets the list of areas to edit
	 * @maps "festival/edit/areas/{id}"
	 * @param model
	 * @param id int festival
	 * @return "festival/festival_areas"
	 */
	@GetMapping("festival/edit/areas/{id}")
	public String getFestivalAreas(Model model, @PathVariable("id") int id) {
		Festival festival = festivalManagement.findById(id);
		model.addAttribute("festival", festival);
		return "festival/festival_areas";
	}

	/**
	 * edits an area
	 * @maps "festival/edit/areas/{id}/{areaId}"
	 * @param model
	 * @param id int festival
	 * @param areaId UUID area
	 * @return "festival/festival_areas"
	 */
	@GetMapping("festival/edit/areas/{id}/{areaId}")
	public String editArea(Model model, @PathVariable("id") int id, @PathVariable("areaId") UUID areaId){
		Festival festival = festivalManagement.findById(id);
		model.addAttribute("users", accountManagement.findAllFestivalUsers());
		model.addAttribute("resources", resourceManagement.findAll());
		model.addAttribute("festival", festival);
		model.addAttribute("area", festival.findAreaById(areaId));
		return "festival/festival_areas";
	}

	/**
	 * gets area creation dialogue
	 * @param model
	 * @param id int festival
	 * @return "festival/festival_areas_create"
	 */
	@GetMapping("festival/areas/create/{id}")
	public String getAreaCreator(Model model,@PathVariable("id") int id) {
		Festival festival = festivalManagement.findById(id);
		model.addAttribute("festival", festival);
		return "festival/festival_areas_create";
	}

	/**
	 * creates an area for a festival
	 * @maps "festival/areas/create"
	 * @param name
	 * @param model
	 * @param capacity Integer
	 * @param type String
	 * @param id int festival
	 * @return "redirect:/festival/edit/areas/" + festival.getId()
	 */
	@PostMapping("festival/areas/create")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String createArea(@RequestParam("name") String name, Model model,
							 @RequestParam("capacity") Integer capacity,
							 @RequestParam("type") String type,
							 @RequestParam("id") int id) {
		Festival festival = festivalManagement.findById(id);

		model.addAttribute("festival", festival);
		if(capacity == null){
			model.addAttribute("error", "Kapazität darf nicht leer sein!");
			return getAreaCreator(model,id);
		}

		if(name.trim().isEmpty()){
			model.addAttribute("error", "Name darf nicht leer sein!");
			return getAreaCreator(model,id);
		}

		try {
			Area area = new Area(name, Area.AreaType.valueOf(type), capacity, festival);
			festival.addArea(area);
			festivalManagement.updateFestival(festival);
			return "redirect:/festival/edit/areas/" + id + "/" + area.getId();
		} catch(Exception e){
			model.addAttribute("error", e.getMessage());
			return getAreaCreator(model,id);
		}
	}

	/**
	 * deletes an area
	 * @maps "festival/areas/delete"
	 * @param model
	 * @param id int festival
	 * @param areaId UUID area
	 * @return "redirect:/festival/edit/areas/" + id
	 */
	@PostMapping("festival/areas/delete")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String deleteArea(Model model, @RequestParam("id") int id, @RequestParam("areaId") UUID areaId){
		Festival festival = festivalManagement.findById(id);
		festival.removeArea(festival.findAreaById(areaId));
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/areas/" + id;
	}

	/**
	 * edits an area
	 * @maps "festival/areas/edit"
	 * @param id int festival
	 * @param model
	 * @param areaId UUID area
	 * @param name
	 * @param type String
	 * @param capacity Integer
	 * @return "redirect:/festival/edit/areas/" + id
	 */
	@PostMapping("festival/areas/edit")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String editArea(@RequestParam("id") int id, Model model,
						   @RequestParam("areaId") UUID areaId,
						   @RequestParam("name") String name,
						   @RequestParam("type") String type,
						   @RequestParam("capacity") Integer capacity) {
		Festival festival = festivalManagement.findById(id);
		try {
			Area area = festival.findAreaById(areaId);
			area.setName(name);
			area.setCapacity(capacity);
			area.setType(Area.AreaType.valueOf(type));
			festivalManagement.updateFestival(festival);
		} catch(Exception e){
			model.addAttribute("error", e.getMessage());
			return editArea(model,id,areaId);
		}

		if(name.trim().isEmpty()){
			model.addAttribute("error","Name darf nicht leer sein!");
			return editArea(model,id,areaId);
		}
		return "redirect:/festival/edit/areas/" + id + "/" + areaId;
	}

	/**
	 * unassigns a user from an area
	 * @maps "festival/areas/unassign"
	 * @param id int festival
	 * @param model
	 * @param areaId UUID area
	 * @param accountId UserAccount.UserAccountIdentifier
	 * @return "redirect:/festival/edit/areas/" + id
	 */
	@PostMapping("festival/areas/unassign")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String unassignUser(@RequestParam("id") int id, Model model,
							   @RequestParam("areaId") UUID areaId,
							   @RequestParam("accountId")Long accountId) {
		Festival festival = festivalManagement.findById(id);
		Area area = festival.findAreaById(areaId);
		try{
			area.unassignUser(accountId);
		}catch(Exception e){
			model.addAttribute("unassign_error", e.getMessage());
			return editArea(model,id,areaId);
		}
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/areas/" + id + "/" + areaId;
	}

	/**
	 * assigns a user to an area
	 * @maps "festival/areas/assign"
	 * @param id int festival
	 * @param model
	 * @param areaId UUID area
	 * @param user UserAccount.UserAccountIdentifier
	 * @return "redirect:/festival/edit/areas/" + id
	 */
	@PostMapping("festival/areas/assign")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String assignUser(@RequestParam("id") int id, Model model,
							 @RequestParam("areaId") UUID areaId,
							 @RequestParam("user")Long user,
							 @RequestParam("salary")Double salaryPerDay) {
		if(salaryPerDay <= 0){
			model.addAttribute("salary_error", "Gehalt darf nicht 0 oder negativ sein!");
			return editArea(model, id, areaId);
		}
		Festival festival = festivalManagement.findById(id);
		@Valid
		Area area = festival.findAreaById(areaId);
		area.assignUser(accountManagement.findById(user).orElse(null), salaryPerDay);
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/areas/" + id + "/" + areaId;
	}

	/**
	 * add a resource to an area
	 * @param id int festival
	 * @param model
	 * @param areaId UUID area
	 * @param resourceId Product.ProductIdentifier
	 * @return "redirect:/festival/edit/areas/" + id
	 */
	@PostMapping("festival/areas/add_resource")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String addResource(@RequestParam("id") int id, Model model,
							  @RequestParam("areaId") UUID areaId,
							  @RequestParam("resourceId") Product.ProductIdentifier resourceId) {
		Festival festival = festivalManagement.findById(id);
		@Valid
		Area area = festival.findAreaById(areaId);
		if(
			new BigDecimal(
				festivalManagement.findAll().map(
						fest -> fest.getAreas().stream()
							.filter(area1 -> !area1.getId().equals(areaId))
							.map(
								area1 -> area1.getResources().stream()
									.filter(aRA -> aRA.getResource().getId().equals(resourceId))
									.map(aRA -> aRA.getAmount())
									.reduce(0, Integer::sum)
							)
							.reduce(0, Integer::sum)
					)
					.stream().reduce(0, Integer::sum)
					+1
			)
				.compareTo(
					resourceManagement.getQuantity(
							resourceManagement.findById(
								resourceId
							)
						)
						.getAmount()
				) > 0
		){
			model.addAttribute("resource_error","verfügbare Menge von Mietobjekt schon in nutzung");
			return editArea(model,id,areaId);
		}
		area.addResource(resourceManagement.findById(resourceId));
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/areas/" + id + "/" + areaId;
	}

	/**
	 * edit the Qunatity of a resource assigned to an area
	 * @maps "festival/areas/edit_quantity"
	 * @param id int festival
	 * @param model
	 * @param areaId UUID area
	 * @param resourceId UUID assignedResourceAmount
	 * @param quantity Integer
	 * @return "redirect:/festival/edit/areas/" + id
	 */
	@PostMapping("festival/areas/edit_quantity")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String editQuantity(@RequestParam("id") int id, Model model,
							   @RequestParam("areaId") UUID areaId,
							   @RequestParam("resourceId") UUID resourceId,
							   @RequestParam("quantity") Integer quantity) {
	Festival festival = festivalManagement.findById(id);
	Area area = festival.findAreaById(areaId);
	if(quantity>0) {
		if(
			new BigDecimal(
				festivalManagement.findAll().map(
					fest -> fest.getAreas().stream()
						.filter(area1 -> !area1.getId().equals(areaId))
						.map(
							area1 -> area1.getResources().stream()
								.filter(aRA -> aRA.getId().equals(resourceId))
								.map(aRA -> aRA.getAmount())
								.reduce(0, Integer::sum)
						)
						.reduce(0, Integer::sum)
				)
				.stream().reduce(0, Integer::sum)
				+quantity
			)
			.compareTo(
				resourceManagement.getQuantity(
					resourceManagement.findById(
						area.getResources().stream()
							.filter(aRA -> aRA.getId().equals(resourceId))
							.map(aRA -> aRA.getResource().getId())
							.findFirst().orElse(null)
					)
				)
				.getAmount()
			) > 0
		){
		model.addAttribute("quantity_error","gewünschte Menge nicht verfügbar");
		return editArea(model,id,areaId);
		}
		area.changeResourceAmount(resourceId, quantity);
	}else{
		area.removeResource(resourceId);
	}
	festivalManagement.updateFestival(festival);
	return "redirect:/festival/edit/areas/" + id + "/" + areaId;
	}

	/**
	 * closes an area
	 * @maps "festival/areas/close"
	 * @param id int festival
	 * @param model
	 * @param areaId UUID area
	 * @return "redirect:/festival/edit/areas/"+ id
	 */
	@PostMapping("festival/areas/close")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String close(@RequestParam("id") int id, Model model,
						@RequestParam("areaId") UUID areaId){
		Festival festival = festivalManagement.findById(id);
		Area area = festival.findAreaById(areaId);
		area.close();
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/areas/"+ id;
	}

	/**
	 * opens an area
	 * @maps "festival/areas/open"
	 * @param id int festival
	 * @param model
	 * @param areaId UUID area
	 * @return "redirect:/festival/edit/areas/"+ id
	 */
	@PostMapping("festival/areas/open")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String open(@RequestParam("id") int id, Model model,
						@RequestParam("areaId") UUID areaId){
		Festival festival = festivalManagement.findById(id);
		Area area = festival.findAreaById(areaId);
		area.open();
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/areas/"+ id;
	}

	/**
	 * closes an area
	 * @maps "festivalPlan/areas/close"
	 * @param id int festival
	 * @param model
	 * @param areaId UUID area
	 * @return "redirect:/festivalPlan/"+ id
	 */
	@PostMapping("festivalPlan/areas/close")
	@PreAuthorize("hasAnyRole('FESTIVALLEITER')")
	public String planClose(@RequestParam("id") int id, Model model,
						@RequestParam("areaId") UUID areaId){
		Festival festival = festivalManagement.findById(id);
		Area area = festival.findAreaById(areaId);
		area.close();
		festivalManagement.updateFestival(festival);
		return "redirect:/festivalPlan/"+ id;
	}

	/**
	 * opens an area
	 * @maps "festivalPlan/areas/open"
	 * @param id int festival
	 * @param model
	 * @param areaId UUID area
	 * @return "redirect:/festivalPlan/" + id
	 */
	@PostMapping("festivalPlan/areas/open")
	@PreAuthorize("hasAnyRole('FESTIVALLEITER')")
	public String planOpen(@RequestParam("id") int id, Model model,
						   @RequestParam("areaId") UUID areaId) {
		Festival festival = festivalManagement.findById(id);
		Area area = festival.findAreaById(areaId);
		area.open();
		festivalManagement.updateFestival(festival);
		return "redirect:/festivalPlan/" + id;
	}

	/**
	 * uploads the legend for an Area
	 * @maps "festival/areas/upload_legend"
	 * @param id int festival
	 * @param model
	 * @param areaId UUID area
	 * @param legend String
	 * @return "redirect:/festival/edit/areas/"+ id
	 */
	@PostMapping("festival/areas/upload_legend")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String uploadLegend(@RequestParam("id") int id, Model model,
							   @RequestParam("areaId") UUID areaId,
							   @RequestParam("legend") String legend){
		Festival festival = festivalManagement.findById(id);
		Area area = festival.findAreaById(areaId);
		area.setLegend(legend);
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/areas/"+ id + "/" + areaId;
	}

	/**
	 * toggles the availability to be sold of a festival
	 * @maps "festival/edit/toggleSellability"
	 * @param id int festival
	 * @return "redirect:/festival/edit/" + id
	 */
	@PostMapping("festival/edit/toggleSellability")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String toggleSellability(@RequestParam("id") int id, Model model){
		Festival festival = festivalManagement.findById(id);
		Location location = locationRepository.findById(festival.getLocationId()).orElse(null);
		try {
			if (festival.getCapacity() > location.getCapacity()) {throw new IllegalArgumentException("Festivalgröße überschreitet Locationkapazität");}
			festival.setSellable(!festival.getSellable());
		}catch(Exception e){
			model.addAttribute("sellable_error", e.getMessage());
			return getFestivalEditor(model, id);
		}
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/" + id;
	}


}
