package festivalmanager.location;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashSet;
import java.util.Set;

@Controller
@PreAuthorize("hasRole('MANAGER') || hasRole('PLANUNGSTEAMMITGLIED')")
public class LocationController {

	private final LocationRepository locationRepository;

	/**
	 * constructor for LocationController with
	 * @param locationRepository location repository
	 */
	public LocationController(LocationRepository locationRepository) {
		Assert.notNull(locationRepository, "LocationRepository must not be null");
		this.locationRepository = locationRepository;
	}

	/**
	 * provides a view of the locations
	 * @param model model
	 * @return "location"
	 */
	@GetMapping("/locations")
	String locations(Model model) {
		model.addAttribute("locations", locationRepository.findAll());
		if (locationRepository.count() == 0) {
			model.addAttribute("message", "Noch keine Locations vorhanden");
		}
		return "location";
	}

	/**
	 * provides a view for adding new locations
	 * @return "add-location"
	 */
	@PostMapping("/locations/add")
	String addLocation() {
		return "add-location";
	}

	/**
	 * method to add new location with
	 * @param newName name
	 * @param address address
	 * @return "redirect:/locations"
	 */
	@PostMapping("/locations/add/new")
	String addNewLocation(@RequestParam("name") String newName, @ModelAttribute("address") String address, @RequestParam("capacity") int capacity, Model model) {

		if(newName.trim().isEmpty() || address.trim().isEmpty()){
			model.addAttribute("error", "Es dürfen keine Felder leer sein!");
			return "add-location";
		}

		int secureRandomId = LocationRepository.secureRandom.nextInt(1_000_000);
		Set<String> names = new HashSet<>();
		for (Location location : locationRepository.findAll()) {
			names.add(location.getName());
		}
		boolean found = false;
		for (String name : names){
			if  (name.equals(newName)){
				found = true;
			}
		}
		if (found) {
			model.addAttribute("error", "Der Name ist schon vergeben!");
			return "add-location";
		}
		Location location = new Location(secureRandomId, newName, address, capacity);
		locationRepository.save(location);
		return "redirect:/locations";
	}

	/**
	 * method to go back to the location-view from adding new location
	 * @return "redirect:/locations"
	 */
	@PostMapping("/locations/add/back")
	String backToLocationFromAdd(){
		return "redirect:/locations";
	}

	/**
	 * provides a view of the editing selected location
	 * @param selectedLocation location
	 * @param model model
	 * @return "edit-location"
	 */
	@GetMapping("/locations/edit/{location}")
	String edit(@PathVariable("location") Location selectedLocation, Model model) {

		if(selectedLocation.equals(null)){
			model.addAttribute("error", "Fehler beim auswählen der Location!");
			return "add-location";
		}
		model.addAttribute("selectedLocation", selectedLocation);
		return "edit-location";
	}

	/**
	 * method to change the name of the selected location
	 * @param selectedLocation location
	 * @param newName new name
	 * @return "redirect:/locations/edit/" + selectedLocation.getId()
	 */
	@PostMapping("/locations/edit/{location}/change-name")
	String changeName(@PathVariable("location") Location selectedLocation, @RequestParam("name") String newName, Model model) {

		if(newName.trim().isEmpty()){
			model.addAttribute("error", "Das Namensfeld darf nicht leer sein!");
			model.addAttribute("selectedLocation", selectedLocation);
			return "edit-location";
		}

		if(selectedLocation.equals(null)){
			model.addAttribute("error", "Fehler beim auswählen der Location!");
			model.addAttribute("selectedLocation", selectedLocation);
			return "edit-location";
		}

		Set<String> names = new HashSet<>();
		for (Location location : locationRepository.findAll()) {
			names.add(location.getName());
		}
		boolean found = false;
		for (String name : names){
			if  (name.equals(newName)){
				found = true;
			}
		}
		if (found) {
			model.addAttribute("selectedLocation", selectedLocation);
			model.addAttribute("error", "Der Name ist schon vergeben!");
			return "edit-location";
		}
		selectedLocation.setName(newName);
		locationRepository.save(selectedLocation);
		return "redirect:/locations/edit/" + selectedLocation.getId();
	}

	/**
	 * method to change address of the selected location
	 * @param selectedLocation location
	 * @param address new address
	 * @return "redirect:/locations/edit/" + selectedLocation.getId()
	 */
	@PostMapping("locations/edit/{location}/change-address")
	String changeAddress(@PathVariable("location") Location selectedLocation, @RequestParam("address") String address, Model model) {

		if(address.trim().isEmpty()){
			model.addAttribute("error", "Das Adressfeld darf nicht leer sein!");
			model.addAttribute("selectedLocation", selectedLocation);
			return "edit-location";
		}

		if(selectedLocation.equals(null)){
			model.addAttribute("error", "Fehler beim auswählen der Location!");
			model.addAttribute("selectedLocation", selectedLocation);
			return "edit-location";
		}

		selectedLocation.setAddress(address);
		locationRepository.save(selectedLocation);
		return "redirect:/locations/edit/" + selectedLocation.getId();
	}

	@PostMapping("locations/edit/{location}/change-capacity")
	String changeCapacity(@PathVariable("location") Location selectedLocation, @RequestParam("capacity") Integer capacity) {
		Assert.notNull(selectedLocation, "Location must not be null");
		Assert.notNull(capacity, "Capacity must not be null");
		selectedLocation.setCapacity(capacity);
		locationRepository.save(selectedLocation);
		return "redirect:/locations/edit/" + selectedLocation.getId();
	}

	/**
	 * method to delete selected location
	 * @param selectedLocation location
	 * @return "redirect:/locations"
	 */
	@PostMapping("locations/edit/{location}/delete")
	String delete(@PathVariable("location") Location selectedLocation, Model model) {
		if(selectedLocation.equals(null)){
			model.addAttribute("error", "Fehler beim auswählen der Location!");
			return "edit-location";
		}
		locationRepository.delete(selectedLocation);
		return "redirect:/locations";
	}

	/**
	 * method to go back to the location-view from editing
	 * @return "redirect:/locations"
	 */
	@PostMapping("locations/edit/{location}/back")
	String backToLocationFromEdit() {
		return "redirect:/locations";
	}
}
