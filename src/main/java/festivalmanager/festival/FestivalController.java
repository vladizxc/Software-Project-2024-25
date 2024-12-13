package festivalmanager.festival;

import festivalmanager.festival.area.Area;
import festivalmanager.location.LocationRepository;
import festivalmanager.resources.ResourceManagement;
import jakarta.validation.Valid;
import org.salespointframework.catalog.Product;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Streamable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Controller
public class FestivalController {

	private final FestivalManagement festivalManagement;
	private static final String UPLOAD_DIR = "uploads/";
	private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	private final UserAccountManagement userAccountManagement;
	private final ResourceManagement resourceManagement;
	private final LocationRepository locationRepository;

	/**
	 * Autowired constructor
	 * @param festivalManagement
	 */
	@Autowired
	public FestivalController(FestivalManagement festivalManagement, UserAccountManagement userAccountManagement, ResourceManagement resourceManagement, LocationRepository locationRepository) {
		this.festivalManagement = festivalManagement;
		this.userAccountManagement = userAccountManagement;
		this.resourceManagement = resourceManagement;
		this.locationRepository = locationRepository;
	}


	/**
	 * gets the festivalPlan to be editted by a FESTIVALLEITER or viewed
	 * @maps "/festivalPlan/{id}"
	 * @param id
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
	public String getFestivalCreator(Model model) {
		model.addAttribute("leiter",
			userAccountManagement
				.findAll()
				.stream()
				.filter(account -> account.getRoles().toList().contains(Role.of("FESTIVALLEITER")))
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
	 * @param id
	 * @return "festival/festival_edit"
	 */
	@GetMapping("festival/edit/{id}")
	public String getFestivalEditor(Model model, @PathVariable("id") int id) {
		Streamable<Festival> festivals = festivalManagement.findAll();
		Festival festival = festivalManagement.findById(id);
		model.addAttribute("festival", festival);
		model.addAttribute("festivals", festivals);
		model.addAttribute("areas", festival.getAreas());
		model.addAttribute("leiter",
			userAccountManagement
				.findAll()
				.stream()
				.filter(account -> account.getRoles().toList().contains(Role.of("FESTIVALLEITER")))
				.toList());
		model.addAttribute("locations", locationRepository.findAll());
		return "festival/festival_edit";
	}


	/**
	 * creates a new festival
	 * @maps "/festival/create"
	 * @param name
	 * @param startDate
	 * @param endDate
	 * @param location
	 * @param festivalLeiter
	 * @return "redirect:edit/"+newId
	 */
	@PostMapping("/festival/create")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String createFestival(@RequestParam("name") String name,
								 @RequestParam("date") String startDate,
								 @RequestParam("date2") String endDate,
								 @RequestParam("locations") Integer location,
								 @RequestParam("Festivalleiter") UserAccount.UserAccountIdentifier festivalLeiter) {
		LocalDate localDateOfStartDate = LocalDate.parse(startDate, formatter);
		LocalDate localDateOfEndDate = LocalDate.parse(endDate, formatter);
		return "redirect:edit/" + festivalManagement.newFestival(localDateOfStartDate, localDateOfEndDate, name, location, festivalLeiter).getId();
	}

