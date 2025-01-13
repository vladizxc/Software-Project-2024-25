package festivalmanager.festival.ticket;

import festivalmanager.festival.FestivalManagement;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.OutputStream;

@Service
class TicketRenderer {
	private final TemplateEngine templateEngine;
	private final ITextRenderer iTextRenderer;
	private final FestivalManagement festivalManagement;

	TicketRenderer(TemplateEngine templateEngine, FestivalManagement festivalManagement) {
		this.templateEngine = templateEngine;
		this.iTextRenderer = new ITextRenderer();
		this.festivalManagement = festivalManagement;
	}

	/**
	 * renders the ticket in a pdf
	 * @param outputStream
	 * @param ticket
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
