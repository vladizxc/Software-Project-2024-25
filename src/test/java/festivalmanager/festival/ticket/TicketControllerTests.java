package festivalmanager.festival.ticket;

import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.area.Area;
import festivalmanager.festival.ticket.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Streamable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.DirectFieldBindingResult;
import org.springframework.validation.Errors;

import java.util.Arrays;
import java.util.UUID;

@SpringBootTest
@Transactional
@WithMockUser(roles = {"MANAGER","VERKAUFSMITARBEITER", "SICHERHEITSPERSONAL"})
public class TicketControllerTests {
	@Autowired
	TicketController ticketController;

	@Autowired
	TicketManagement ticketManagement;

	@Autowired
	FestivalManagement festivalManagement;

	@Test
	public void contextLoads() {
		Assertions.assertNotNull(ticketController);
		Assertions.assertNotNull(ticketManagement);
		Assertions.assertNotNull(festivalManagement);
		Assertions.assertTrue(festivalManagement.findAll().stream().findAny().isPresent());
	}

	@Test
	public void ticketTest() {
		Model model = new ExtendedModelMap();

		String returnedView = ticketController.ticket(model,
			new TicketForm(null, null, null),
			new TicketController.FestivalSubmitForm(null));

		Streamable<Festival> returnedFestivals = (Streamable<Festival>) model.getAttribute("festivalList");
		Assertions.assertNull(model.getAttribute("festival"));

		Assertions.assertEquals("ticket", returnedView);
		Assertions.assertEquals(returnedFestivals.stream().count(), festivalManagement.findAllSellable().stream().count());
	}

	@Test
	public void addTicketTest() {
		Festival festival = festivalManagement.findAll().stream().findFirst().get();
		festival.addArea(new Area("area", Area.AreaType.CATERING, 20, festival));
		festivalManagement.updateFestival(festival);
		Assertions.assertNotNull(festival);
		Model model = new ExtendedModelMap();
		TicketForm ticketForm = new TicketForm("name", festival.getStartDate().toString(), String.valueOf(festival.getId()));
		Errors result = new DirectFieldBindingResult(ticketForm, "ticketForm");

		String returnedView = ticketController.addTicket(ticketForm, result, model, null);

		Assertions.assertTrue(returnedView.startsWith("redirect:/ticket-download/"));
		Assertions.assertNotNull(ticketManagement.findById(UUID.fromString(Arrays.stream(returnedView.split("/")).toList().getLast())));
		Assertions.assertFalse(result.hasErrors());
	}

	@Test
	public void addTicketFailsWrongDate() {
		Festival festival = festivalManagement.findAll().stream().findFirst().get();
		festival.addArea(new Area("area", Area.AreaType.CATERING, 20, festival));
		festivalManagement.updateFestival(festival);
		Assertions.assertNotNull(festival);
		Model model = new ExtendedModelMap();
		TicketForm ticketForm = new TicketForm("name",
			festival.getStartDate().minusDays(1).toString(),
			String.valueOf(festival.getId()));
		Errors result = new DirectFieldBindingResult(ticketForm, "ticketForm");

		String returnedView = ticketController.addTicket(ticketForm, result, model, null);

		Assertions.assertEquals("NotInDateRange.ticketForm.date", result.getFieldError("date").getCodes()[0]);
		Assertions.assertEquals("ticket", returnedView);
	}

	@Test
	public void addTicketFailsInvalidDate() {
		Festival festival = festivalManagement.findAll().stream().findFirst().get();
		festival.addArea(new Area("area", Area.AreaType.CATERING, 20, festival));
		festivalManagement.updateFestival(festival);
		Assertions.assertNotNull(festival);
		Model model = new ExtendedModelMap();
		TicketForm ticketForm = new TicketForm("name",
			"date",
			String.valueOf(festival.getId()));
		Errors result = new DirectFieldBindingResult(ticketForm, "ticketForm");

		String returnedView = ticketController.addTicket(ticketForm, result, model, null);

		Assertions.assertEquals("NotADate.ticketForm.date", result.getFieldError("date").getCodes()[0]);
		Assertions.assertEquals("ticket", returnedView);
	}

	@Test
	public void addTicketFailsInvalidId() {
		Model model = new ExtendedModelMap();
		TicketForm ticketForm = new TicketForm("name", "2024-01-01", "invalid id");
		Errors result = new DirectFieldBindingResult(ticketForm, "ticketForm");

		String returnedView = ticketController.addTicket(ticketForm, result, model, null);

		Assertions.assertEquals("NotAId.ticketForm.festivalId", result.getFieldError("festivalId").getCodes()[0]);
		Assertions.assertEquals("ticket", returnedView);
	}

	@Test
	public void addTicketFailsFestivalNotFound() {
		Integer wrongId = -1;
		Assertions.assertNull(festivalManagement.findById(wrongId));

		Model model = new ExtendedModelMap();
		TicketForm ticketForm = new TicketForm("name", "2024-01-01", String.valueOf(wrongId));
		Errors result = new DirectFieldBindingResult(ticketForm, "ticketForm");

		String returnedView = ticketController.addTicket(ticketForm, result, model, null);

		Assertions.assertEquals("FestivalNotFound.ticketForm.festivalId", result.getFieldError("festivalId").getCodes()[0]);
		Assertions.assertEquals("ticket", returnedView);
	}

