package festivalmanager.festival.lineup;

import festivalmanager.artist.ArtistManagement;
import festivalmanager.artist.EditForm;
import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.stage.Stage;
import festivalmanager.festival.stage.StageManagement;
import festivalmanager.festival.stage.StageRepository;
import jakarta.validation.Valid;
import org.salespointframework.time.Interval;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

@Controller
@PreAuthorize("hasRole('PLANUNGSTEAMMITGLIED') || hasRole('MANAGER')")
public class LineupController {

	private final LineupManagement lineupManagement;
	private final ArtistManagement artistManagement;
	private final FestivalManagement festivalManagement;
	private final StageManagement stageManagement;

	/**
	 * constructor fot the lineupcontroller
	 * @param lineupManagement
	 * @param artistManagement
	 * @param festivalManagement
	 */
	public LineupController(LineupManagement lineupManagement, ArtistManagement artistManagement, FestivalManagement festivalManagement, StageManagement stageManagement) {
		this.lineupManagement = lineupManagement;
		this.artistManagement = artistManagement;
		this.festivalManagement = festivalManagement;
		this.stageManagement = stageManagement;
	}


	/**
	 * getmapping for the lineups of the festival and adds the attributes
	 * @param id
	 * @param model
	 * @return "lineup/festival/lineups_festival"
	 */
	@GetMapping("/festival/edit/{id}/lineups")
	public String showLineupsOfFestival(@PathVariable int id, Model model){

		Festival festival = festivalManagement.findById(id);

		model.addAttribute("festival", festival);
		model.addAttribute("festivalName", "Festival: " + festival.getName());
		model.addAttribute("lineups", festival.getLineups());

		return "lineup/festival/lineups_festival";

	}

	/**
	 * getmapping for the given lineup in a festival and add the attributes
	 * @param festivalId
	 * @param lineupId
	 * @param model
	 * @return "lineup/festival/show_lineup
	 */
	@GetMapping("/festival/edit/{festivalId}/lineup/{lineupId}")
	public String showLineupOfFestival(@PathVariable("festivalId") int festivalId, @PathVariable("lineupId") Long lineupId, Model model){
		//Festival festival = festivalManagement.findById(festivalId);
		Lineup lineup = lineupManagement.findById(lineupId);
		//model.addAttribute("artistLineup", lineup.getArtistLineup());
		Festival festival = festivalManagement.findById(festivalId);
		model.addAttribute("artistLineup", lineup.getLineupEntries());
		model.addAttribute("name", "Lineup-Name: " + lineup.getName());
		model.addAttribute("date", "Datum: " + lineup.getDate());
		model.addAttribute("lineupid", "ID: " + lineup.getId());
		model.addAttribute("lineup", lineup);
		model.addAttribute("festivalName", "Festival: " + festival.getName());

		return "lineup/festival/show_lineup";
	}

	/**
	 * getmapping for the creation of a lineup of a festival and adding the attributes
	 * @param festivalId
	 * @param form
	 * @param model
	 * @return "lineup/festival/create_lineup"
	 */
	@GetMapping("/festival/edit/{festivalId}/lineup/create")
	public String showCreateLineupOfFestival(@PathVariable("festivalId") int festivalId, @Valid LineupForm form, Model model){
		Festival festival = festivalManagement.findById(festivalId);
		model.addAttribute("festivalId", festivalId);
		model.addAttribute("festivalName", "Festival: " + festival.getName());
		return "lineup/festival/create_lineup";
	}

	/**
	 * postmapping for the creation of a lineup for a festival and adding an attribute
	 * @param festivalId
	 * @param form
	 * @param model
	 * @return "redirect:/festival/edit/" + festivalId + "/lineups"
	 */
	@PostMapping("/festival/edit/{festivalId}/lineup/create")
	public String handleCreateLineupOfFestival(@PathVariable("festivalId") int festivalId, @Valid LineupForm form, Errors errors, Model model){
		if (errors.hasErrors()) {
			return "lineup/festival/lineups_festival";
		}
		model.addAttribute("festivalId", festivalId);
		Festival festival = festivalManagement.findById(festivalId);
		ArrayList<LocalDate> dates = festival.getDates();
		for (LocalDate date : dates) {
			if (form.getDate().equals(date)) {
				Lineup lineup = new Lineup(form.getDate(), form.getName());
				lineup.setFestival(festival);
				lineupManagement.save(lineup);
				return "redirect:/festival/edit/" + festivalId + "/lineups";
			}
		}
		errors.rejectValue("date", "NotInRange");
		return "lineup/festival/create_lineup";
	}

	/**
	 * postmapping for removing a lineup from a festival
	 * @param festivalId
	 * @param lineupId
	 * @param model
	 * @return "redirect:/festival/edit/" + festivalId + "/lineups"
	 */
	@PostMapping("/festival/edit/{festivalId}/lineup/{lineupId}/remove")
	public String removeLineupOfFestival(@PathVariable("festivalId") int festivalId, @PathVariable("lineupId") Long lineupId, Model model){
		Lineup lineup = lineupManagement.findById(lineupId);
		lineupManagement.removeLineup(lineupId);
		Festival festival = festivalManagement.findById(festivalId);
		festival.removeLineup(lineup);
		return "redirect:/festival/edit/" + festivalId + "/lineups";
	}

