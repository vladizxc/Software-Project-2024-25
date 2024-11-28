package festivalmanager.lineup;

import jakarta.validation.constraints.NotEmpty;

public class EditForm {

	private final String name;

	public EditForm(@NotEmpty String name){
		this.name = name;
	}

	public String getName(){return this.name;}

}
