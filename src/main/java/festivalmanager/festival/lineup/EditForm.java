package festivalmanager.festival.lineup;

import jakarta.validation.constraints.NotEmpty;

public class EditForm {

	private final String name;

	/**
	 * constructor for the editform
	 * @param name
	 */
	public EditForm(@NotEmpty String name){
		this.name = name;
	}

	/**
	 * getter for the name of the artist
	 * @return the name of the artist
	 */
	public String getName(){return this.name;}

}
