package festivalmanager.resources;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Streamable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import javax.money.Monetary;
import java.util.List;
import java.util.stream.Stream;

@SpringBootTest
@Transactional
@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
public class ResourceControllerTests {
	@Autowired
	private ResourceManagement resourceManagement;
	@Autowired
	private ResourceController resourceController;
	@Test
	public void testRecources(){
		Model model = new ExtendedModelMap();
		String returnedView = resourceController.resources(model);
		Assertions.assertEquals("redirect:/resources/edit", returnedView);
	}
	@Test
	public void testEdit(){
		Model model = new ExtendedModelMap();
		String returnedView = resourceController.edit(model);
		Assertions.assertEquals("resources/resources_edit", returnedView);
	}
	@Test
	public void testEditWithId(){
		Model model = new ExtendedModelMap();
		Resource resource = resourceManagement.newResource("name", "Stage",
			Monetary.getDefaultAmountFactory()
			.setCurrency(Monetary.getCurrency("EUR"))
			.setNumber(43)
			.create());
		String returnedView = resourceController.edit(model, resource.getId());
		Assertions.assertEquals("resources/resources_edit", returnedView);
		Assertions.assertEquals("name",
			((Resource)model.getAttribute("resource"))
			.getName());
		Assertions.assertEquals("Stage",
			((Resource)model.getAttribute("resource"))
			.getCategory());
		Assertions.assertEquals("43",
			((Resource)model.getAttribute("resource"))
			.getPrice()
			.getNumber()
			.toString());
		Assertions.assertEquals(0,
			((Quantity)model.getAttribute("quantity"))
			.getAmount().intValue());
		Assertions.assertEquals(resourceManagement.findAll().stream().toList(),
			((Streamable<Resource>)model.getAttribute("resources")).stream().toList());
	}
	@Test
	public void testCreate(){
		Model model = new ExtendedModelMap();
		String returnedView = resourceController.create(model);
		Assertions.assertEquals("resources/resources_create", returnedView);
	}
	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSMITGLIED"})
	public void testCreatePost(){
		Model model = new ExtendedModelMap();
		List<Resource> before = resourceManagement.findAll().stream().toList();
		String returnedView = resourceController.create("name", 43.0, "Stage", model);
		List<Resource> after = resourceManagement.findAll().stream().filter(f->!before.contains(f)).toList();
		Assertions.assertEquals(1, after.size());
		Resource resource = after.get(0);
		Assertions.assertEquals("name", resource.getName());
		Assertions.assertEquals(43.0, resource.getPrice().getNumber().doubleValue());
		Assertions.assertEquals("Stage", resource.getCategory());
		Assertions.assertEquals("redirect:/resources/edit/"+resource.getId(), returnedView);

	}
	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSMITGLIED"})
	public void testEditPost(){
		Model model = new ExtendedModelMap();
		Resource resource = resourceManagement.newResource("name", "Stage",
			Monetary.getDefaultAmountFactory()
				.setCurrency(Monetary.getCurrency("EUR"))
				.setNumber(43)
				.create());
		String returnedView = resourceController.edit(model,
			resource.getId(),
			"newname",
			23.0,
			"toilet",
			12);
		resourceController.edit(model, resource.getId());
		Assertions.assertEquals("redirect:/resources/edit/"+resource.getId(), returnedView);
		Assertions.assertEquals("newname",
			((Resource)model.getAttribute("resource"))
			.getName());
		Assertions.assertEquals(23.0,
			(((Resource) model.getAttribute("resource"))
			.getPrice()
			.getNumber()
			.doubleValue()));
		Assertions.assertEquals("toilet",
			((Resource)model.getAttribute("resource"))
			.getCategory());
		Assertions.assertEquals(12, ((Quantity)model.getAttribute("quantity")).getAmount().intValue());

	}
	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSMITGLIED"})
	public void testDelete(){
		Model model = new ExtendedModelMap();
		Resource resource = resourceManagement.newResource("name", "Stage",
			Monetary.getDefaultAmountFactory()
				.setCurrency(Monetary.getCurrency("EUR"))
				.setNumber(43)
				.create());
		List<Resource> before = resourceManagement.findAll().stream().toList();
		String returnedView = resourceController.delete(model, resource.getId());
		List<Resource> after = resourceManagement.findAll().stream().toList();
		Assertions.assertEquals(1, before.stream().filter(f->!after.contains(f)).count());
		Assertions.assertEquals("redirect:/resources/edit", returnedView);
	}
}
