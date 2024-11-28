package festivalmanager.lineup;

import festivalmanager.artist.ArtistManagement;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Controller
public class LineupController {

	private final LineupManagement lineupManagement;
	private final ArtistManagement artistManagement;
	private final LineupRepository lineupRepository;

	public LineupController(LineupManagement lineupManagement, ArtistManagement artistManagement, LineupRepository lineupRepository){
		this.lineupManagement = lineupManagement;
		this.artistManagement = artistManagement;
		this.lineupRepository = lineupRepository;
	}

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
}
