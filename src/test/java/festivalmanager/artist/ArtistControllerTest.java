package festivalmanager.artist;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;


@SpringBootTest
@Transactional
@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
public class ArtistControllerTest {
	@Autowired
	ArtistController artistController;
	@Autowired
	ArtistManagement artistManagement;

	@Test
	public void contextLoads(){
		Assertions.assertNotNull(artistController);
		Assertions.assertNotNull(artistManagement);
		Assertions.assertTrue(artistManagement.findAll().stream().count() > 1);
	}
	@Test
	public void testShowArtist(){
		Model model = new ExtendedModelMap();
		String returnedView = artistController.showArtists(model);
		Assertions.assertEquals("artist/artists", returnedView);
	}
	@Test
	public void testShowCreateArtist(){
		RegistrationForm form = null;
		Model model = new ExtendedModelMap();
		String returnedView = artistController.showCreateArtist(model, form);
		Assertions.assertEquals("artist/create_artist", returnedView);
	}
	@Test
	public void testHandleCreateArtists(){
		RegistrationForm form = new RegistrationForm("Jasper", 123);
		Errors result = new BeanPropertyBindingResult(new Object(), "dummy");
		Model model = new ExtendedModelMap();
		String returnedView = artistController.handleCreateArtist(form, model, result);
		Assertions.assertEquals("redirect:/artists", returnedView);
	}
	@Test
	public void testRemoveArtist(){
		Artist artist = artistManagement.createArtist("LeBron James", Money.of(5000, "USD"));
		Long amount = artistManagement.findAll().stream().count();
		artistController.removeArtist(artist.getId());
		Assertions.assertEquals(artistManagement.findAll().stream().count(), amount - 1);
	}
	@Test
	public void testShowEditArtist(){
		Artist artist = artistManagement.createArtist("LeBron James", Money.of(5000, "USD"));
		Model model = new ExtendedModelMap();
		EditForm form = new EditForm("LeBron James", 5000);
		String ReturnedView = artistController.showEditArtist(artist.getId(), model, form);
		Assertions.assertEquals(ReturnedView, "artist/edit_artist");
	}
	@Test
	public void testHandleEditArtist(){
		EditForm form = new EditForm("Jasper", 123);
		Artist artist = artistManagement.createArtist("LeBron James", Money.of(5000, "USD"));
		Errors result = new BeanPropertyBindingResult(new Object(), "dummy");
		Model model = new ExtendedModelMap();
		String returnedView = artistController.handleEditArtist(form, artist.getId(), model, result);
		Assertions.assertEquals("redirect:/artists", returnedView);
	}


}
