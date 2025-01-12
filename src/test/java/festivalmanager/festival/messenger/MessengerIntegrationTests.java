package festivalmanager.festival.messenger;

import festivalmanager.festival.accounts.AccountManagement;
import festivalmanager.festival.messenger.Message;
import festivalmanager.festival.messenger.Messenger;
import festivalmanager.festival.messenger.UiSender;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@SpringBootTest
@Transactional
public class MessengerIntegrationTests {

	@Autowired
	UserAccountManagement userAccountManagement;

	@Autowired
	Messenger messenger;

	@Test
	public void contextLoads() {
		Assertions.assertNotNull(userAccountManagement);
		Assertions.assertNotNull(messenger);
		Assertions.assertTrue(userAccountManagement.findAll().stream().count() > 1);
		Assertions.assertTrue(userAccountManagement.findAll()
			.filter(account -> account.hasRole(AccountManagement.UserRole.MANAGER.toRole()))
			.stream().findAny().isPresent());
		Assertions.assertTrue(userAccountManagement.findAll()
			.filter(account -> account.hasRole(AccountManagement.UserRole.FESTIVALLEITER.toRole()))
			.stream().findAny().isPresent());
	}

	@Test
	public void sendSystemMessage() {
		UserAccount user = userAccountManagement.findAll().stream().findFirst().orElse(null);
		Assertions.assertNotNull(user);
		Assertions.assertNotNull(user.getId());

		Assertions.assertEquals(messenger.findMessagesByUser(user).stream().count(),0);

		Messenger.SendMessageResponse response = messenger.sendSystemMessage("content", user);

		Assertions.assertEquals(response, Messenger.SendMessageResponse.SUCCESS);

		Assertions.assertEquals(messenger.findMessagesByUser(user).stream().count(), 1);
		Assertions.assertEquals(messenger.findSystemMessagesByUser(user).stream().count(), 1);
		Message message = messenger.findMessagesByUser(user).stream().findFirst().orElse(null);
		Assertions.assertNotNull(message);
		Assertions.assertEquals(message.getRecipient(), user.getId());
		Assertions.assertEquals(message.getContent(), "content");
		Assertions.assertEquals(message.getSenderName(), "System");
		Assertions.assertEquals(message.getMessageType(), Message.MessageType.SYSTEM);
	}

	@Test
	public void sendGroupMessage() {
		UserAccount user = userAccountManagement.findAll().stream().findFirst().orElse(null);
		Assertions.assertNotNull(user);
		Assertions.assertNotNull(user.getId());

		AccountManagement.UserRole role = AccountManagement.UserRole.valueOf(user.getRoles().stream().findFirst().get().getName());
		Assertions.assertNotNull(role);

		UserAccount addedUser = userAccountManagement.create("additional user for test", Password.UnencryptedPassword.of("123"), role.toRole());

		Assertions.assertEquals(0, messenger.findGroupMessages(role).stream().count());
		Assertions.assertEquals(0, messenger.findGroupMessagesToUser(role, user).stream().count());
		Assertions.assertEquals(0, messenger.findGroupMessagesToUser(role, addedUser).stream().count());
		Assertions.assertFalse(messenger.hasUnreadGroupMessagesInGroup(user, role));

		messenger.sendGroupMessage("content", role, user);

		Assertions.assertEquals(1, messenger.findGroupMessages(role).stream().count());
		Assertions.assertEquals(1, messenger.findGroupMessagesToUser(role, user).stream().count());
		Assertions.assertEquals(1, messenger.findGroupMessagesToUser(role, addedUser).stream().count());
		Assertions.assertTrue(messenger.hasUnreadGroupMessagesInGroup(user, role));
		Assertions.assertNotEquals(messenger.findGroupMessagesToUser(role, addedUser).stream().findFirst().get(),
			messenger.findGroupMessagesToUser(role, user).stream().findFirst().get());
		Assertions.assertEquals(user.getId(), messenger.findGroupMessages(role).stream().findFirst().get().getSender());
	}

