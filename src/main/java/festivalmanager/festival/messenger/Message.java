package festivalmanager.festival.messenger;

import festivalmanager.festival.accounts.AccountManagement;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.salespointframework.useraccount.UserAccount;

import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

/**
 * class representing a single message to a User, may exist multiple times for group messages
 */
@Entity
public class Message {
	@Id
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
	private MessageType messageType;
	//may be null
	private UserAccount.UserAccountIdentifier sender;
	private String senderName;

	protected Message() {}

	/**
	 * constructor for message
	 * @param content content of the message
	 * @param recipient receiving user of the message
	 * @param receivingRole receiving UserRole of the message if groupMessage otherwise null
	 * @param messageType whether the message is a group user or system message
	 * @param sender the user who sent the message, null for system messages
	 * @param senderName Name to be displayed as the sender in the frontend
	 * @param sharedId UUID to identify group message instances that belong to the same original message
	 */
	protected Message(String content,
					  UserAccount.UserAccountIdentifier recipient,
					  AccountManagement.UserRole receivingRole,
					  MessageType messageType,
					  UserAccount.UserAccountIdentifier sender,
					  String senderName,
					  UUID sharedId) {
		this.id = UUID.randomUUID();
		this.sharedId = Optional.ofNullable(sharedId).orElseGet(UUID::randomUUID);
		this.content = content;
		this.recipient = recipient.toString();
		this.receivingRole = receivingRole;
		this.messageType = messageType;
		this.sender = sender;
		this.senderName = senderName;
		this.timeStamp = LocalTime.now();
		this.read = false;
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
	 * marks the message as read
	 * @return the message
	 */
	protected Message setAsRead() {
		this.read = true;
		return this;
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
	 * determines the Type of message
	 */
	public enum MessageType {
		SYSTEM,
		USER,
		GROUP,
	}

	/**
	 * @return the Type of message, either System, User, or Group
	 */
	public MessageType getMessageType() {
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
