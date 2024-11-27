package festivalmanager.artist;

import jakarta.validation.constraints.NotEmpty;

public class RegistrationForm extends ArtistForm {
	public RegistrationForm(@NotEmpty String name, @NotEmpty Number price) {
		super(name, price);
	}
}
