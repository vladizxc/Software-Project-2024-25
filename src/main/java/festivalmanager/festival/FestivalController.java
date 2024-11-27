package festivalmanager.festival;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Controller
public class FestivalController {

	private final FestivalManagement festivalManagement;
	private static final String UPLOAD_DIR = "uploads/";
	private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	@Autowired
	public FestivalController(FestivalManagement festivalManagement) {
		this.festivalManagement = festivalManagement;
	}


	@GetMapping("/festivalPlan/{id}")
	public String getFestivalPlanById(@PathVariable("id") int id, Model model) {
		Festival festival = festivalManagement.findById(id);

		model.addAttribute("festival", festival);

		return "festival/festival_plan";
	}

	@GetMapping("/festival/create")
	public String getFestivalCreator(Model model) {

		return "festival/festival_create";
	}

	@GetMapping("festival/edit")
	public String getFestivalEditor(Model model) {
		return "redirect:/festival/create";
	}

	@GetMapping("festival/edit/{id}")
	public String getFestivalEditor(Model model, @PathVariable("id") int id) {
		Streamable<Festival> festivals = festivalManagement.findAll();
		Festival festival = festivalManagement.findById(id);
		model.addAttribute("festival", festival);
		model.addAttribute("festivals", festivals);
		return "festival/festival_edit";
	}


	@PostMapping("/festival/create")
	public String createFestival(@RequestParam("name") String name,
								 @RequestParam("date") String startDate,
								 @RequestParam("date2") String endDate,
								 @RequestParam("locations") String location,
								 @RequestParam("Festivalleiter") String festivalleiter) {
		int id = (int) festivalManagement.count() + 1;
		LocalDate localDateOfStartDate = LocalDate.parse(startDate, formatter);
		LocalDate localDateOfEndDate = LocalDate.parse(endDate, formatter);
		Festival festivalPlan = new Festival(id, localDateOfStartDate, localDateOfEndDate, name);
		festivalManagement.save(festivalPlan);
		return "redirect:edit/" + id;
	}

	@PostMapping("/festivalPlan/deleteMap")
	public String deleteMap(@RequestParam("id") int id) {
		Festival festival = festivalManagement.findById(id);
		if (festival != null) {
			festival.deleteMap();
		}
		return "redirect:/festivalPlan/" + id;
	}

	@PostMapping("/festival/update_date")
	public String updateDate(@RequestParam("id") int id, @RequestParam("start") String startDate, @RequestParam("end") String endDate) {
		Festival festival = festivalManagement.findById(id);
		if (festival != null) {
			LocalDate localDateOfStartDate = LocalDate.parse(startDate, formatter);
			LocalDate localDateOfEndDate = LocalDate.parse(endDate, formatter);
			festival.setStartDate(localDateOfStartDate);
			festival.setEndDate(localDateOfEndDate);
			festivalManagement.save(festival);
		}
		return "redirect:/festival/edit/" + id;
	}


	@PostMapping("/festivalPlan/upload")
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
				festivalManagement.save(festival);
			}

			redirectAttributes.addFlashAttribute("message", "uploaded: " + fileName);

		} catch (IOException e) {
			e.printStackTrace();
			redirectAttributes.addFlashAttribute("message", "failed: " + e.getMessage());
		}

		return "redirect:/festivalPlan/" + id;
	}
}
