package festivalmanager.lineup;

import festivalmanager.artist.ArtistManagement;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import javax.sound.sampled.Line;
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

	@PostMapping("/lineup/{id}/remove")
	public String removeLineup(@PathVariable("id") Long id, Model model){
		lineupManagement.removeLineup(id);
		return "redirect:/lineups";
	}

	@GetMapping("/lineup/{id}")
	public String showLineup(@PathVariable("id") Long id, Model model){
		Lineup lineup = lineupManagement.findById(id);
		model.addAttribute("artistLineup", lineup.getArtistLineup());
		model.addAttribute("name", "Lineup-Name: " + lineup.getName());
		model.addAttribute("date", "Datum: " + lineup.getDate());
		model.addAttribute("lineupid", "ID: " + lineup.getId());
		model.addAttribute("lineup", lineup);

		System.out.println("Artist Lineup: " + lineup.getArtistLineup());
		return "lineup/show_lineup";
	}

	@GetMapping("/lineup/{id}/add")
	public String showLineupAdd(@PathVariable Long id, Model model, @Valid LineupForm form){
		Lineup lineup = lineupManagement.findById(id);
		model.addAttribute("artists", artistManagement.findAll());
		model.addAttribute("lineup", lineup);
		model.addAttribute("lineupForm", form);
		return "lineup/add_artist";
	}

	@PostMapping("/lineup/{id}/add")
	public String handleLineupAdd(@PathVariable Long id, Model model, @Valid LineupForm form){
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
}
