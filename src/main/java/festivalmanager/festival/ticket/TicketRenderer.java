package festivalmanager.festival.ticket;

import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.OutputStream;

@Service
class TicketRenderer {
	private final TemplateEngine templateEngine;
	private final ITextRenderer iTextRenderer;

	TicketRenderer(TemplateEngine templateEngine) {
		this.templateEngine = templateEngine;
		this.iTextRenderer = new ITextRenderer();
	}

	protected void renderTicket(OutputStream outputStream, Ticket ticket) {
		Context context = new Context();
		context.setVariable("ticket", ticket);
		String renderedHtml = templateEngine.process("printable-ticket", context);
		iTextRenderer.setDocumentFromString(renderedHtml);
		iTextRenderer.layout();
		iTextRenderer.createPDF(outputStream);
	}
}
