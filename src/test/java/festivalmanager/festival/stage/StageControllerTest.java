package festivalmanager.festival.stage;

import festivalmanager.festival.accounts.AccountManagement;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.lineup.LineupManagement;
import festivalmanager.festival.stage.StageController;
import festivalmanager.festival.stage.StageManagement;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
public class StageControllerTest {
	@Autowired
	StageManagement stageManagement;
	@Autowired
	StageController stageController;
	@Autowired
	FestivalManagement festivalManagement;
	@Autowired
	AccountManagement accountManagement;
	@Autowired
	LineupManagement lineupManagement;

	@Test
	void testConstructor_stageManagementIsNotNull() {
		assertThrows(IllegalArgumentException.class, () -> new StageController(null));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testStage() {
		Model model = new ExtendedModelMap();
		String returnedView = stageController.stage(model);

		Assertions.assertNotNull(returnedView);
		Assertions.assertTrue(model.containsAttribute("stages"));
		Assertions.assertTrue(model.containsAttribute("lineups"));
		Assertions.assertTrue(model.containsAttribute("stageDatesMap"));
		Assertions.assertEquals("stage", returnedView);
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testShowConcreteStage_negativeId(){
		Model model = new ExtendedModelMap();
		LocalDate returnedDate = LocalDate.now();
		assertThrows(IllegalArgumentException.class, () -> stageController.showConcreteStage(Long.valueOf(-1), returnedDate, model));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testShowConcreteStage_idIsZero(){
		Model model = new ExtendedModelMap();
		LocalDate returnedDate = LocalDate.now();
		assertThrows(IllegalArgumentException.class, () -> stageController.showConcreteStage(Long.valueOf(0), returnedDate, model));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testShowConcreteStage_dateIsNull(){
		Model model = new ExtendedModelMap();
		assertThrows(IllegalArgumentException.class, () -> stageController.showConcreteStage(Long.valueOf(1), null, model));
	}

	@Test
	@WithMockUser(roles = "FESTIVALLEITER")
	void testShowConcreteStage_emptyList(){
		Model model = new ExtendedModelMap();
		LocalDate returnedDate = LocalDate.now();
		assertThrows(IllegalArgumentException.class, () -> stageController.showConcreteStage(Long.valueOf(1), returnedDate, model));
	}
}
