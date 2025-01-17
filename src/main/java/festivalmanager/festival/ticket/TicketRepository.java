package festivalmanager.festival.ticket;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import java.util.UUID;

/**
 * repository to save the Tickets
 */
public interface TicketRepository extends CrudRepository<Ticket, UUID> {
	/**
	 * finds all tickets
	 * @return all Tickets as a streamable
	 */
	@Override
	Streamable<Ticket> findAll();

	/**
	 * finds all Tickets for a Festival
	 * @param festivalId the festivals id
	 * @return streamable of found tickets
	 */
	Streamable<Ticket> findByFestivalId(Integer festivalId);
}
