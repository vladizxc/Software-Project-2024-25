package festivalmanager.festival.ticket;

import jakarta.validation.constraints.NotEmpty;

/**
 * Class to represent the ticket verification form in the "ticket-verification" view
 */
public class VerificationForm {
	private final @NotEmpty String id;

	/** Constructor for VerificationForm
	 * @param id ticketId to be verified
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