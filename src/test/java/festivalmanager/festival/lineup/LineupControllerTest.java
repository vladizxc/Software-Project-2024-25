package festivalmanager.festival.lineup;

import festivalmanager.artist.Artist;
import festivalmanager.artist.ArtistManagement;
import festivalmanager.artist.EditForm;
import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;

import festivalmanager.festival.lineup.*;
import festivalmanager.festival.stage.Stage;
import festivalmanager.festival.stage.StageManagement;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.DirectFieldBindingResult;
import org.springframework.validation.Errors;

import java.time.LocalDate;
import java.time.LocalTime;

@SpringBootTest
@Transactional
@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
public class LineupControllerTest {
	@Autowired
	LineupController lineupController;
	@Autowired
	LineupManagement lineupManagement;
	@Autowired
	ArtistManagement artistManagement;
	@Autowired
	FestivalManagement festivalManagement;
	@Autowired
	StageManagement stageManagement;

	@Test
	public void contextLoads(){
		Assertions.assertNotNull(lineupController);
		Assertions.assertNotNull(lineupManagement);
		Assertions.assertNotNull(artistManagement);
		Assertions.assertNotNull(festivalManagement);
		Assertions.assertTrue(artistManagement.findAll().stream().count() > 1);
		Assertions.assertTrue(lineupManagement.findAll().stream().count() > 1);
		Assertions.assertTrue(festivalManagement.findAll().stream().count() > 1);
	}
	@Test
	public void testShowLineupsOfFestival(){
		Festival festival = new Festival(1,LocalDate.parse("2020-02-02"), LocalDate.parse("2020-02-05"),"Festival1", 1, null, 10.0, 10.0,Money.of(5,"EUR"));
		Model model = new ExtendedModelMap();
		String returnedView = lineupController.showLineupsOfFestival(festival.getId(), model);
		Assertions.assertEquals("lineup/festival/lineups_festival", returnedView);
	}
	@Test
	public void testShowLineupOfFestival(){
		Festival festival = festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-03-02"), "festival123", 1, null, 10.0, 10.0,5);
		Model model = new ExtendedModelMap();
		Lineup lineup = lineupManagement.createLineup(festival, LocalDate.parse("2020-02-02"), "lineup1");
		String returnedView = lineupController.showLineupOfFestival(festival.getId(), lineup.getId(), model);
		Assertions.assertEquals("lineup/festival/show_lineup", returnedView);
	}
	@Test
	public void testShowCreateLineupOfFestival(){
		Model model = new ExtendedModelMap();
		LineupForm form = new LineupForm(LocalDate.parse("2020-02-02"), "lineupform");
 		Festival festival = festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-03-02"), "festival123", 1, null, 10.0, 10.0, 5);
		String returnedView = lineupController.showCreateLineupOfFestival(festival.getId(), form, model);
		Assertions.assertEquals("lineup/festival/create_lineup", returnedView);
	}
	@Test
	public void testHandleCreateLineupOfFestival(){
		Model model = new ExtendedModelMap();
		LineupForm form = new LineupForm(LocalDate.parse("2020-02-02"), "lineupform");
		Errors result = new DirectFieldBindingResult(form, "lineupForm");
		Festival festival = festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-03-02"), "festival123", 1, null, 10.0, 10.0,5);
		String returnedView = lineupController.handleCreateLineupOfFestival(festival.getId(), form, result, model);
		Assertions.assertEquals("redirect:/festival/edit/" + festival.getId() + "/lineups", returnedView);
	}
	@Test
	public void testRemoveLineupOfFestival(){
		Model model = new ExtendedModelMap();
		Festival festival = festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-03-02"), "festival123", 1, null, 10.0, 10.0,5);
		Lineup lineup = lineupManagement.createLineup(festival, LocalDate.parse("2020-02-02"), "lineup1");
		String returnedView = lineupController.removeLineupOfFestival(festival.getId(),lineup.getId() ,model);
		Assertions.assertEquals("redirect:/festival/edit/" + festival.getId() + "/lineups", returnedView);
	}
	@Test
	public void testShowLineupAddOfFestival(){
		Model model = new ExtendedModelMap();
		Festival festival = festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-03-02"), "festival123", 1, null, 10.0, 10.0,5);
		Lineup lineup = lineupManagement.createLineup(festival, LocalDate.parse("2020-02-02"), "lineup1");
		Artist artist = artistManagement.createArtist("LeBron James", Money.of(5000, "USD"));
		Stage stage = stageManagement.createStage(Long.valueOf(1), "Bühne1", festival);
		LineupEntryForm form = new LineupEntryForm(artist.getId(), LocalTime.of(15,15,15), LocalTime.of(16,15,15), stage.getId());
		String returnedView = lineupController.showLineupAddOfFestival(festival.getId(),lineup.getId() ,model, form);
		Assertions.assertEquals("/lineup/festival/add_artist", returnedView);
	}
	@Test
	public void testHandleLineupAddOFFestival(){
		Model model = new ExtendedModelMap();
		Festival festival = festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-03-02"), "festival123", 1, null, 10.0, 10.0,5);
		Lineup lineup = lineupManagement.createLineup(festival, LocalDate.parse("2020-02-02"), "lineup1");
		Artist artist = artistManagement.createArtist("LeBron James", Money.of(5000, "USD"));
		Stage stage = stageManagement.createStage(Long.valueOf(1), "Bühne1", festival);
		LineupEntryForm form = new LineupEntryForm(artist.getId(), LocalTime.of(15,15,15), LocalTime.of(16,15,15), stage.getId());
		String returnedView = lineupController.handleLineupAddOfFestival(festival.getId(),lineup.getId() ,model, form, null);
		Assertions.assertEquals("redirect:/festival/edit/" + festival.getId() + "/lineup/" + lineup.getId(), returnedView);
	}
	@Test
	public void testShowLineupChangeNameOfFestival(){
		Model model = new ExtendedModelMap();
		Festival festival = festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-03-02"), "festival123", 1, null, 10.0, 10.0,5);
		Lineup lineup = lineupManagement.createLineup(festival, LocalDate.parse("2020-02-02"), "lineup1");
		EditForm form = new EditForm("EditForm", 4000);
		String returnedView = lineupController.showLineupChangeNameOfFestival(festival.getId(),lineup.getId() ,model, form);
		Assertions.assertEquals("lineup/festival/change_lineup_name", returnedView);
	}
	@Test
	public void testHandleLineupChangeNameOfFestival(){
		Model model = new ExtendedModelMap();
		Festival festival = festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-03-02"), "festival123", 1, null, 10.0, 10.0,5);
		Lineup lineup = lineupManagement.createLineup(festival, LocalDate.parse("2020-02-02"), "lineup1");
		EditForm form = new EditForm("EditForm", 4000);
		String returnedView = lineupController.handleLineupChangeNameOfFestival(festival.getId(),lineup.getId() ,model, form);
		Assertions.assertEquals("redirect:/festival/edit/" + festival.getId() + "/lineup/" + lineup.getId(), returnedView);
	}


}
