package kickstart.festivalPlan;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

public class LineUp {
	@GetMapping("/festivallineup")
	public String getFestivalLineupById(@PathVariable("id") int id, Model model) {
		return "festival/lineup_edit";
	}
}