	/**
	 * deletes Map of current festival
	 * @maps "/festivalPlan/deleteMap"
	 * @param id
	 * @return "redirect:/festivalPlan/" + id
	 */
	@PostMapping("/festivalPlan/deleteMap")
	@PreAuthorize("hasAnyRole('FESTIVALLEITER')")
	public String deleteMap(@RequestParam("id") int id) {
		Festival festival = festivalManagement.findById(id);
		if (festival != null) {
			festival.deleteMap();
		}
		return "redirect:/festivalPlan/" + id;
	}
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
	 * updates dates of current festival
	 * @maps "/festival/update_date"
	 * @param id
	 * @param startDate
	 * @param endDate
	 * @return "redirect:/festival/edit/" + id
	 */
	@PostMapping("/festival/update_festival")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String updateFestival(@RequestParam("id") int id,
							 @RequestParam("start") String startDate,
							 @RequestParam("end") String endDate,
							 @RequestParam("name") String name,
							 @RequestParam("locationId") Integer location,
							 @RequestParam("leiterId") UserAccount.UserAccountIdentifier festivalLeiter) {
		Festival festival = festivalManagement.findById(id);
		if (festival != null) {
			LocalDate localDateOfStartDate = LocalDate.parse(startDate, formatter);
			LocalDate localDateOfEndDate = LocalDate.parse(endDate, formatter);
			festival.setStartDate(localDateOfStartDate);
			festival.setEndDate(localDateOfEndDate);
			festival.setName(name);
			festival.setLocation(location);
			festival.setLeiter(festivalLeiter);
			festivalManagement.updateFestival(festival);
		}
		return "redirect:/festival/edit/" + id;
	}


