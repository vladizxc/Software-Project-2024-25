package festivalmanager.messenger;

import festivalmanager.accounts.AccountManagement;
import org.salespointframework.useraccount.UserAccount;

import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

public class UiMessage {
	private String content;
	private LocalTime timeStamp;
	private Boolean read;
	private String senderName;

	protected UiMessage(Message message, UserAccount viewer) {
		this.content = message.getContent();
		this.senderName = message.getSenderName();
		this.timeStamp = message.getTimeStamp();
		this.read = viewer.getId().equals(message.getRecipient()) ? message.getRead() : true;
	}

	/**
	 * @return content of the message
	 */
	public String getContent() {
		return content;
	}

	/**
	 * @return if the message has been read yet
	 */
	public Boolean getRead() {
		return read;
	}


	/**
	 * @return the Time the message was created in the System
	 */
	public LocalTime getTimeStamp() {
		return timeStamp;
	}

	/**
	 * @return name of the message sender, can be System
	 */
	public String getSenderName() {
		return senderName;
	}


}
