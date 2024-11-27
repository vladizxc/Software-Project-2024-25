package festivalmanager.messenger;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@SpringBootTest
@Transactional
public class MessengerIntegrationTests {

	@Autowired
	UserAccountManagement userAccountManagement;

	@Autowired
	Messenger messenger;

	/**
	 * tests if there are accounts to send messages to, so the issue is easier to identify
	 * @param n minimum number of users to check for
	 */
	private void usersExist(Integer n) {
		Assertions.assertTrue(userAccountManagement.findAll().stream().count() >= n);
	}

	@Test
	public void sendSystemMessage() {
		usersExist(1);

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
		Assertions.assertEquals(message.getSenderType(), Message.SenderType.SYSTEM);
	}

	@Test
	public void unreadTracking() {
		usersExist(1);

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
		usersExist(2);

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
		Assertions.assertEquals(message.getSenderType(), Message.SenderType.USER);

		messenger.sendUserMessage("content", senderUser, receiverUser);
		Assertions.assertEquals(messenger.findMessagesByUserAndSender(receiverUser, senderUser).stream().count(), 1);
		Assertions.assertEquals(messenger.findFullChatMessages(receiverUser, senderUser).stream().count(), 2);
		Assertions.assertEquals(messenger.findFullChatMessages(senderUser, receiverUser).stream().count(), 2);

	}

	@Test
	public void ascendingTimeStamps() {
		usersExist(1);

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
		usersExist(2);

		long userCount = userAccountManagement.findAll().stream().count();

		List<UserAccount> list = userAccountManagement.findAll().stream().toList();

		UserAccount senderUser = list.get(0);
		UserAccount receiverUser = list.get(1);

		Assertions.assertNotNull(senderUser);
		Assertions.assertNotNull(senderUser.getId());
		Assertions.assertNotNull(receiverUser);
		Assertions.assertNotNull(receiverUser.getId());

		Assertions.assertEquals(messenger.getUiSenders(receiverUser).stream().count(), 1 + userCount);
		Assertions.assertEquals(messenger.getUiSenders(receiverUser).filter(UiSender::getUnread).stream().count(), 0);

		messenger.sendSystemMessage("content", receiverUser);
		messenger.sendUserMessage("content", receiverUser, senderUser);

		Assertions.assertEquals(messenger.getUiSenders(receiverUser).stream().count(), 1 + userCount);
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
	}
}