	/**
	 * getmapping for adding a lineup of a festival and adding attributes
	 * @param festivalId
	 * @param lineupId
	 * @param model
	 * @param form
	 * @return "/lineup/festival/add_artist"
	 */
	@GetMapping("/festival/edit/{festivalId}/lineup/{lineupId}/add")
	public String showLineupAddOfFestival(@PathVariable("festivalId") int festivalId, @PathVariable("lineupId") long lineupId, Model model, @Valid LineupEntryForm form){
		Festival festival = festivalManagement.findById(festivalId);
		model.addAttribute("lineupEntryForm", form);
		model.addAttribute("festivalId", festivalId);
		model.addAttribute("festivalName", "Festival: " + festival.getName());
		Lineup lineup = lineupManagement.findById(lineupId);
		model.addAttribute("artists", artistManagement.findAll());
		model.addAttribute("lineup", lineup);
		model.addAttribute("lineupForm", form);

		model.addAttribute("stages", stageManagement.findAll());
		return "/lineup/festival/add_artist";
	}

	/**
	 * postmapping for adding a lineup to a festival and adding attributes
	 * @param festivalId
	 * @param lineupId
	 * @param model
	 * @param form
	 * @return "redirect:/festival/edit/" + festivalId + "/lineup/" + lineupId
	 */
	@PostMapping("/festival/edit/{festivalId}/lineup/{lineupId}/add")
	public String handleLineupAddOfFestival(@PathVariable("festivalId") int festivalId, @PathVariable("lineupId") long lineupId, Model model, @Valid LineupEntryForm form, Errors errors){
		model.addAttribute("lineupEntryForm", form);

		Lineup lineup = lineupManagement.findById(lineupId);
		LocalDate lineupDate = lineup.getDate();
		LocalTime startTime = form.getStart();
		LocalTime endTime = form.getEnd();

		LocalDateTime startDateTime = lineupDate.atTime(startTime);
		LocalDateTime endDateTime = lineupDate.atTime(endTime);

		//check if artist available

		if(!artistManagement.findById(form.getArtistId()).isAvailable(startDateTime, endDateTime)){
			errors.rejectValue("end", "ArtistNotAvailable");

			Festival festival = festivalManagement.findById(festivalId);
			model.addAttribute("lineupEntryForm", form);
			model.addAttribute("festivalId", festivalId);
			model.addAttribute("festivalName", "Festival: " + festival.getName());

			model.addAttribute("artists", artistManagement.findAll());
			model.addAttribute("lineup", lineup);
			model.addAttribute("lineupForm", form);

			model.addAttribute("stages", stageManagement.findAll());

			return "lineup/festival/add_artist";
		}

		lineup.addArtist(artistManagement.findById(form.getArtistId()), startDateTime, endDateTime, stageManagement.findById(form.getStageId()));
		lineupManagement.save(lineup);
		return "redirect:/festival/edit/" + festivalId + "/lineup/" + lineupId;
	}

	/**
	 * getmapping for changing the name of a lineup adding attributes
	 * @param festivalId
	 * @param lineupId
	 * @param model
	 * @param form
	 * @return "lineup/festival/change_lineup_name"
	 */
	@GetMapping("/festival/edit/{festivalId}/lineup/{lineupId}/change-name")
	public String showLineupChangeNameOfFestival(@PathVariable("festivalId") int festivalId, @PathVariable("lineupId") long lineupId, Model model, festivalmanager.artist.EditForm form){
		Festival festival = festivalManagement.findById(festivalId);
		model.addAttribute("editForm", form);
		model.addAttribute("festivalId", festivalId);
		Lineup lineup = lineupManagement.findById(lineupId);
		model.addAttribute("lineupId", lineup.getId());
		model.addAttribute("festivalName", "Festival: " + festival.getName());

		return "lineup/festival/change_lineup_name";
	}

	/**
	 * postmapping for changing the name of a lineup in the festival
	 * @param festivalId
	 * @param lineupId
	 * @param model
	 * @param form
	 * @return "redirect:/festival/edit/" + festivalId + "/lineup/" + lineupId
	 */
	@PostMapping("/festival/edit/{festivalId}/lineup/{lineupId}/change-name")
	public String handleLineupChangeNameOfFestival(@PathVariable("festivalId") int festivalId, @PathVariable("lineupId") long lineupId, Model model, EditForm form){
		Lineup lineup = lineupManagement.findById(lineupId);
		lineup.setName(form.getName());
		lineupManagement.save(lineup);

		return "redirect:/festival/edit/" + festivalId + "/lineup/" + lineupId;
	}

