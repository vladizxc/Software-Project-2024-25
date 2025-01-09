package festivalmanager.festival.ticket;

import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class TicketManagement {
	private final TicketRepository ticketRepository;

	TicketManagement(TicketRepository ticketRepository) {
		this.ticketRepository = ticketRepository;
	}

	/**
	 * creates and saves a camping ticket
	 * @param name
	 * @param festivalId
	 * @return camping ticket object that was created
	 */
	public Ticket createCampingTicket(String name, Integer festivalId, Double boughtPrice) {
		return ticketRepository.save(new Ticket(name, Ticket.TicketType.CAMPING_TICKET, null, festivalId, boughtPrice));
	}

	/**
	 * creates and saves a day ticket
	 * @param name
	 * @param festivalId
	 * @param date
	 * @return day ticket object that was created
	 */
	public Ticket createDayTicket(String name, Integer festivalId, LocalDate date, Double boughtPrice) {
		return ticketRepository.save(new Ticket(name, Ticket.TicketType.DAY_TICKET, date, festivalId, boughtPrice));
	}

	/**
	 * find all tickets for a given festivalId
	 * @param festivalId
	 * @return Streamable of all tickets found
	 */
	public Streamable<Ticket> findByFestivalId(Integer festivalId) {
		return ticketRepository.findByFestivalId(festivalId);
	}

	/**
	 * @return Streamable of all saved Tickets
	 */
	public Streamable<Ticket> findAll() {
		return ticketRepository.findAll();
	}

	/**
	 * finds ticket for given id
	 * @param id
	 * @return found Ticket object or null
	 */
	public Ticket findById(UUID id) {
		return ticketRepository.findById(id).orElse(null);
	}

	/**
	 * gets attendance number
	 * @param festivalId
	 * @return long of used tickets
	 */
	public long getTotalAttendance(Integer festivalId) {
		return ticketRepository.findByFestivalId(festivalId).filter(Ticket::getUsed).stream().count();
	}

	/**
	 * gets attendance number for a day
	 * @param festivalId
	 * @param date
	 * @return long of used tickets valid for date
	 */
	public long getDayAttendance(Integer festivalId, LocalDate date) {
		return ticketRepository.findByFestivalId(festivalId)
			.filter(ticket ->
				ticket.getTicketType().equals(Ticket.TicketType.CAMPING_TICKET) || ticket.getDate().equals(date)
			).filter(Ticket::getUsed)
			.stream().count();
	}

	/**
	 * sets the ticket to used
	 * @param id
	 */
	public void use(UUID id){
		Ticket ticket = ticketRepository.findById(id).orElse(null);
		ticket.use();
		ticketRepository.save(ticket);
	}
}
