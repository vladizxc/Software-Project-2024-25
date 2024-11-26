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

		Assertions.assertEquals(messenger.findMessagesByUser(user.getId()).stream().count(),0);

		Messenger.SendMessageResponse response = messenger.sendSystemMessage("content", user.getId());

		Assertions.assertEquals(response, Messenger.SendMessageResponse.SUCCESS);

		Assertions.assertEquals(messenger.findMessagesByUser(user.getId()).stream().count(), 1);
		Message message = messenger.findMessagesByUser(user.getId()).stream().findFirst().orElse(null);
		Assertions.assertNotNull(message);
		Assertions.assertEquals(message.getRecipient(), user.getId());
		Assertions.assertEquals(message.getContent(), "content");
		Assertions.assertEquals(messenger.getSenderName(message), "System");
	}

	@Test
	public void unreadTracking() {
		usersExist(1);

		UserAccount user = userAccountManagement.findAll().stream().findFirst().orElse(null);
		Assertions.assertNotNull(user);
		Assertions.assertNotNull(user.getId());

		Assertions.assertEquals(messenger.findMessagesByUser(user.getId()).stream().count(),0);
		Assertions.assertFalse(messenger.hasUnreadMessages(user.getId()));

		messenger.sendSystemMessage("content", user.getId());

		Assertions.assertTrue(messenger.hasUnreadMessages(user.getId()));

		Message message = messenger.findMessagesByUser(user.getId()).stream().findFirst().orElse(null);
		Assertions.assertNotNull(message);
		Assertions.assertNotNull(message.getId());

		Assertions.assertFalse(message.getRead());
		messenger.markRead(message.getId());

		Assertions.assertTrue(message.getRead());
		Assertions.assertFalse(messenger.hasUnreadMessages(user.getId()));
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

		Assertions.assertEquals(messenger.findMessagesByUser(receiverUser.getId()).stream().count(),0);

		Messenger.SendMessageResponse response = messenger.sendUserMessage("content", receiverUser.getId(), senderUser.getId());

		Assertions.assertEquals(response, Messenger.SendMessageResponse.SUCCESS);

		Assertions.assertEquals(messenger.findMessagesByUser(receiverUser.getId()).stream().count(), 1);
		Message message = messenger.findMessagesByUser(receiverUser.getId()).stream().findFirst().orElse(null);
		Assertions.assertNotNull(message);
		Assertions.assertEquals(message.getContent(), "content");
		Assertions.assertEquals(message.getSender(), senderUser.getId());
		Assertions.assertEquals(message.getRecipient(), receiverUser.getId());

		String senderName = senderUser.getUsername();
		Assertions.assertNotNull(senderName);
		Assertions.assertEquals(messenger.getSenderName(message), senderName);
	}

	@Test
	public void ascendingTimeStamps() {
		usersExist(1);

		UserAccount user = userAccountManagement.findAll().stream().findFirst().orElse(null);
		Assertions.assertNotNull(user);
		Assertions.assertNotNull(user.getId());

		Assertions.assertEquals(messenger.findMessagesByUser(user.getId()).stream().count(),0);

		messenger.sendSystemMessage("1", user.getId());
		messenger.sendSystemMessage("2", user.getId());
		messenger.sendSystemMessage("3", user.getId());

		Assertions.assertEquals(messenger.findMessagesByUser(user.getId()).stream().count(),3);

		List<Message> list = messenger.findMessagesByUser(user.getId()).stream().toList();

		Assertions.assertEquals(list.get(0).getContent(), "1");
		Assertions.assertTrue(list.get(0).getTimeStamp().isBefore(list.get(1).getTimeStamp()));
		Assertions.assertEquals(list.get(1).getContent(), "2");
		Assertions.assertTrue(list.get(1).getTimeStamp().isBefore(list.get(2).getTimeStamp()));
		Assertions.assertEquals(list.get(2).getContent(), "3");
	}
}