	/**
	 * uploads a new image for the current festival
	 * @maps "/festivalPlan/upload"
	 * @param file
	 * @param id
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
	@GetMapping("festival/edit/areas/{id}")
	public String getFestivalAreas(Model model, @PathVariable("id") int id) {
		Festival festival = festivalManagement.findById(id);
		model.addAttribute("festival", festival);
		return "festival/festival_areas";
	}
	@GetMapping("festival/edit/areas/{id}/{areaId}")
	public String editArea(Model model, @PathVariable("id") int id, @PathVariable("areaId") UUID areaId){
		Festival festival = festivalManagement.findById(id);
		model.addAttribute("users", userAccountManagement.findAll());
		model.addAttribute("resources", resourceManagement.findAll());
		model.addAttribute("festival", festival);
		model.addAttribute("area", festival.findAreaById(areaId));
		return "festival/festival_areas";
	}
	@GetMapping("festival/areas/create/{id}")
	public String getAreaCreator(Model model,@PathVariable("id") int id) {
		Festival festival = festivalManagement.findById(id);
		model.addAttribute("festival", festival);
		return "festival/festival_areas_create";
	}
	@PostMapping("festival/areas/create")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String createArea(@RequestParam("name") String name, Model model,
							 @RequestParam("capacity") Integer capacity,
							 @RequestParam("type") String type,
							 @RequestParam("id") int id) {
		Festival festival = festivalManagement.findById(id);
		model.addAttribute("festival", festival);
		@Valid
		Area area = new Area(name, Area.AreaType.valueOf(type), capacity,festival);
		festival.addArea(area);
		festivalManagement.updateFestival(festival);

		return "redirect:/festival/edit/areas/" + festival.getId();
	}
	@PostMapping("festival/areas/delete")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String deleteArea(Model model, @RequestParam("id") int id, @RequestParam("areaId") UUID areaId){
		Festival festival = festivalManagement.findById(id);
		festival.removeArea(festival.findAreaById(areaId));
		return "redirect:/festival/edit/areas/" + festival.getId();
	}
	@PostMapping("festival/areas/edit")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String editArea(@RequestParam("id") int id, Model model,
						   @RequestParam("areaId") UUID areaId,
						   @RequestParam("name") String name,
						   @RequestParam("type") String type,
						   @RequestParam("capacity") Integer capacity) {
		Festival festival = festivalManagement.findById(id);
		@Valid
		Area area = festival.findAreaById(areaId);
		area.setName(name);
		area.setCapacity(capacity);
		area.setType(Area.AreaType.valueOf(type));
		festival.updateArea(area);
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/areas/" + festival.getId();
	}
	@PostMapping("festival/areas/unassign")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String unassignUser(@RequestParam("id") int id, Model model,
							   @RequestParam("areaId") UUID areaId,
							   @RequestParam("accountId")UserAccount.UserAccountIdentifier accountId) {
		Festival festival = festivalManagement.findById(id);
		@Valid
		Area area = festival.findAreaById(areaId);
		area.unassignUser(accountId);
		festival.updateArea(area);
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/areas/" + festival.getId();
	}
	@PostMapping("festival/areas/assign")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String assignUser(@RequestParam("id") int id, Model model,
							 @RequestParam("areaId") UUID areaId,
							 @RequestParam("user")UserAccount.UserAccountIdentifier user) {
		Festival festival = festivalManagement.findById(id);
		@Valid
		Area area = festival.findAreaById(areaId);
		area.assignUser(userAccountManagement.get(user).orElse(null));
		festival.updateArea(area);
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/areas/" + festival.getId();
	}
	@PostMapping("festival/areas/add_resource")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String addResource(@RequestParam("id") int id, Model model,
							  @RequestParam("areaId") UUID areaId,
							  @RequestParam("resourceId") Product.ProductIdentifier resourceId) {
		Festival festival = festivalManagement.findById(id);
		@Valid
		Area area = festival.findAreaById(areaId);
		area.addResource(resourceManagement.findById(resourceId));
		festival.updateArea(area);
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/areas/" + festival.getId();
	}
	@PostMapping("festival/areas/edit_quantity")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String editQuantity(@RequestParam("id") int id, Model model,
							   @RequestParam("areaId") UUID areaId,
							   @RequestParam("resourceId") UUID resourceId,
							   @RequestParam("quantity") Integer quantity) {
	Festival festival = festivalManagement.findById(id);
	Area area = festival.findAreaById(areaId);
	if(quantity>0) {
		area.changeResourceAmount(resourceId, quantity);
	}else{
		area.removeResource(resourceId);
	}
	festival.updateArea(area);
	festivalManagement.updateFestival(festival);
	return "redirect:/festival/edit/areas/" + festival.getId();
	}
	@PostMapping("festival/areas/close")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String close(@RequestParam("id") int id, Model model,
						@RequestParam("areaId") UUID areaId){
		Festival festival = festivalManagement.findById(id);
		Area area = festival.findAreaById(areaId);
		area.close();
		festival.updateArea(area);
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/areas/"+ festival.getId();
	}
	@PostMapping("festival/areas/open")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String open(@RequestParam("id") int id, Model model,
						@RequestParam("areaId") UUID areaId){
		Festival festival = festivalManagement.findById(id);
		Area area = festival.findAreaById(areaId);
		area.open();
		festival.updateArea(area);
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/areas/"+ festival.getId();
	}
	@PostMapping("festivalPlan/areas/close")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String planClose(@RequestParam("id") int id, Model model,
						@RequestParam("areaId") UUID areaId){
		Festival festival = festivalManagement.findById(id);
		Area area = festival.findAreaById(areaId);
		area.close();
		festival.updateArea(area);
		festivalManagement.updateFestival(festival);
		return "redirect:/festivalPlan/"+ festival.getId();
	}
	@PostMapping("festivalPlan/areas/open")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String planOpen(@RequestParam("id") int id, Model model,
						   @RequestParam("areaId") UUID areaId) {
		Festival festival = festivalManagement.findById(id);
		Area area = festival.findAreaById(areaId);
		area.open();
		festival.updateArea(area);
		festivalManagement.updateFestival(festival);
		return "redirect:/festivalPlan/" + festival.getId();
	}
	@PostMapping("festival/areas/upload_legend")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String uploadLegend(@RequestParam("id") int id, Model model,
							   @RequestParam("areaId") UUID areaId,
							   @RequestParam("legend") String legend){
		Festival festival = festivalManagement.findById(id);
		Area area = festival.findAreaById(areaId);
		area.setLegend(legend);
		festival.updateArea(area);
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/areas/"+ festival.getId();
	}
	@PostMapping("festival/edit/toggleSellability")
	@PreAuthorize("hasAnyRole('MANAGER', 'PLANUNGSTEAMMITGLIED')")
	public String toggleSellability(@RequestParam("id") int id){
		Festival festival = festivalManagement.findById(id);
		festival.setSellable(!festival.getSellable());
		festivalManagement.updateFestival(festival);
		return "redirect:/festival/edit/" + id;
	}

}
