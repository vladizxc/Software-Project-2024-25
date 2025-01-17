package festivalmanager.festival.ticket;

import festivalmanager.festival.FestivalManagement;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.OutputStream;

/**
 * Service to render tickets as a pdf
 */
@Service
class TicketRenderer {
	private final TemplateEngine templateEngine;
	private final ITextRenderer iTextRenderer;
	private final FestivalManagement festivalManagement;

	/**
	 * Constructor for TemplateRenderer
	 * @param templateEngine thymeleaf TemplateEngine
	 * @param festivalManagement festivalManagement to find Festival Name
	 */
	TicketRenderer(TemplateEngine templateEngine, FestivalManagement festivalManagement) {
		this.templateEngine = templateEngine;
		this.iTextRenderer = new ITextRenderer();
		this.festivalManagement = festivalManagement;
	}

	/**
	 * renders the ticket as a pdf
	 * @param outputStream outputStream to render the pdf to
	 * @param ticket Ticket to render
	 */
	protected void renderTicket(OutputStream outputStream, Ticket ticket) {
		Context context = new Context();
		context.setVariable("ticket", ticket);
		context.setVariable("festival", festivalManagement.findById(ticket.getFestivalId()));
		String renderedHtml = templateEngine.process("printable-ticket", context);
		iTextRenderer.setDocumentFromString(renderedHtml);
		iTextRenderer.layout();
		iTextRenderer.createPDF(outputStream);
	}
}
