package festivalmanager.messenger;

import org.salespointframework.useraccount.UserAccount;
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
	private final MessageRepository messageRepository;

	Messenger(MessageRepository messageRepository) {
		Assert.notNull(messageRepository, "messageRepository must not be null");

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
												 UserAccount target) {
		UserAccount.UserAccountIdentifier targetId = target.getId();
		Assert.notNull(targetId, "user id can't be null");
		messageRepository.save(new Message(content, targetId, Message.SenderType.SYSTEM, null, "System"));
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
											   UserAccount target,
											   UserAccount sender) {
		UserAccount.UserAccountIdentifier targetId = target.getId();
		Assert.notNull(targetId, "user id can't be null");
		UserAccount.UserAccountIdentifier senderId = sender.getId();
		Assert.notNull(senderId, "user id can't be null");
		messageRepository.save(new Message(content, targetId, Message.SenderType.USER, senderId, sender.getUsername()));
		return SendMessageResponse.SUCCESS;
	}

	/**
	 * gets all messages sent to a specific user
	 * @param user UserAccountIdentifier of the user
	 * @return Streamable of all messages the user received
	 */
	public Streamable<Message> findMessagesByUser(UserAccount user) {
		UserAccount.UserAccountIdentifier userId = user.getId();
		Assert.notNull(userId, "user id can't be null");
		return messageRepository.findByRecipient(userId.toString(), Sort.by("timeStamp"));
	}

	/**
	 * checks if a user has unread messages
	 * @param user the user
	 * @return true if there are unread messages for the user, otherwise false
	 */
	public boolean hasUnreadMessages(UserAccount user) {
		UserAccount.UserAccountIdentifier userId = user.getId();
		Assert.notNull(userId, "user id can't be null");
		return messageRepository.findByRecipientAndRead(userId.toString(), false)
			.stream().findAny().isPresent();
	}

	/**
	 * checks if a user has unread messages by a specific sender
	 * @param user the user
	 * @param sender the sender
	 * @return true if there are unread messages for the user, otherwise false
	 */
	public boolean hasUnreadMessagesBySender(UserAccount user, UserAccount sender) {
		UserAccount.UserAccountIdentifier userId = user.getId();
		Assert.notNull(userId, "user id can't be null");
		return messageRepository.findByRecipientAndReadAndSender(userId.toString(), false, sender.getId())
			.stream().findAny().isPresent();
	}

	/**
	 * checks if a user has unread System messages
	 * @param user the user
	 * @return true if there are unread System messages for the user, otherwise false
	 */
	public boolean hasUnreadSystemMessages(UserAccount user) {
		UserAccount.UserAccountIdentifier userId = user.getId();
		Assert.notNull(userId, "user id can't be null");
		return messageRepository.findByRecipientAndReadAndSender(userId.toString(), false, null)
			.stream().findAny().isPresent();
	}

	/**
	 * marks a message as read
	 * @param messageId id of the message to mark as read
	 */
	public void markRead(UUID messageId) {
		messageRepository.findById(messageId).ifPresent(Message::setAsRead);
	}
}
