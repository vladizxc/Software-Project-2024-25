package festivalmanager.festival.ticket;

import festivalmanager.festival.ticket.Ticket;
import festivalmanager.festival.ticket.TicketManagement;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

//to be able to Autowire ticketManagement
@SpringBootTest
//to create a ticketManagement for each Method
@Transactional
public class TicketManagementIntegrationTests {
	@Autowired
    TicketManagement ticketManagement;

	@Test
	public void createsUsersTest() {
		Assertions.assertEquals(ticketManagement.findAll().stream().count(), 0);

		ticketManagement.createDayTicket("name", 0, LocalDate.EPOCH, 0.);
		ticketManagement.createDayTicket("name", 0, LocalDate.EPOCH, 0.);
		ticketManagement.createCampingTicket("name", 0, 0.);

		Assertions.assertEquals(ticketManagement.findAll().stream().count(), 3);
	}

	@Test
	public void findTicketByIdTest() {
		Ticket ticket = ticketManagement.createCampingTicket("name", 0, 0.);

		Assertions.assertSame(ticketManagement.findById(ticket.getId()), ticket);
		Assertions.assertNull(ticketManagement.findById(UUID.randomUUID()));
	}

	@Test
	public void findTicketsByFestivalId() {
		ticketManagement.createCampingTicket("name", 0, 0.);
		ticketManagement.createCampingTicket("name", 0, 0.);
		Ticket ticket = ticketManagement.createCampingTicket("name", 1, 0.);

		Assertions.assertEquals(ticketManagement.findByFestivalId(0).stream().count(), 2);
		Assertions.assertSame(ticketManagement.findByFestivalId(ticket.getFestivalId()).stream().findFirst().orElse(null), ticket);
		Assertions.assertEquals(ticketManagement.findByFestivalId(2).stream().count(), 0);
	}
}