	@Test
	public void unreadTracking() {
		UserAccount user = userAccountManagement.findAll().stream().findFirst().orElse(null);
		Assertions.assertNotNull(user);
		Assertions.assertNotNull(user.getId());

		Assertions.assertEquals(messenger.findMessagesByUser(user).stream().count(),0);
		Assertions.assertFalse(messenger.hasUnreadMessages(user));
		Assertions.assertFalse(messenger.hasUnreadSystemMessages(user));
		Assertions.assertFalse(messenger.hasUnreadMessagesBySender(user, user));

		messenger.sendSystemMessage("content", user);

		Assertions.assertTrue(messenger.hasUnreadMessages(user));
		Assertions.assertTrue(messenger.hasUnreadSystemMessages(user));
		Assertions.assertFalse(messenger.hasUnreadMessagesBySender(user, user));

		Message message = messenger.findMessagesByUser(user).stream().findFirst().orElse(null);
		Assertions.assertNotNull(message);
		Assertions.assertNotNull(message.getId());

		Assertions.assertFalse(message.getRead());
		messenger.markRead(message);

		Message messageAfterMarkRead = messenger.findMessagesByUser(user).stream().findFirst().orElse(null);
		Assertions.assertNotNull(messageAfterMarkRead);
		Assertions.assertNotNull(messageAfterMarkRead.getId());

		Assertions.assertTrue(messageAfterMarkRead.getRead());
		Assertions.assertFalse(messenger.hasUnreadMessages(user));

		messenger.sendUserMessage("content", user, user);

		Assertions.assertTrue(messenger.hasUnreadMessagesBySender(user, user));
		Assertions.assertFalse(messenger.hasUnreadSystemMessages(user));
	}

	@Test
	public void sendUserMessage() {
		List<UserAccount> list = userAccountManagement.findAll().stream().toList();

		UserAccount senderUser = list.get(0);
		UserAccount receiverUser = list.get(1);

		Assertions.assertNotNull(senderUser);
		Assertions.assertNotNull(senderUser.getId());
		Assertions.assertNotNull(receiverUser);
		Assertions.assertNotNull(receiverUser.getId());

		Assertions.assertEquals(messenger.findMessagesByUser(receiverUser).stream().count(),0);

		Messenger.SendMessageResponse response = messenger.sendUserMessage("content", receiverUser, senderUser);

		Assertions.assertEquals(response, Messenger.SendMessageResponse.SUCCESS);

		Assertions.assertEquals(messenger.findMessagesByUser(receiverUser).stream().count(), 1);
		Assertions.assertEquals(messenger.findSystemMessagesByUser(receiverUser).stream().count(), 0);
		Assertions.assertEquals(messenger.findMessagesByUserAndSender(receiverUser, senderUser).stream().count(), 1);
		Assertions.assertEquals(messenger.findFullChatMessages(receiverUser, senderUser).stream().count(), 1);
		Assertions.assertEquals(messenger.findFullChatMessages(senderUser, receiverUser).stream().count(), 1);
		Message message = messenger.findMessagesByUser(receiverUser).stream().findFirst().orElse(null);
		Assertions.assertNotNull(message);
		Assertions.assertEquals(message.getContent(), "content");
		Assertions.assertEquals(message.getSender(), senderUser.getId());
		Assertions.assertEquals(message.getRecipient(), receiverUser.getId());

		String senderName = senderUser.getUsername();
		Assertions.assertNotNull(senderName);
		Assertions.assertEquals(message.getSenderName(), senderName);
		Assertions.assertEquals(message.getMessageType(), Message.MessageType.USER);

		messenger.sendUserMessage("content", senderUser, receiverUser);
		Assertions.assertEquals(messenger.findMessagesByUserAndSender(receiverUser, senderUser).stream().count(), 1);
		Assertions.assertEquals(messenger.findFullChatMessages(receiverUser, senderUser).stream().count(), 2);
		Assertions.assertEquals(messenger.findFullChatMessages(senderUser, receiverUser).stream().count(), 2);

	}

