package festivalmanager.festival.messenger;

import org.salespointframework.useraccount.UserAccount;

/**
 * Creates UiMessages from Messages for a saved viewer User
 */
public class UiMessageFactory {
	private final UserAccount viewer;

	/**
	 * Constructor for UiMessageFactory
	 * @param viewer the viewer for all UiMessages this creates
	 */
	UiMessageFactory(UserAccount viewer) {
		this.viewer = viewer;
	}

	/**
	 * create UiMessage from Message
	 * @param message Message to work with
	 * @return UiMessage to represent that Message in the frontend
	 */
	public UiMessage fromMessage(Message message) {
		return new UiMessage(message, viewer);
	}
}
