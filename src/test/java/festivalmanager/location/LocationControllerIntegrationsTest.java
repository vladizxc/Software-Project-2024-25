package festivalmanager.location;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
public class LocationControllerIntegrationsTest {

	@Autowired
	private LocationRepository locationRepository;

	@Autowired
	private LocationController locationController;

	@Test
	void testLocationControllerConstructor_isNull() throws Exception {
		Executable executable = () -> {new LocationController(null);};
		assertThrows(IllegalArgumentException.class, executable, "LocationController must not be null");
	}

	@Test
	void testLocationControllerConstructor_isNotNull() throws Exception {
		Executable executable = () -> {new LocationController(locationRepository);};
		Assertions.assertNotNull(executable, "LocationController must not be null");
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testLocations_noLocations() throws Exception {

		locationRepository.deleteAll();

		Model model = new ExtendedModelMap();
		String returnedView = locationController.locations(model);
		Assertions.assertEquals("location", returnedView);

		Assertions.assertEquals(0, locationRepository.count());
		Assertions.assertTrue(model.containsAttribute("locations"));
		Assertions.assertTrue(model.containsAttribute("message"));
		Assertions.assertEquals("Noch keine Locations vorhanden", model.getAttribute("message"));
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testLocations_withLocations() throws Exception {
		int secureRandomId = LocationRepository.secureRandom.nextInt(1_000_000);
		Location location = new Location(secureRandomId, "Location", "123", 6000);
		locationRepository.save(location);

		Model model = new ExtendedModelMap();
		String returnedView = locationController.locations(model);

		Assertions.assertEquals("location", returnedView);
		Assertions.assertEquals(6, locationRepository.count());
		Assertions.assertTrue(model.containsAttribute("locations"));
		Assertions.assertNotNull(location);
		Assertions.assertFalse(model.containsAttribute("message"));
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testAddLocation() throws Exception {
		String returnedView = locationController.addLocation();
		Assertions.assertEquals("add-location", returnedView);
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testAddNewLocation_nameIsNull() throws Exception {
		Executable executable = () -> {locationController.addNewLocation(null, "123", 4000, new ExtendedModelMap());};
		assertThrows(NullPointerException.class, executable, "Name must not be null");
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testAddNewLocation_addressIsNull() throws Exception {
		Executable executable = () -> {locationController.addNewLocation("name", null, 4000, new ExtendedModelMap());};
		assertThrows(NullPointerException.class, executable, "Address must not be null");
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testAddNewLocation_argumentsValid() throws Exception {
		locationController.addNewLocation("name", "123", 5000, new ExtendedModelMap());
		Assertions.assertNotNull(locationRepository);
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testAddNewLocation_view() throws Exception {
		String returnedView = locationController.addNewLocation("name", "123", 5000, new ExtendedModelMap());
		Assertions.assertEquals("redirect:/locations", returnedView);
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testBackToLocationFromAdd() throws Exception {
		String returnedView = locationController.backToLocationFromAdd();
		Assertions.assertEquals("redirect:/locations", returnedView);
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testEdit_locationIsNull() throws Exception {
		Model model = new ExtendedModelMap();

		String returnedView = locationController.edit(null, model);
		assertTrue(model.containsAttribute("error"));
		assertEquals("Fehler beim auswählen der Location!", model.getAttribute("error"));
		assertEquals("location", returnedView);
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testEdit() throws Exception {
		int secureRandomId = LocationRepository.secureRandom.nextInt(1_000_000);
		Location location = new Location(secureRandomId, "Location", "123", 7000);
		locationRepository.save(location);
		Model model = new ExtendedModelMap();

		String returnedView = locationController.edit(location, model);
		Assertions.assertEquals("edit-location", returnedView);
		Assertions.assertEquals(6, locationRepository.count());
		Assertions.assertTrue(model.containsAttribute("selectedLocation"));
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testChangeName_locationIsNull() throws Exception {
		Model model = new ExtendedModelMap();
		String returnedView = locationController.changeName(null, "lock", model);
		assertTrue(model.containsAttribute("error"));
		assertTrue(model.containsAttribute("selectedLocation"));
		assertEquals("Fehler beim auswählen der Location!", model.getAttribute("error"));
		assertEquals("edit-location", returnedView);

	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testChangeName_nameIsNull() throws Exception {
		Location location = new Location(1, "Location", "123", null);
		Assertions.assertThrows(NullPointerException.class, () -> {locationController.changeName(location, null, new ExtendedModelMap());});
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testChangeName_validArguments() throws Exception {
		Location location = new Location(1, "Location", "123", 7000);
		locationRepository.save(location);

		locationController.changeName(location, "newName", new ExtendedModelMap());
		Assertions.assertEquals("newName", location.getName());
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testChangeName_view() throws Exception {
		Location location = new Location(1, "Location", "123", 7000);
		String returnedView = locationController.changeName(location, "newName", new ExtendedModelMap());
		Assertions.assertEquals("redirect:/locations/edit/" + location.getId(), returnedView);
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testChangeAddress_locationIsNull() throws Exception {
		Assertions.assertThrows(NullPointerException.class, () -> {locationController.changeAddress(null, "123", null);});
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testChangeAddress_addressIsNull() throws Exception {
		Location location = new Location(1, "Location", "123", null);
		Assertions.assertThrows(NullPointerException.class, () -> {locationController.changeAddress(location, null, null);});
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testChangeAddress_validArguments() throws Exception {
		Location location = new Location(1, "Location", "123", 7000);
		locationRepository.save(location);
		locationController.changeAddress(location, "newAddress", null	);
		Assertions.assertEquals("newAddress", location.getAddress());
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testChangeAddress_view() throws Exception {
		Location location = new Location(1, "Location", "123", null);
		String returnedView = locationController.changeAddress(location, "newAddress", null);
		Assertions.assertEquals("redirect:/locations/edit/" + location.getId(), returnedView);
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testDelete_locationIsNull() throws Exception {
		Assertions.assertThrows(NullPointerException.class, () -> {locationController.delete(null, null);});
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testDelete_validLocation() throws Exception {
		int secureRandomId = LocationRepository.secureRandom.nextInt(1_000_000);
		Location location = new Location(secureRandomId, "Location", "123", 9000);
		locationRepository.save(location);
		Assertions.assertEquals(6, locationRepository.count());
		locationController.delete(location, null);
		Assertions.assertEquals(5, locationRepository.count());
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testDelete_view() throws Exception {
		Location location = new Location(1, "Location", "123", null);
		String returnedView = locationController.delete(location, null);
		Assertions.assertEquals("redirect:/locations", returnedView);
	}

	@Test
	@WithMockUser(roles = {"MANAGER", "PLANUNGSTEAMMITGLIED"})
	void testBackToLocationFromEdit(){
		String returnedView = locationController.backToLocationFromEdit();
		Assertions.assertEquals("redirect:/locations", returnedView);
	}
}
