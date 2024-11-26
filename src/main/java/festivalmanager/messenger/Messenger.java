package festivalmanager.messenger;

import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.UUID;

/**
 * Service to send and receive messages
 */
@Service
public class Messenger {
	private final UserAccountManagement userAccountManagement;
	private final MessageRepository messageRepository;

	Messenger(UserAccountManagement userAccountManagement, MessageRepository messageRepository) {
		Assert.notNull(userAccountManagement, "userAccountManagement must not be null");
		Assert.notNull(messageRepository, "messageRepository must not be null");

		this.userAccountManagement = userAccountManagement;
		this.messageRepository = messageRepository;
	}

	public enum SendMessageResponse {
		SUCCESS,
		TARGET_NOT_FOUND,
		SENDER_NOT_FOUND,
	}

	/**
	 * sends System message to user
	 * @param content content of the message
	 * @param target UserAccountIdentifier of receiving User
	 * @return SUCCESS if message sent successfully or TARGET_NOT_FOUND if receiving user not found
	 */
	public SendMessageResponse sendSystemMessage(String content,
												 UserAccount.UserAccountIdentifier target) {
		if(getAccount(target) == null) {
			return SendMessageResponse.TARGET_NOT_FOUND;
		}
		messageRepository.save(new Message(content, target, Message.SenderType.SYSTEM, null));
		return SendMessageResponse.SUCCESS;
	}

	/**
	 * sends message from one user to another
	 * @param content content of the message
	 * @param target UserAccountIdentifier of receiving User
	 * @param sender UserAccountIdentifier of sending User
	 * @return SUCCESS if message sent successfully or TARGET_NOT_FOUND if receiving user not found or
	 * SENDER_NOT_FOUND if sending user not found
	 */
	public SendMessageResponse sendUserMessage(String content,
											   UserAccount.UserAccountIdentifier target,
											   UserAccount.UserAccountIdentifier sender) {
		if(getAccount(target) == null) {
			return SendMessageResponse.TARGET_NOT_FOUND;
		}
		if(getAccount(sender) == null) {
			return SendMessageResponse.SENDER_NOT_FOUND;
		}
		messageRepository.save(new Message(content, target, Message.SenderType.USER, sender));
		return SendMessageResponse.SUCCESS;
	}

	/**
	 * gets all messages sent to a specific user
	 * @param userId UserAccountIdentifier of the user
	 * @return Streamable of all messages the user received
	 */
	public Streamable<Message> findMessagesByUser(UserAccount.UserAccountIdentifier userId) {
		return messageRepository.findByRecipient(userId.toString(), Sort.by("timeStamp"));
	}

	/**
	 * checks if a user has unread messages
	 * @param userId UserAccountIdentifier of the user
	 * @return true if there are unread messages for the user, otherwise false
	 */
	public boolean hasUnreadMessages(UserAccount.UserAccountIdentifier userId) {
		return messageRepository.findByRecipientAndRead(userId.toString(), false).stream().findAny().isPresent();
	}

	/**
	 * marks a message as read
	 * @param messageId id of the message to mark as read
	 */
	public void markRead(UUID messageId) {
		messageRepository.findById(messageId).ifPresent(Message::setAsRead);
	}

	/**
	 * @param message message of which to find username
	 * @return either "System" for system messages, "deleted User" for UserIdentifiers that aren't in the System,
	 * or the Senders Username
	 */
	public String getSenderName(Message message) {
		switch (message.getSenderType()) {
			case Message.SenderType.SYSTEM -> {return "System";}
			case Message.SenderType.USER -> {
				UserAccount account = getAccount(message.getSender());
				if (account == null) {
					return "deleted User";
				}
				return account.getUsername();
			}
			//impossible to reach
			default -> {return null;}
		}
	}

	private UserAccount getAccount(UserAccount.UserAccountIdentifier userAccountIdentifier) {
		if (userAccountIdentifier == null) {
			return null;
		}
		return userAccountManagement
			.findAll()
			.filter(userAccount -> userAccount.getId().equals(userAccountIdentifier))
			.stream()
			.findFirst()
			.orElse(null);
	}

}
