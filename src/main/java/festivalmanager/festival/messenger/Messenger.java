package festivalmanager.festival.messenger;

import festivalmanager.festival.accounts.AccountManagement;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Service to send and receive messages
 */
@Service
public class Messenger {
	private final MessageRepository messageRepository;
	private final UserAccountManagement userAccountManagement;

	/**
	 * Constructor for Messenger
	 * @param messageRepository repository of messages the messenger uses
	 * @param userAccountManagement salespoint user management to distribute messages
	 */
	Messenger(MessageRepository messageRepository, UserAccountManagement userAccountManagement) {
		Assert.notNull(messageRepository, "messageRepository must not be null");
		Assert.notNull(userAccountManagement, "userAccountManagement must not be null");

		this.messageRepository = messageRepository;
		this.userAccountManagement = userAccountManagement;
	}

	/**
	 * result of sending a message
	 */
	public enum SendMessageResponse {
		SUCCESS,
		TARGET_NOT_FOUND,
		SENDER_NOT_FOUND,
	}

	/**
	 * sends System message to user
	 * @param content content of the message
	 * @param target receiving user
	 * @return SUCCESS if message sent successfully or TARGET_NOT_FOUND if receiving user not found
	 */
	public SendMessageResponse sendSystemMessage(String content,
												 UserAccount target) {
		UserAccount.UserAccountIdentifier targetId = target.getId();
		Assert.notNull(targetId, "user id can't be null");
		messageRepository.save(new Message(content, targetId, null, Message.MessageType.SYSTEM, null, "System", null));
		return SendMessageResponse.SUCCESS;
	}

	/**
	 * sends message from one user to another
	 * @param content content of the message
	 * @param target receiving user
	 * @param sender sending user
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
		messageRepository.save(new Message(content, targetId, null, Message.MessageType.USER, senderId, sender.getUsername(), null));
		return SendMessageResponse.SUCCESS;
	}

	/**
	 * sends message from one user to a group
	 * @param content content of the message
	 * @param targetRole the group to receive the message
	 * @param sender sending user
	 * @return SUCCESS
	 */
	public SendMessageResponse sendGroupMessage(String content,
												AccountManagement.UserRole targetRole,
												UserAccount sender) {
		UserAccount.UserAccountIdentifier senderId = sender.getId();
		Assert.notNull(senderId, "user id can't be null");
		Assert.notNull(targetRole, "target role can't be null");
		UUID messageSharedId = UUID.randomUUID();
		messageRepository.saveAll(userAccountManagement.findAll()
			.filter(user -> user.hasRole(targetRole.toRole()))
			.filter(user -> user.getId() != null)
			.map(user -> new Message(content, user.getId(), targetRole, Message.MessageType.GROUP, senderId, sender.getUsername(), messageSharedId)));
		return SendMessageResponse.SUCCESS;
	}

	/**
	 * gets all messages sent to a specific user
	 * @param user the user
	 * @return Streamable of all messages the user received
	 */
	public Streamable<Message> findMessagesByUser(UserAccount user) {
		UserAccount.UserAccountIdentifier userId = user.getId();
		Assert.notNull(userId, "user id can't be null");
		return messageRepository.findByRecipient(userId.toString(), Sort.by("timeStamp"));
	}

	/**
	 * gets all messages sent to a specific user by another specific user
	 * @param user receiving user
	 * @param sender sending user
	 * @return Streamable of all messages the user received
	 */
	public Streamable<Message> findMessagesByUserAndSender(UserAccount user, UserAccount sender) {
		UserAccount.UserAccountIdentifier userId = user.getId();
		Assert.notNull(userId, "user id can't be null");
		UserAccount.UserAccountIdentifier senderId = sender.getId();
		Assert.notNull(senderId, "user id can't be null");
		return messageRepository.findByRecipientAndSender(userId.toString(),
			senderId,
			Sort.by("timeStamp"))
			.filter(message -> message.getMessageType().equals(Message.MessageType.USER));
	}

	/**
	 * gets all messages sent between two users
	 * @param user one of the users
	 * @param otherUser one of the users
	 * @return Streamable of all messages sent between the users, sorted by timestamp in ascending order
	 */
	public Streamable<Message> findFullChatMessages(UserAccount user, UserAccount otherUser) {
		UserAccount.UserAccountIdentifier userId = user.getId();
		Assert.notNull(userId, "user id can't be null");
		UserAccount.UserAccountIdentifier otherUserId = otherUser.getId();
		Assert.notNull(otherUserId, "user id can't be null");
		if(user.equals(otherUser)) return findMessagesByUserAndSender(user, otherUser);
		return messageRepository.findByRecipientInAndSenderIn(
			Arrays.asList(userId.toString(), otherUserId.toString()),
			Arrays.asList(userId, otherUserId),
			Sort.by("timeStamp"))
			.filter(message -> !message.getSender().equals(message.getRecipient()))
			.filter(message -> message.getMessageType().equals(Message.MessageType.USER));
	}

