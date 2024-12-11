package festivalmanager.festival.ticket;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import java.util.UUID;

public interface TicketRepository extends CrudRepository<Ticket, UUID> {
	@Override
	Streamable<Ticket> findAll();
	Streamable<Ticket> findByFestivalId(Integer festivalId);
}