	@Test
	public void ascendingTimeStamps() {
		UserAccount user = userAccountManagement.findAll().stream().findFirst().orElse(null);
		Assertions.assertNotNull(user);
		Assertions.assertNotNull(user.getId());

		Assertions.assertEquals(messenger.findMessagesByUser(user).stream().count(),0);
		try {
			messenger.sendSystemMessage("1", user);
			Thread.sleep(100);
			messenger.sendSystemMessage("2", user);
			Thread.sleep(100);
			messenger.sendSystemMessage("3", user);
		} catch (InterruptedException e) {
			Assertions.fail("test interupted");
		}

		Assertions.assertEquals(messenger.findMessagesByUser(user).stream().count(),3);

		List<Message> list = messenger.findMessagesByUser(user).stream().toList();

		Assertions.assertEquals(list.get(0).getContent(), "1");
		Assertions.assertTrue(list.get(0).getTimeStamp().isBefore(list.get(1).getTimeStamp()));
		Assertions.assertEquals(list.get(1).getContent(), "2");
		Assertions.assertTrue(list.get(1).getTimeStamp().isBefore(list.get(2).getTimeStamp()));
		Assertions.assertEquals(list.get(2).getContent(), "3");
	}

	@Test
	public void uiSenderTest() {
		long userCount = userAccountManagement.findAll().stream().count();
		long roleCount = Arrays.stream(AccountManagement.UserRole.values()).count();

		List<UserAccount> list = userAccountManagement.findAll().stream().toList();

		UserAccount senderUser = userAccountManagement.findAll()
			.filter(account -> account.hasRole(AccountManagement.UserRole.MANAGER.toRole()))
			.stream().findFirst().orElse(null);;
		UserAccount receiverUser = userAccountManagement.findAll()
			.filter(account -> account.hasRole(AccountManagement.UserRole.FESTIVALLEITER.toRole()))
			.stream().findFirst().orElse(null);;

		Assertions.assertNotNull(senderUser);
		Assertions.assertNotNull(senderUser.getId());
		Assertions.assertNotNull(receiverUser);
		Assertions.assertNotNull(receiverUser.getId());

		Assertions.assertEquals(messenger.getUiSenders(receiverUser).stream().count(), userCount + roleCount);
		Assertions.assertEquals(messenger.getUiSenders(receiverUser).filter(UiSender::getUnread).stream().count(), 0);

		messenger.sendSystemMessage("content", receiverUser);
		messenger.sendUserMessage("content", receiverUser, senderUser);

		Assertions.assertEquals(messenger.getUiSenders(receiverUser).stream().count(), userCount + roleCount);
		Assertions.assertEquals(messenger.getUiSenders(receiverUser).filter(UiSender::getUnread).stream().count(), 2);

		Assertions.assertTrue(messenger.getUiSenders(receiverUser)
			.filter(UiSender::getUnread)
			.filter(uiSender -> uiSender.getName().equals("System"))
			.stream().findAny().isPresent());

		Assertions.assertTrue(messenger.getUiSenders(receiverUser)
			.filter(UiSender::getUnread)
			.filter(uiSender -> (uiSender.getAccount() != null))
			.filter(uiSender -> uiSender.getAccount().equals(senderUser))
			.stream().findAny().isPresent());

		Message message = messenger.findMessagesByUserAndSender(receiverUser, senderUser).stream().findFirst().orElse(null);

		Assertions.assertNotNull(message);

		messenger.markRead(message);

		Assertions.assertTrue(messenger.getUiSenders(receiverUser)
			.filter(UiSender::getUnread)
			.filter(uiSender -> uiSender.getName().equals("System"))
			.stream().findAny().isPresent());

		Assertions.assertFalse(messenger.getUiSenders(receiverUser)
			.filter(UiSender::getUnread)
			.filter(uiSender -> (uiSender.getAccount() != null))
			.filter(uiSender -> uiSender.getAccount().equals(senderUser))
			.stream().findAny().isPresent());

		Assertions.assertEquals(messenger.getUiSenders(receiverUser).filter(UiSender::getUnread).stream().count(), 1);

		messenger.sendGroupMessage("content 2", AccountManagement.UserRole.FESTIVALLEITER, senderUser);

		Assertions.assertEquals(messenger.getUiSenders(receiverUser).filter(UiSender::getUnread).stream().count(), 2);
	}
}
