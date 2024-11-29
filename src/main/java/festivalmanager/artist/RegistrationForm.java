package festivalmanager.artist;

import jakarta.validation.constraints.NotEmpty;

public class RegistrationForm extends ArtistForm {
	/**
	 * constructor for the RegistrationForm
	 * @param name
	 * @param price
	 */
	public RegistrationForm(@NotEmpty String name, @NotEmpty Number price) {
		super(name, price);
	}
}