	/**
	 * gets all System messages sent to a user
	 * @param user the user
	 * @return Streamable of all System messages received by the User, sorted by timestamp in ascending order
	 */
	public Streamable<Message> findSystemMessagesByUser(UserAccount user) {
		UserAccount.UserAccountIdentifier userId = user.getId();
		Assert.notNull(userId, "user id can't be null");
		return messageRepository.findByRecipientAndSender(userId.toString(),
			null,
			Sort.by("timeStamp"));
	}

	/**
	 * gets all Group Messages sent to a group
	 * @param group the group
	 * @return Streamable of all messages sent to the group, sorted by timestamp in ascending order
	 */
	public Streamable<Message> findGroupMessages(AccountManagement.UserRole group) {
		return messageRepository.findDistinctByReceivingRoleOrderByTimeStampAsc(group);
	}

	/**
	 * gets all Group messages sent to a specific user in a specific group
	 * @param group the group
	 * @param user the user
	 * @return Streamable of all found messages, sorted by timestamp in ascending order
	 */
	public Streamable<Message> findGroupMessagesToUser(AccountManagement.UserRole group, UserAccount user) {
		UserAccount.UserAccountIdentifier userId = user.getId();
		Assert.notNull(userId, "user id can't be null");
		return messageRepository.findByRecipientAndReceivingRole(userId.toString(), group, Sort.by("timeStamp"));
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
			.filter(message -> message.getMessageType().equals(Message.MessageType.USER))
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
	 * checks if a user has unread Group messages for a group
	 * @param user the user
	 * @param group the group
	 * @return true if there are unread messages for the user sent to the group
	 */
	public boolean hasUnreadGroupMessagesInGroup(UserAccount user, AccountManagement.UserRole group) {
		UserAccount.UserAccountIdentifier userId = user.getId();
		Assert.notNull(userId, "user id can't be null");
		return messageRepository.findByRecipientAndReceivingRoleAndRead(userId.toString(), group, false)
			.stream().findAny().isPresent();
	}

	/**
	 * marks a message as read
	 * @param message the message to mark as read
	 */
	public void markRead(Message message) {
		messageRepository.findById(message.getId()).ifPresent(m -> messageRepository.save(m.setAsRead()));
	}

	private Streamable<UiSender> getSystemChat(UserAccount user) {
		return Streamable.of(
			List.of(new UiSender("System", hasUnreadSystemMessages(user), null, null, null)));
	}

	private Streamable<UiSender> getGroupChats(UserAccount user) {
		if (user.hasRole(AccountManagement.UserRole.MANAGER.toRole()) |
			user.hasRole(AccountManagement.UserRole.FESTIVALLEITER.toRole())) {
			//Manager und Leiter sehen alle Gruppen
			return Streamable.of(AccountManagement.UserRole.values())
				.map(UiSender::fromRole)
				.map(uiSender -> uiSender.setUnread(hasUnreadGroupMessagesInGroup(user, uiSender.getRole())));
		} else {
			//Andere sehen eigene Rollen
			return user.getRoles()
				.map(Role::toString)
				.map(AccountManagement.UserRole::valueOf)
				.map(UiSender::fromRole)
				.map(uiSender -> uiSender.setUnread(hasUnreadGroupMessagesInGroup(user, uiSender.getRole())));
		}
	}

	private Streamable<UiSender> getUserChats(UserAccount user) {
		if (user.hasRole(AccountManagement.UserRole.MANAGER.toRole()) |
			user.hasRole(AccountManagement.UserRole.FESTIVALLEITER.toRole())) {
			//Manager und Leiter chat mit allen Nutzern
			return userAccountManagement.findAll()
				.filter(account -> !account.equals(user))
				.map(UiSender::fromUserAccount)
				.map(uiSender -> uiSender.setUnread(hasUnreadMessagesBySender(user, uiSender.getAccount())));
		} else {
			//Andere chat mit Managern und Leiter
			return userAccountManagement.findAll()
				.filter(account -> account.hasRole(AccountManagement.UserRole.MANAGER.toRole()) |
					account.hasRole(AccountManagement.UserRole.FESTIVALLEITER.toRole()))
				.map(UiSender::fromUserAccount)
				.map(uiSender -> uiSender.setUnread(hasUnreadMessagesBySender(user, uiSender.getAccount())));
		}
	}

	/**
	 * checks if a user is allowed to send a user message to another user
	 * @param sender the sending user
	 * @param receiver the receiving user
	 * @return true if allowed or false if not allowed
	 */
	static public boolean allowedToMessage(UserAccount sender, UserAccount receiver) {
		if (sender.hasRole(AccountManagement.UserRole.MANAGER.toRole()) ||
			sender.hasRole(AccountManagement.UserRole.FESTIVALLEITER.toRole())) {
			return true;
		} else if (receiver.hasRole(AccountManagement.UserRole.FESTIVALLEITER.toRole())) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * gets the chats that a user can receive messages from and converts them to a more useful class
	 * for the frontend including unread message status
	 * @param user the user
	 * @return Streamable of UiSenders of all accounts the user can receive messages from
	 */
	public Streamable<UiSender> getUiSenders(UserAccount user) {
		Streamable<UiSender> emptyStreamable = Streamable.empty();
		return emptyStreamable
			.and(getSystemChat(user))
			.and(getGroupChats(user))
			.and(getUserChats(user));
	}
}
