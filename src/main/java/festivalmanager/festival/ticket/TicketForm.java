package festivalmanager.festival.ticket;

import jakarta.validation.constraints.NotEmpty;

/**
 * Class to represent ticket creation form from "ticket" view
 */
public class TicketForm {
	private final @NotEmpty String name, date, festivalId;

	/** initializes a Ticketform
	 * @param name
	 * @param date
	 * @param festivalId
	 */
	public TicketForm(String name, String date, String festivalId) {
		this.name = name;
		this.date = date;
		this.festivalId = festivalId;
	}
	public String getName() {
		return name;
	}
	public String getDate() {
		return date;
	}
	public String getFestivalId() {
		return festivalId;
	}
}