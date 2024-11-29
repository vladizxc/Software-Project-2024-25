package festivalmanager.ticket;

import jakarta.validation.constraints.NotEmpty;

public class VerificationForm {
	private final @NotEmpty String id;
	public VerificationForm(String id){
		this.id = id;
	}
	public String getId(){
		return id;
	}
}