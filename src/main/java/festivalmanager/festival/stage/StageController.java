package festivalmanager.festival.stage;

import festivalmanager.artist.ArtistManagement;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.lineup.LineupEntry;
import festivalmanager.festival.lineup.LineupManagement;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@PreAuthorize("hasRole('FESTIVALLEITER')|| hasRole('MANAGER')")
public class StageController {
	private final StageManagement stageManagement;

	/**
	 * constructor for the stage controller
	 * @param stageManagement
	 */
	public StageController( StageManagement stageManagement) {
		Assert.notNull(stageManagement, "Stage management must not be null");
		this.stageManagement = stageManagement;
	}

	/**
	 * provides a view of the all stages
	 * @param model
	 * @return "stage"
	 */
	@GetMapping("/stage")
	public String stage(Model model) {
		model.addAttribute("stages", stageManagement.findAll());
		Map<Stage, Map<LocalDate, List<LineupEntry>>> stageLineupsMap = stageManagement.groupLineupsByDate();
		model.addAttribute("lineups", stageLineupsMap);
		Map<Long, List<LocalDate>> stageDatesMap = stageManagement.getStageDates(); // Implementiere diese Methode
		model.addAttribute("stageDatesMap", stageDatesMap);
		return "stage";
	}

	/**
	 * provides a lineup for the selected stage based on selected date
	 * @param stageId
	 * @param lineupDate
	 * @param model
	 * @return "stage-lineup"
	 */
	@GetMapping("/stage/show/{stageId}")
	public String showConcreteStage(@PathVariable("stageId") Long stageId, @RequestParam("date") LocalDate lineupDate, Model model) {
		if (stageId <= 0) {
			throw new IllegalArgumentException("Stage id must be greater than 0");
		}
		Assert.notNull(lineupDate, "Line up date must not be null");
		Stage stage = stageManagement.findById(stageId);

		Map<LocalDate, List<LineupEntry>> dateLineupMap = stageManagement.groupLineupsByDate().get(stage);
		List<LineupEntry> lineupEntries = dateLineupMap != null ? dateLineupMap.get(lineupDate) : null;

		if (lineupEntries == null) {
			throw new IllegalArgumentException("No lineup entries found for this date.");
		}

		model.addAttribute("stage", stage);
		model.addAttribute("lineupEntries", lineupEntries);
		model.addAttribute("lineupDate", lineupDate);

		return "stage-lineup";
	}
}
