package festivalmanager.festival.ticket;

import jakarta.validation.constraints.NotEmpty;

public class VerificationForm {
	private final @NotEmpty String id;

	/** initializes a verificationform by id
	 * @param id
	 */
	public VerificationForm(String id){
		this.id = id;
	}

	/**
	 * @return id of verificationform
	 */
	public String getId(){
		return id;
	}
}