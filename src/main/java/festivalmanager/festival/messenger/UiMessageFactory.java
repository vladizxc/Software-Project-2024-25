package festivalmanager.festival.messenger;

import org.salespointframework.useraccount.UserAccount;

public class UiMessageFactory {
	private final UserAccount viewer;

	UiMessageFactory(UserAccount viewer) {
		this.viewer = viewer;
	}

	public UiMessage fromMessage(Message message) {
		return new UiMessage(message, viewer);
	}
}
