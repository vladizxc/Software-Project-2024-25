
package festivalmanager.festival.ticket;
import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MimeTypeUtils;
import org.springframework.validation.DirectFieldBindingResult;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.UUID;

@Controller

public class TicketController {
	private final TicketManagement ticketManagement;
	private final FestivalManagement festivalManagement;
	private final TicketRenderer ticketRenderer;
	/**
	 * constructor for tickerController
	 * */
	TicketController(TicketManagement ticketManagement, FestivalManagement festivalManagement, TicketRenderer ticketRenderer) {
		this.ticketManagement = ticketManagement;
		this.festivalManagement = festivalManagement;
		this.ticketRenderer = ticketRenderer;
	}

	/**
	 * gets the ticket page for VERKAUFSMITARBEITER to create new tickets
	 * @param model
	 * @param ticketForm
	 * @param festivalSubmitForm
	 * @return /ticket
	 */
	@PreAuthorize("hasRole('VERKAUFSMITARBEITER')")
	@GetMapping("/ticket")
	public String ticket(Model model, TicketForm ticketForm, FestivalSubmitForm	festivalSubmitForm) {
		model.addAttribute("festivalList", festivalManagement.findAllSellable());
		model.addAttribute("festival", null);
		return "ticket";
	}

	/**
	 * downloads the printed ticket in a pdf
	 * @param httpServletResponse
	 * @param ticketId
	 * @throws IOException
	 */
	@PreAuthorize("hasRole('VERKAUFSMITARBEITER')")
	@GetMapping("/ticket-download/{id}")
	public void ticketDownload(HttpServletResponse httpServletResponse, @PathVariable("id") UUID ticketId) throws IOException {
		httpServletResponse.setContentType(MimeTypeUtils.APPLICATION_OCTET_STREAM.getType());
		httpServletResponse.setHeader("Content-Disposition", "attachment; filename=" + "ticket.pdf");
		Ticket ticket = ticketManagement.findById(ticketId);
		//TODO: handle null
		ticketRenderer.renderTicket(httpServletResponse.getOutputStream(), ticket);
	}

	/** creates a new ticket
	 * @param ticketForm
	 * @param result
	 * @param model
	 * @return /ticket + new Ticket
	 */
	@PreAuthorize("hasRole('VERKAUFSMITARBEITER')")
	@PostMapping("/ticket")
	public String addTicket(@Valid TicketForm ticketForm, Errors result, Model model, FestivalSubmitForm	festivalSubmitForm) {
		if (result.hasErrors()) {
			return "ticket";
		}


		Ticket ticket;
		int festivalID;
		Festival festival;

		try {
			festivalID = Integer.parseInt(ticketForm.getFestivalId());
			festival = festivalManagement.findById(festivalID);
		} catch (Exception e) {
			result.rejectValue("festivalId", "NotAId");
			return "ticket";
		}
		if(festival == null) {
			result.rejectValue("festivalId", "FestivalNotFound");
			return "ticket";
		}
		if (ticketManagement.findByFestivalId(festivalID).stream().count() >= festivalManagement.getCapacityOfId(festivalID)){
//			throw new IllegalArgumentException("Kapazität zu niedrig");
//			model.addAttribute("", "Keine Tickets mehr verfügbar");
//			return ticket(model, ticketForm, new FestivalSubmitForm(festivalID.toString()));
			FestivalSubmitForm festivalSubmitForm2 = new FestivalSubmitForm(ticketForm.getFestivalId());
			Errors result2 = new DirectFieldBindingResult(festivalSubmitForm, "festivalSubmitForm");
			result.rejectValue("festivalId", "CapacityExceeded");
			return selectFestival(model, festivalSubmitForm2, ticketForm, result2);
		}
		if(ticketForm.getDate().equals("camping")) {
			Double price = festival.getCampTicketPrice();
			ticket = ticketManagement.createCampingTicket(ticketForm.getName(),festivalID, price);
		} else {
			try {
				LocalDate date = LocalDate.parse(ticketForm.getDate());
				if(!festival.getDates().contains(date)) {
					result.rejectValue("date", "NotInDateRange");
					return "ticket";
				}
				Double price = festival.getDayTicketPrice();
				ticket = ticketManagement.createDayTicket(ticketForm.getName(),festivalID, date, price);
			} catch (DateTimeParseException e) {
				result.rejectValue("date", "NotADate");
				return "ticket";
			}
		}

		return "redirect:/ticket-download/" + ticket.getId().toString();
	}

