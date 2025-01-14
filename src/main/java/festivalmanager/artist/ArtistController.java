package festivalmanager.artist;

import jakarta.validation.Valid;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
@PreAuthorize("hasRole('MANAGER') || hasRole('FESTIVALLEITER') || hasRole('PLANUNGSTEAMMITGLIED')")
public class 	ArtistController {

	private final ArtistManagement artistManagement;

	/**
	 * constructor for the artistcontroller
	 * @param artistManagement
	 */
	public ArtistController(ArtistManagement artistManagement){
		this.artistManagement = artistManagement;
	}

	/**
	 * getmapping for the showing of the artist
	 * @param model
	 * @return "artist/artists"
	 */
	@GetMapping("/artists")
	public String showArtists(Model model){
		model.addAttribute("artists", artistManagement.findAll());
		return "artist/artists";
	}

	/**
	 * getmapping for the creation of an artist
	 * @param model
	 * @param form
	 * @return "artist/create_artist"
	 */
	@GetMapping("/artist/create")
	public String showCreateArtist(Model model, RegistrationForm form){
		model.addAttribute("registrationForm", form);
		return "artist/create_artist";
	}

	/**
	 * postmapping for the creation of an artist
	 * @param form
	 * @param model
	 * @param errors
	 * @return "create_artist" if it throws any errors, "redirect:/artists" if its successful
	 */
	@PostMapping("/artist/create")
	public String handleCreateArtist(@Valid RegistrationForm form, Model model, Errors errors){


		Money price = Money.of(form.getPrice(), "EUR");

		//check if name is unique
		List<Artist> artists = artistManagement.findAll().stream().toList();

		for(Artist artist : artists){
			if(form.getName().equals(artist.getName())){
				errors.rejectValue("name", "ArtistNameAlreadyExists");
				model.addAttribute("registrationForm", form);
				return "artist/create_artist";
			}
		}

		//check if artistprice is 0 or below 0
		if(price.isNegativeOrZero()){
			errors.rejectValue("price", "ArtistPriceZeroOrLower");
			model.addAttribute("registrationForm", form);
			return "artist/create_artist";
		}

		try {artistManagement.createArtist(form.getName(), price);}
		catch (NullPointerException | IllegalArgumentException e){
			model.addAttribute("error", e.getMessage());
			return "artist/create_artist";
		}


		return "redirect:/artists";
	}

	/**
	 * postmapping for the removing of an artist
	 * @param artistId
	 * @return "redirect:/artists"
	 */
	@PostMapping("/artist/{id}/remove")
	public String removeArtist(@PathVariable("id") Product.ProductIdentifier artistId){
		artistManagement.removeArtist(artistId);
		return "redirect:/artists";
	}

	/**
	 * getmapping for the edit of an artist
	 * @param artistId
	 * @param model
	 * @param form
	 * @return "artist/edit_artist"
	 */
	@GetMapping("/artist/{id}/edit")
	public String showEditArtist(@PathVariable("id") Product.ProductIdentifier artistId,
								 Model model,
								 @Valid EditForm form){
		model.addAttribute("editForm", form);
		model.addAttribute("artistId", artistId);

		Artist artist = artistManagement.findById(artistId);
		model.addAttribute("currentName", artist.getName());
		model.addAttribute("currentPrice", artist.getPrice());

		return "artist/edit_artist";
	}

	/**
	 * postmapping for the edit of an artist
	 * @param form
	 * @param artistId
	 * @param model
	 * @param errors
	 * @return "edit_artist" if it throws any errors, "redirect:/artists" if it was successful
	 */
	@PostMapping("/artist/{id}/edit")
	public String handleEditArtist(@Valid EditForm form,
								   @PathVariable("id") Product.ProductIdentifier artistId,
								   Model model,
								   Errors errors){

		if(!form.getName().isEmpty()){
			//check if name is unique
			List<Artist> artists = artistManagement.findAll().stream().toList();

			for(Artist artist : artists){
				if(form.getName().equals(artist.getName())){
					errors.rejectValue("name", "ArtistNameAlreadyExists");
					addArtistAttributes(model, form, artistId);
					return "artist/edit_artist";
				}
			}
			artistManagement.changeArtistName(artistId, form.getName());
		}

		if(form.getPrice() != null){
			Money price = Money.of(form.getPrice(), "EUR");
			//check if artistprice is 0 or below 0
			if(price.isNegativeOrZero()){
				errors.rejectValue("price", "ArtistPriceZeroOrLower");
				addArtistAttributes(model, form, artistId);
				return "artist/edit_artist";
			}
			artistManagement.changeArtistPrice(artistId, price);
		}

		return "redirect:/artists";
	}

	/**
	 * helper method to add Modelattributes
	 * @param model
	 * @param form
	 * @param artistId
	 */
	public void addArtistAttributes(Model model, EditForm form, Product.ProductIdentifier artistId){
		Artist artist = artistManagement.findById(artistId);

		model.addAttribute("editForm", form);
		model.addAttribute("artistId", artistId);
		model.addAttribute("currentName", artist.getName());
		model.addAttribute("currentPrice", artist.getPrice());
	}

	/**
	 * handels any IllegalExceptions
	 * @param ex
	 * @return returns a message of this Exception
	 */
//	@ExceptionHandler(IllegalArgumentException.class)
//	public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
//		return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
//	}

}