	/**
	 * postmapping for the removing of a lineup and adding attributes
	 * @param festivalId
	 * @param lineupId
	 * @param lineupEntryId
	 * @param model
	 * @return "redirect:/festival/edit/" + festivalId + "/lineup/" + lineupId
	 */
	@PostMapping("/festival/edit/{festivalId}/lineup/{lineupId}/remove/{lineupEntryId}")
	public String removeLineupEntryOfFestival(@PathVariable("festivalId") int festivalId, @PathVariable Long lineupId, @PathVariable Long lineupEntryId, Model model){

		model.addAttribute("festivalId", festivalId);
		model.addAttribute("lineupId", lineupId);
		model.addAttribute("lineupEntryId", lineupEntryId);


		Lineup lineup = lineupManagement.findById(lineupId);
		LineupEntry lineupEntryToRemove = null;

		for(LineupEntry entry : lineup.getLineupEntries()){
			if(entry.getId().equals(lineupEntryId)){
				lineupEntryToRemove = entry;
			}
		}

		if(lineupEntryToRemove == null){throw new IllegalArgumentException("LineupEntry not found.");}

		lineup.getLineupEntries().remove(lineupEntryToRemove);
		lineupManagement.save(lineup);

		return "redirect:/festival/edit/" + festivalId + "/lineup/" + lineupId;
	}

	/**
	 * handels any IllegalExceptions
	 * @param ex
	 * @return returns a message of this Exception
	 */
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
	}
	//generell
	/*
	@GetMapping("/lineups")
	public String showLineups(Model model){
		model.addAttribute("lineups", lineupManagement.findAll());
		return "lineup/lineups";
	}

	@GetMapping("/lineup/create")
	public String showCreateLineup(@Valid LineupForm form, Model model){
		return "lineup/create_lineup";
	}

	@PostMapping("/lineup/create")
	public String handleCreateLineup(@Valid LineupForm form, Model model){
		Lineup lineup = new Lineup(form.getDate(), form.getName());
		lineupRepository.save(lineup);

		return "redirect:/lineups";
	}

	@PostMapping("/lineup/{id}/remove")
	public String removeLineup(@PathVariable("id") Long id, Model model){
		lineupManagement.removeLineup(id);
		return "redirect:/lineups";
	}

	@GetMapping("/lineup/{id}")
	public String showLineup(@PathVariable("id") Long id, Model model){
		Lineup lineup = lineupManagement.findById(id);
		//model.addAttribute("artistLineup", lineup.getArtistLineup());
		model.addAttribute("artistLineup", lineup.getLineupEntries());
		model.addAttribute("name", "Lineup-Name: " + lineup.getName());
		model.addAttribute("date", "Datum: " + lineup.getDate());
		model.addAttribute("lineupid", "ID: " + lineup.getId());
		model.addAttribute("lineup", lineup);

		return "lineup/show_lineup";
	}

	@GetMapping("/lineup/{id}/add")
	public String showLineupAdd(@PathVariable Long id, Model model, @Valid LineupEntryForm form){
		model.addAttribute("lineupEntryForm", form);

		Lineup lineup = lineupManagement.findById(id);
		model.addAttribute("artists", artistManagement.findAll());
		model.addAttribute("lineup", lineup);
		model.addAttribute("lineupForm", form);
		return "lineup/add_artist";
	}

	@PostMapping("/lineup/{id}/add")
	public String handleLineupAdd(@PathVariable Long id, Model model, @Valid LineupEntryForm form){
		model.addAttribute("lineupEntryForm", form);

		Lineup lineup = lineupManagement.findById(id);
		LocalDate lineupDate = lineup.getDate();
		LocalTime startTime = form.getStart();
		LocalTime endTime = form.getEnd();

		LocalDateTime startDateTime = lineupDate.atTime(startTime);
		LocalDateTime endDateTime = lineupDate.atTime(endTime);

		lineup.addArtist(artistManagement.findById(form.getArtistId()), startDateTime, endDateTime);
		lineupManagement.save(lineup);
		return "redirect:/lineup/" + id;
	}

	@GetMapping("lineup/{id}/change-name")
	public String showLineupChangeName(@PathVariable Long id, Model model, @Valid EditForm form){
		model.addAttribute("editForm", form);
		Lineup lineup = lineupManagement.findById(id);
		model.addAttribute("lineupId", lineup.getId());

		return "lineup/change_lineup_name";
	}

	@PostMapping("lineup/{id}/change-name")
	public String handleLineupChangeName(@PathVariable Long id, Model model, @Valid EditForm form){
		Lineup lineup = lineupManagement.findById(id);
		lineup.setName(form.getName());
		lineupRepository.save(lineup);

		return "redirect:/lineup/" + id;
	}

	@PostMapping("/lineup/{lineupId}/remove/{lineupEntryId}")
	public String removeLineupEntry(@PathVariable Long lineupId, @PathVariable Long lineupEntryId, Model model){
		Lineup lineup = lineupManagement.findById(lineupId);
		LineupEntry lineupEntryToRemove = null;

		for(LineupEntry entry : lineup.getLineupEntries()){
			if(entry.getId().equals(lineupEntryId)){
				lineupEntryToRemove = entry;
			}
		}

		if(lineupEntryToRemove == null){throw new IllegalArgumentException("LineupEntry not found.");}

		lineup.getLineupEntries().remove(lineupEntryToRemove);

		lineupRepository.save(lineup);

		return "redirect:/lineup/" + lineupId;
	}

	 */
}