	/** display the page to view a list of all the tickets
	 * @param model
	 * @return /tickets
	 */
	@PreAuthorize("hasRole('MANAGER')")
	@GetMapping("/tickets")
	public String tickets(Model model) {

		model.addAttribute("ticketList", ticketManagement.findAll());
		return "tickets";
	}

	/** display page to view and verify existing tickets by id
	 * @param model
	 * @param verificationForm
	 * @return /ticket-verification
	 */
	@PreAuthorize("hasRole('SICHERHEITSPERSONAL')")
	@GetMapping("/ticket-verification")
	public String ticketVerification(Model model, VerificationForm verificationForm) {
		return "ticket-verification";
	}

	/**
	 * display attendance numbers
	 * @param model
	 * @param id festivalId
	 * @return /festival/attendance
	 */
	@GetMapping("/festivalPlan/{id}/besucherzahlen")
	public String getAttendancenumbers(Model model, @PathVariable int id) {
		model.addAttribute("festival", festivalManagement.findById(id));
		model.addAttribute("attendance", ticketManagement.getTotalAttendance(id));
		model.addAttribute("dayAttendance", ticketManagement.getDayAttendance(id, LocalDate.now()));
		return "festival/attendance";
	}

	/** displays tickets after search by id
	 * @param verificationForm
	 * @param result
	 * @param model
	 * @return /
	 */
	@PreAuthorize("hasRole('SICHERHEITSPERSONAL')")
	@PostMapping("/ticket-verification")
	public String validateTicket(@Valid VerificationForm verificationForm, Errors result, Model model){
		if (result.hasErrors()) {
			return "ticket-verification";
		}
		UUID id;
		try {
			id = UUID.fromString(verificationForm.getId());
		} catch(Exception e) {
			result.rejectValue("id", "NotAId");
			return "ticket-verification";
		}

		if(id != null) {
			Ticket ticket = ticketManagement.findById(id);
			if(ticket != null){
				model.addAttribute("ticket", ticket);
				model.addAttribute("festival", festivalManagement.findById(ticket.getFestivalId()).getName());
				ticketManagement.use(id);

				return "print";
			}
		}
		result.rejectValue("id", "NotFound");
		return "ticket-verification";
	}

	/** adds the selection of a festival before ticket creation
	 * @param model
	 * @param festivalSubmitForm
	 * @param ticketForm
	 * @param result
	 * @return /ticket
	 */
	@PreAuthorize("hasRole('VERKAUFSMITARBEITER')")
	@PostMapping("/select_festival")
	public String selectFestival(Model model, @Valid FestivalSubmitForm festivalSubmitForm, TicketForm ticketForm, Errors result) {
		model.addAttribute("festivalList", festivalManagement.findAllSellable());
		if (result.hasErrors()) {
			return "ticket";
		}
		int festivalID;

		try {
			festivalID = Integer.parseInt(festivalSubmitForm.festivalId());
		} catch (NumberFormatException e) {
			result.rejectValue("festivalId", "NotAId");
			return "ticket";
		}

		Festival festival = festivalManagement.findById(festivalID);
		if (festival == null) {
			result.rejectValue("festivalId", "NotFound");
			return "ticket";
		}
		model.addAttribute("festival", festival);
		return "ticket";
	}
	public record FestivalSubmitForm(@NotEmpty String festivalId) {}
}