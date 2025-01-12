package festivalmanager.festival.messenger;

import festivalmanager.festival.accounts.AccountManagement;
import festivalmanager.festival.messenger.Messenger;
import festivalmanager.festival.messenger.MessengerController;
import festivalmanager.festival.messenger.UiMessage;
import festivalmanager.festival.messenger.UiSender;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Streamable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.DirectFieldBindingResult;
import org.springframework.validation.Errors;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@SpringBootTest
@Transactional
//MockUser only for preAuthorization using actual users to pass into the methods
@WithMockUser
public class MessengerControllerTests {
	@Autowired
	MessengerController messengerController;

	@Autowired
	Messenger messenger;

	@Autowired
	UserAccountManagement userAccountManagement;

	@Test
	public void contextLoads() {
		Assertions.assertNotNull(messengerController);
		Assertions.assertNotNull(messenger);
		Assertions.assertNotNull(userAccountManagement);
		Assertions.assertTrue(userAccountManagement.findAll().stream().count() > 1);
		Assertions.assertTrue(userAccountManagement.findAll()
			.filter(account -> account.hasRole(AccountManagement.UserRole.MANAGER.toRole()))
			.stream().findAny().isPresent());
	}

	@Test
	public void messengerOverviewTest() {
		UserAccount user = userAccountManagement.findAll()
			.filter(account -> account.hasRole(AccountManagement.UserRole.MANAGER.toRole()))
			.stream().findFirst().orElse(null);
		Assertions.assertNotNull(user);

		Model model = new ExtendedModelMap();

		String returnedView = messengerController.messenger(model, Optional.of(user));

		Streamable<UiSender> returnedModel = (Streamable<UiSender>) model.getAttribute("chats");

		Assertions.assertEquals("chat", returnedView);
		Assertions.assertEquals("System", returnedModel.stream().findFirst().get().getName());
		long usersInSystem = userAccountManagement.findAll().stream().count();
		long roleCount = Arrays.stream(AccountManagement.UserRole.values()).count();
		Assertions.assertEquals(usersInSystem + roleCount, returnedModel.stream().count());
	}

	@Test
	public void systemChatTest() {
		UserAccount user = userAccountManagement.findAll().stream().findFirst().orElse(null);
		Assertions.assertNotNull(user);

		Messenger.SendMessageResponse response = messenger.sendSystemMessage("content", user);
		Assertions.assertEquals(Messenger.SendMessageResponse.SUCCESS, response);

		Model model = new ExtendedModelMap();

		String returnedView = messengerController.systemChat(model, Optional.of(user));

		List<UiMessage> returnedModel = (List<UiMessage>) model.getAttribute("messages");

		long systemMessageCount = messenger.findSystemMessagesByUser(user).stream().count();
		Assertions.assertEquals("chat", returnedView);
		Assertions.assertEquals(systemMessageCount, returnedModel.stream().count());
		Assertions.assertEquals("content", returnedModel.stream().toList().get((int) systemMessageCount - 1).getContent());
	}

	@Test
	public void userChatTest() {
		List<UserAccount> list = userAccountManagement.findAll().stream().toList();

		UserAccount senderUser = list.get(0);
		UserAccount receiverUser = list.get(1);

		Assertions.assertNotNull(senderUser);
		Assertions.assertNotNull(receiverUser);

		Messenger.SendMessageResponse response = messenger.sendUserMessage("content", receiverUser, senderUser);
		Assertions.assertEquals(Messenger.SendMessageResponse.SUCCESS, response);

		Model model = new ExtendedModelMap();

		String returnedView = messengerController.userChat(model,
			Optional.of(receiverUser),
			senderUser.getId().toString(),
			new MessengerController.MessageForm(null, null));

		List<UiMessage> returnedModel = (List<UiMessage>) model.getAttribute("messages");

		long userMessageCount = messenger.findFullChatMessages(receiverUser, senderUser).stream().count();
		Assertions.assertEquals("chat", returnedView);
		Assertions.assertEquals(userMessageCount, returnedModel.stream().count());
		Assertions.assertEquals("content", returnedModel.stream().toList().get((int) userMessageCount - 1).getContent());
	}

	@Test
	public void sendMessageTest() {
		List<UserAccount> list = userAccountManagement.findAll().stream().toList();

		UserAccount senderUser = list.get(0);
		UserAccount receiverUser = list.get(1);

		Assertions.assertNotNull(senderUser);
		Assertions.assertNotNull(receiverUser);
		Assertions.assertNotNull(receiverUser.getId());

		Assertions.assertEquals(0, messenger.findMessagesByUserAndSender(receiverUser, senderUser).stream().count());

		Model model = new ExtendedModelMap();
		MessengerController.MessageForm form = new MessengerController.MessageForm("content", receiverUser.getId().toString());
		Errors result = new DirectFieldBindingResult(form, "messageForm");

		String returnedView = messengerController.sendMessage(model, Optional.of(senderUser), form,  result);

		Assertions.assertFalse(result.hasErrors());
		Assertions.assertEquals("redirect:/chat/user/" + receiverUser.getId(), returnedView);
		Assertions.assertEquals(1, messenger.findMessagesByUserAndSender(receiverUser, senderUser).stream().count());
		Assertions.assertEquals("content", messenger.findMessagesByUserAndSender(receiverUser, senderUser).stream().findFirst().get().getContent());
	}
}