package festivalmanager.festival;

import festivalmanager.accounts.AccountManagement;
import festivalmanager.accounts.FestivalUserAccount;
import festivalmanager.festival.area.Area;
import festivalmanager.resources.Resource;
import festivalmanager.resources.ResourceManagement;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Streamable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@SpringBootTest
@Transactional
@WithMockUser
public class FestivalControllerTest {
	@Autowired
	UserAccountManagement userAccountManagement;
	@Autowired
	ResourceManagement resourceManagement;
	@Autowired
	FestivalManagement festivalManagement;
	@Autowired
	FestivalController festivalController;
	@Autowired
	private AccountManagement accountManagement;

	//some Tests are dependent on data initializer
	@Test
	public void testGetFestivalById() throws Exception {
		Model model = new ExtendedModelMap();
		String returnedView = festivalController.getFestivalPlanById(1, model);
		Assertions.assertEquals("festival/festival_plan", returnedView);
		Assertions.assertEquals("Festival1",((Festival)model.getAttribute("festival")).getName());
	}
	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSMITGLIED"})
	public void testCreateFestival() throws Exception {
		Errors result = Mockito.mock(Errors.class);
		Model model = new ExtendedModelMap();
		List<Integer> before = festivalManagement.findAll().stream().map(Festival::getId).toList();
		String returnedView = festivalController.createFestival(new FestivalCreateForm("a","2020-02-02","2020-02-05", 1L, 5),result,model);
		List<Festival> after = festivalManagement.findAll().stream().filter(f->!before.contains(f.getId())).toList();
		festivalController.getFestivalEditor(model,1);
		Assertions.assertEquals(1, after.size());
		Festival festival = after.get(0);
		Assertions.assertEquals("redirect:edit/"+festival.getId(), returnedView);
		Assertions.assertEquals("a",festival.getName());
		Assertions.assertEquals("2020-02-02", festival.getStringOfStartDate());
		Assertions.assertEquals("2020-02-05", festival.getStringOfEndDate());
	}
	@Test
	public void testGetFestivalCreator(){
		Model model = new ExtendedModelMap();

		FestivalCreateForm festivalCreateForm = Mockito.mock(FestivalCreateForm.class);
		String returnedView = festivalController.getFestivalCreator(model, festivalCreateForm);
		Assertions.assertEquals("festival/festival_create", returnedView);
	}
	@Test
	public void getFestivalEditor(){
		Model model = new ExtendedModelMap();
		String returnedView = festivalController.getFestivalEditor(model);
		Assertions.assertEquals("festival/festival_edit", returnedView);
		returnedView = festivalController.getFestivalEditor(model, 1);
		Assertions.assertEquals("festival/festival_edit", returnedView);
		Assertions.assertEquals("Festival1", ((Festival)model.getAttribute("festival")).getName());
		//Assertions.assertEquals(3,((Streamable<?>) model.getAttribute("festivals")).stream().count());
	}
	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSMITGLIED"})
	public void testUpdateFestival(){
		Model model = new ExtendedModelMap();
		String returnedView = festivalController.updateFestival(1, "2020-01-02", "2020-01-08", "name", 1,null, model);
		Assertions.assertEquals("redirect:/festival/edit/1", returnedView);
		festivalController.getFestivalPlanById(1, model);
		Assertions.assertEquals("2020-01-02", ((Festival)model.getAttribute("festival")).getStringOfStartDate());
		Assertions.assertEquals("2020-01-08", ((Festival)model.getAttribute("festival")).getStringOfEndDate());
	}
	@Test
	@WithMockUser(roles = {"FESTIVALLEITER"})
	public void testMapData(){
		Model model = new ExtendedModelMap();
		MultipartFile file = new MockMultipartFile("test","a".getBytes());
		RedirectAttributes redirectAttributes = Mockito.mock(RedirectAttributes.class);
		String returnedView = festivalController.uploadFestivalPlanImage(file, 1, redirectAttributes);
		Assertions.assertEquals("redirect:/festivalPlan/1", returnedView);
		festivalController.getFestivalPlanById(1, model);
		Festival festival = (Festival)model.getAttribute("festival");
		System.out.println("Map Path before deletion: " + festival.getMapPath());
		Assertions.assertTrue(Files.exists(Paths.get(festival.getMapPath())));
		returnedView = festivalController.deleteMap(1);
		System.out.println("Returned view after deletion: " + returnedView);
		System.out.println("Map Path after deletion: " + festival.getMapPath());
		Assertions.assertEquals("redirect:/festivalPlan/1", returnedView);
		Assertions.assertFalse(Files.exists(Paths.get(festival.getMapPath())));

	}
	@Test
	public void testGetFestivalAreas(){
		Model model = new ExtendedModelMap();
		String returnedView = festivalController.getFestivalAreas(model, 1);
		Assertions.assertEquals("festival/festival_areas", returnedView);
		Assertions.assertEquals("Festival1",((Festival)model.getAttribute("festival")).getName());
	}