	@Test
	public void ticketsTest() {
		Model model = new ExtendedModelMap();

		String returnedView = ticketController.tickets(model);

		Streamable<Ticket> returnedTickets = (Streamable<Ticket>) model.getAttribute("ticketList");
		Assertions.assertEquals("tickets", returnedView);
		Assertions.assertEquals(returnedTickets.stream().count(), ticketManagement.findAll().stream().count());
	}

	@Test
	public void ticketVerificationTest() {
		Model model = new ExtendedModelMap();
		VerificationForm verificationForm = new VerificationForm(null);

		String returnedView = ticketController.ticketVerification(model, verificationForm);
		Assertions.assertEquals("ticket-verification", returnedView);
		Assertions.assertEquals(0, model.asMap().size());
	}

	@Test
	public void validateTicket() {
		Ticket ticket = ticketManagement.createCampingTicket("name", 2, 0.);

		Model model = new ExtendedModelMap();
		VerificationForm verificationForm = new VerificationForm(String.valueOf(ticket.getId()));
		Errors result = new DirectFieldBindingResult(verificationForm, "verificationForm");

		String returnedView = ticketController.validateTicket(verificationForm, result, model);

		Ticket returnedTicket = (Ticket) model.getAttribute("ticket");

		Assertions.assertEquals("print", returnedView);
		Assertions.assertFalse(result.hasErrors());
		Assertions.assertEquals(returnedTicket, ticket);
	}

	@Test
	public void validateTicketFailsInvalidId() {
		Model model = new ExtendedModelMap();
		VerificationForm verificationForm = new VerificationForm("not id");
		Errors result = new DirectFieldBindingResult(verificationForm, "verificationForm");

		String returnedView = ticketController.validateTicket(verificationForm, result, model);

		Assertions.assertEquals("NotAId.verificationForm.id", result.getFieldError("id").getCodes()[0]);
		Assertions.assertEquals("ticket-verification", returnedView);
	}

	@Test
	public void validateTicketFailsNotFound() {
		Model model = new ExtendedModelMap();
		UUID wrongId = UUID.randomUUID();
		Assertions.assertNull(ticketManagement.findById(wrongId));
		VerificationForm verificationForm = new VerificationForm(wrongId.toString());
		Errors result = new DirectFieldBindingResult(verificationForm, "verificationForm");

		String returnedView = ticketController.validateTicket(verificationForm, result, model);

		Assertions.assertEquals("NotFound.verificationForm.id", result.getFieldError("id").getCodes()[0]);
		Assertions.assertEquals("ticket-verification", returnedView);
	}

	@Test
	public void selectFestivalTest() {
		Festival festival = festivalManagement.findAll().stream().findFirst().get();
		Assertions.assertNotNull(festival);

		Model model = new ExtendedModelMap();
		TicketController.FestivalSubmitForm festivalSubmitForm = new TicketController.FestivalSubmitForm(
			String.valueOf(festival.getId()));
		Errors result = new DirectFieldBindingResult(festivalSubmitForm, "festivalSubmitForm");
		TicketForm ticketForm = new TicketForm(null, null, null);

		String returnedView = ticketController.selectFestival(model, festivalSubmitForm, ticketForm, result);

		Streamable<Festival> returnedFestivals = (Streamable<Festival>) model.getAttribute("festivalList");
		Festival returnedFestival = (Festival) model.getAttribute("festival");

		Assertions.assertFalse(result.hasErrors());
		Assertions.assertEquals("ticket", returnedView);
		Assertions.assertEquals(festival, returnedFestival);
		Assertions.assertEquals(returnedFestivals.stream().count(), festivalManagement.findAllSellable().stream().count());
	}

	@Test
	public void selectFestivalFailsInvalidFestivalId() {
		Model model = new ExtendedModelMap();
		TicketController.FestivalSubmitForm festivalSubmitForm = new TicketController.FestivalSubmitForm("no id");
		Errors result = new DirectFieldBindingResult(festivalSubmitForm, "festivalSubmitForm");
		TicketForm ticketForm = new TicketForm(null, null, null);

		String returnedView = ticketController.selectFestival(model, festivalSubmitForm, ticketForm, result);

		Streamable<Festival> returnedFestivals = (Streamable<Festival>) model.getAttribute("festivalList");

		Assertions.assertEquals("NotAId.festivalSubmitForm.festivalId", result.getFieldError("festivalId").getCodes()[0]);
		Assertions.assertEquals("ticket", returnedView);
		Assertions.assertEquals(returnedFestivals.stream().count(), festivalManagement.findAllSellable().stream().count());
	}

	@Test
	public void selectFestivalFailsFestivalNotFound() {
		Integer wrongId = -1;
		Assertions.assertNull(festivalManagement.findById(wrongId));

		Model model = new ExtendedModelMap();
		TicketController.FestivalSubmitForm festivalSubmitForm = new TicketController.FestivalSubmitForm(
			String.valueOf(wrongId));
		Errors result = new DirectFieldBindingResult(festivalSubmitForm, "festivalSubmitForm");
		TicketForm ticketForm = new TicketForm(null, null, null);

		String returnedView = ticketController.selectFestival(model, festivalSubmitForm, ticketForm, result);

		Streamable<Festival> returnedFestivals = (Streamable<Festival>) model.getAttribute("festivalList");

		Assertions.assertEquals("NotFound.festivalSubmitForm.festivalId", result.getFieldError("festivalId").getCodes()[0]);
		Assertions.assertEquals("ticket", returnedView);
		Assertions.assertEquals(returnedFestivals.stream().count(), festivalManagement.findAllSellable().stream().count());
	}
}
