package festivalmanager.ticket;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.LocalDate;
import java.util.UUID;

@Entity
public class Ticket {
	@Id
	private UUID id;
	private String name;
	private TicketType ticketType;
	//can be null
	private LocalDate date;
	private Integer festivalId;

	/**
	 * no arg constructor for entity
	 */
	protected Ticket() {}

	/**
	 * constructor for use in TicketManagement
	 * @param name
	 * @param ticketType
	 * @param date null when ticketType is CAMPING_TICKET
	 * @param festivalId
	 */
	protected Ticket(String name, TicketType ticketType, LocalDate date, Integer festivalId) {
		this.id = UUID.randomUUID();
		this.name = name;
		this.ticketType = ticketType;
		this.date = date;
		this.festivalId = festivalId;
	}

	public enum TicketType {
		CAMPING_TICKET,
		DAY_TICKET,
	}

	public UUID getId() {
		return id;
	}

	public Integer getFestivalId() {
		return festivalId;
	}
}