	@Test
	public void testGetAreaCreator(){
		Model model = new ExtendedModelMap();
		String returnedView = festivalController.getAreaCreator(model, 1);
		Assertions.assertEquals("festival/festival_areas_create", returnedView);
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSMITGLIED"})
	public void testGetFestivalArea(){
		festivalManagement
			.findById(1)
			.getAreas()
			.stream()
			.toList()
			.stream()
			.forEach(festivalManagement.findById(1)::removeArea);
		Model model = new ExtendedModelMap();
		String returnedView = festivalController.createArea("Area1",model, 4, "STAGE", 1);
		UUID id = festivalManagement.findById(1).getAreas().stream().findFirst().get().getId();
		Assertions.assertEquals("redirect:/festival/edit/areas/" + 1 + "/" + id, returnedView);
		returnedView = festivalController.editArea(model,1, id);
		Assertions.assertEquals("festival/festival_areas", returnedView);
		Assertions.assertEquals(festivalManagement.findById(1), ((Festival)model.getAttribute("festival")));
		Assertions.assertEquals(festivalManagement.findById(1).findAreaById(id),((Area)model.getAttribute("area")));
		Assertions.assertEquals(resourceManagement.findAll().stream().toList(),
			((Streamable<Resource>)model.getAttribute("resources")).stream().toList());
		Assertions.assertEquals(accountManagement.findAllFestivalUsers().stream().toList(),
			((Streamable<FestivalUserAccount>) model.getAttribute("users")).stream().toList());
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSMITGLIED"})
	public void testEditArea(){
		festivalManagement
			.findById(1)
			.getAreas()
			.stream()
			.toList()
			.stream()
			.forEach(festivalManagement.findById(1)::removeArea);
		Model model = new ExtendedModelMap();
		String returnedView = festivalController.createArea("Area1",model, 4, "STAGE", 1);
		UUID id = festivalManagement.findById(1).getAreas().stream().findFirst().get().getId();
		Assertions.assertEquals("redirect:/festival/edit/areas/" + 1 + "/" + id, returnedView);
		returnedView = festivalController.editArea(1,model, id, "newName", "CATERING", 23);
		Assertions.assertEquals("redirect:/festival/edit/areas/" + 1 + "/" + id, returnedView);
		festivalController.editArea(model, 1, id);
		Assertions.assertEquals("newName", ((Area)model.getAttribute("area")).getName());
		Assertions.assertEquals("CATERING", ((Area)model.getAttribute("area")).getType().getTypeName());
		Assertions.assertEquals(23, ((Area)model.getAttribute("area")).getCapacity());
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSMITGLIED"})
	public void testDeleteArea(){
		Model model = new ExtendedModelMap();
		festivalManagement
			.findById(1)
			.getAreas()
			.stream()
			.toList()
			.stream()
			.forEach(festivalManagement.findById(1)::removeArea);
		String returnedView = festivalController.createArea("Area1",model, 4, "STAGE", 1);
		UUID id = festivalManagement.findById(1).getAreas().stream().findFirst().get().getId();
		Assertions.assertEquals("redirect:/festival/edit/areas/" + 1 + "/" + id, returnedView);
		long before = festivalManagement.findById(1).getAreas().stream().count();
		returnedView = festivalController.deleteArea(model, 1, id);
		Assertions.assertEquals("redirect:/festival/edit/areas/" + 1, returnedView);
		Assertions.assertEquals(before -1, festivalManagement.findById(1).getAreas().stream().count());
	}

}
