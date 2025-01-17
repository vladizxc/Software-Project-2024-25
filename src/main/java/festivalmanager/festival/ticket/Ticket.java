package festivalmanager.festival.ticket;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.LocalDate;
import java.util.UUID;

/**
 * represents a Ticket
 */
@Entity
public class Ticket {
	@Id
	private UUID id;
	private String name;
	private TicketType ticketType;
	//can be null
	private LocalDate date;
	private Integer festivalId;
	private Boolean used;
	private Double boughtPrice;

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
	protected Ticket(String name, TicketType ticketType, LocalDate date, Integer festivalId, Double boughtPrice) {
		this.id = UUID.randomUUID();
		this.name = name;
		this.ticketType = ticketType;
		this.date = date;
		this.festivalId = festivalId;
		this.used = false;
		this.boughtPrice = boughtPrice;
	}

	/**
	 * Type of the ticket, either camping ticket or day ticket
	 */
	public enum TicketType {
		CAMPING_TICKET,
		DAY_TICKET,
	}

	/**
	 * @return the id of the ticket
	 */
	public UUID getId() {
		return id;
	}
	/**
	 * @return the id of the Festival the Ticket is registered for
	 */
	public Integer getFestivalId() {
		return festivalId;
	}
	public String getName() {
		return name;
	}
	public TicketType getTicketType() {
		return ticketType;
	}
	public LocalDate getDate() {
		return date;
	}

	public Double getBoughtPrice() {
		return boughtPrice;
	}

	/**
	 * sets ticket to used
	 */
	public void use(){
		this.used = true;
	}
	public Boolean getUsed() {
		return used;
	}

}
