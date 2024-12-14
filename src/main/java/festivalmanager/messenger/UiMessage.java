package festivalmanager.messenger;

import festivalmanager.accounts.AccountManagement;
import org.salespointframework.useraccount.UserAccount;

import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

public class UiMessage {
	private UUID id;
	// id that may be shared between different message entities representing the same group message
	private UUID sharedId;
	private String content;
	//UserAccountId as String for column duplication reasons
	private String recipient;
	//target role of group messages, null if not a group message
	private AccountManagement.UserRole receivingRole;
	private LocalTime timeStamp;
	private Boolean read;
	private Message.MessageType messageType;
	//may be null
	private UserAccount.UserAccountIdentifier sender;
	private String senderName;

	protected UiMessage() {}

	protected UiMessage(Message message) {
		this.id = message.getId();
		this.sharedId = message.getSharedId();
		this.content = message.getContent();
		this.recipient = message.getRecipient().toString();
		this.receivingRole = message.getReceivingRole();
		this.messageType = message.getMessageType();
		this.sender = message.getSender();
		this.senderName = message.getSenderName();
		this.timeStamp = message.getTimeStamp();
		this.read = message.getRead();
	}

	/**
	 * @return content of the message
	 */
	public String getContent() {
		return content;
	}

	/**
	 * @return unique identifier of the message
	 */
	public UUID getId() {
		return id;
	}

	/**
	 * @return shared identifier of message, used to relate group messages received by several users
	 */
	public UUID getSharedId() {
		return sharedId;
	}

	/**
	 * @return UserAccountIdentifier of user that received the message
	 */
	public UserAccount.UserAccountIdentifier getRecipient() {
		return UserAccount.UserAccountIdentifier.of(recipient);
	}

	/**
	 * @return UserRole the group message was sent to or null
	 */
	public AccountManagement.UserRole getReceivingRole() {
		return receivingRole;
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
	 * @return the Type of message, either System, User, or Group
	 */
	public Message.MessageType getMessageType() {
		return messageType;
	}

	/**
	 * @return UserAccountIdentifier of sender, or null if System message
	 */
	public UserAccount.UserAccountIdentifier getSender() {
		return sender;
	}


	/**
	 * @return name of the message sender, can be System
	 */
	public String getSenderName() {
		return senderName;
	}


}
