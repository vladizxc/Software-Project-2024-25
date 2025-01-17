package festivalmanager.festival.messenger;

import festivalmanager.festival.accounts.AccountManagement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Optional;

/**
 * controller for the messenger functionality of the festival manager
 */
@Controller
public class MessengerController {
	private final Messenger messenger;
	private final UserAccountManagement userAccountManagement;

	/**
	 * @param messenger Messenger service
	 * @param userAccountManagement salespoint user account management to check for existence of users mostly
	 */
	MessengerController(Messenger messenger, UserAccountManagement userAccountManagement) {
		Assert.notNull(messenger, "Messenger must not be null");
		Assert.notNull(userAccountManagement, "Messenger must not be null");

		this.messenger = messenger;
		this.userAccountManagement = userAccountManagement;
	}

	/**
	 * method to get the messenger overview of all chats
	 * @param model reference to model, will contain chats after method completion
	 * @param userAccount account of the user, of which the chats will be shown
	 * @return String "messenger", used as view
	 */
	@GetMapping("/messenger")
	@PreAuthorize("isAuthenticated()")
	String messenger(Model model, @LoggedIn Optional<UserAccount> userAccount) {
		Assert.isTrue(userAccount.isPresent(), "user account must exist");
		model.addAttribute("chats", messenger.getUiSenders(userAccount.get()));
		return "chat";
	}

	/**
	 * method to get the System chat of a user
	 * @param model reference to model, will contain System messages after method completion
	 * @param userAccount account of the user, of which the System messages will be shown
	 * @return String "chat", used as view
	 */
	@GetMapping("/chat/system")
	@PreAuthorize("isAuthenticated()")
	String systemChat(Model model, @LoggedIn Optional<UserAccount> userAccount) {
		Assert.isTrue(userAccount.isPresent(), "user account must exist");
		model.addAttribute("chats", messenger.getUiSenders(userAccount.get()));
		UiMessageFactory uiMessageFactory = new UiMessageFactory(userAccount.get());
		model.addAttribute("messages", messenger.findSystemMessagesByUser(userAccount.get()).map(uiMessageFactory::fromMessage).toList());
		messenger.findSystemMessagesByUser(userAccount.get()).stream().forEach(messenger::markRead);
		model.addAttribute("chatName", "System");
		model.addAttribute("accountId", null);
		model.addAttribute("groupName", null);
		return "chat";
	}

	/**
	 * method to get a group chat
	 * @param model reference to model, will contain Group messages after method completion
	 * @param userAccount account of the user
	 * @param groupName name of the group as String value of accounts.AccountManagement.UserRole
	 * @param groupMessageForm  GroupMessageForm for the initial state of the form in the chat view, may be empty
	 * @return String "chat", used as view
	 */
	@GetMapping("/chat/group/{groupName}")
	@PreAuthorize("isAuthenticated()")
	String groupChat(Model model,
					 @LoggedIn Optional<UserAccount> userAccount,
					 @PathVariable String groupName,
					 GroupMessageForm groupMessageForm) {
		Assert.isTrue(userAccount.isPresent(), "user account must exist");
		model.addAttribute("chats", messenger.getUiSenders(userAccount.get()));
		AccountManagement.UserRole chatRole;
		try {
			chatRole = AccountManagement.UserRole.valueOf(groupName);
		} catch (IllegalArgumentException e) {
			return "redirect:/messenger";
		}
		UiMessageFactory uiMessageFactory = new UiMessageFactory(userAccount.get());
		model.addAttribute("accountId", null);
		boolean permitted = false;
		model.addAttribute("messages", messenger.findGroupMessages(chatRole).map(uiMessageFactory::fromMessage).toList());
		if(userAccount.get().hasRole(chatRole.toRole())) {
			permitted = true;
			//overwrite with messages to the user if in correct group to show unread
			model.addAttribute("messages", messenger.findGroupMessagesToUser(chatRole, userAccount.get()).map(uiMessageFactory::fromMessage).toList());
			messenger.findGroupMessagesToUser(chatRole, userAccount.get()).stream().forEach(messenger::markRead);
			model.addAttribute("groupName", null);
			model.addAttribute("chatName", groupName);
		}
		if (userAccount.get().hasRole(AccountManagement.UserRole.MANAGER.toRole()) |
			userAccount.get().hasRole(AccountManagement.UserRole.FESTIVALLEITER.toRole())) {
			permitted = true;
			model.addAttribute("groupName", groupName);
			model.addAttribute("chatName", groupName);
		}
		if(permitted) {
			return "chat";
		} else {
			return "redirect:/messenger";
		}
	}

	/**
	 * method to get the System chat of a user with another user
	 * @param model reference to model, will contain messages after method completion
	 * @param userAccount account of the user requesting their chat with another user
	 * @param id String of UserAccountIdentifier of the other user
	 * @param messageForm MessageForm for the initial state of the form in the chat view, may be empty
	 * @return String "chat", used as view
	 */
	@GetMapping("/chat/user/{id}")
	@PreAuthorize("isAuthenticated()")
	String userChat(Model model, @LoggedIn Optional<UserAccount> userAccount, @PathVariable String id, MessageForm messageForm) {
		Assert.isTrue(userAccount.isPresent(), "user account must exist");
		model.addAttribute("chats", messenger.getUiSenders(userAccount.get()));
		UserAccount sender = userAccountManagement.get(UserAccount.UserAccountIdentifier.of(id)).orElse(null);
		if(sender == null) {
			return "redirect:/messenger";
		}
		UiMessageFactory uiMessageFactory = new UiMessageFactory(userAccount.get());
		model.addAttribute("messages", messenger.findFullChatMessages(userAccount.get(), sender).map(uiMessageFactory::fromMessage).toList());
		messenger.findMessagesByUserAndSender(userAccount.get(), sender).stream().forEach(messenger::markRead);
		if(Messenger.allowedToMessage(userAccount.get(), sender)) {
			model.addAttribute("accountId", id);
		} else {
			model.addAttribute("accountId", null);
		}
		model.addAttribute("groupName", null);
		model.addAttribute("chatName", userAccountManagement.get(UserAccount.UserAccountIdentifier.of(id)).orElse(null).getUsername());
		return "chat";
	}

	/**
	 * method to send messages from one user to another
	 * @param model reference to model, will contain messages in the chat the message was sent from,
	 * if the content of the message was empty
	 * @param userAccount account of the user sending a message
	 * @param messageForm form containing the UserAccountIdentifier of the receiving user,
	 * and the content of the message
	 * @param results reference to Errors, used for validation of messageForm
	 * and will contain any errors with it after message completion
	 * @return either a redirect to messenger, or to the chat the message was sent from,
	 * or the "chat" view with errors
	 */
	@PostMapping("/chat/user/**")
	@PreAuthorize("isAuthenticated()")
	String sendMessage(Model model, @LoggedIn Optional<UserAccount> userAccount, @Valid MessageForm messageForm, Errors results) {
		if(results.hasFieldErrors("id")) {
			//no soft fail because chat can't be rendered
			return "redirect:/messenger";
		}
		Assert.isTrue(userAccount.isPresent(), "user account must exist");
		UserAccount target = userAccountManagement.get(UserAccount.UserAccountIdentifier.of(messageForm.id())).orElse(null);
		if(target == null) {
			//no soft fail because chat can't be rendered
			return "redirect:/messenger";
		}
		if(!Messenger.allowedToMessage(userAccount.get(), target)) {
			results.rejectValue("id", "Unauthorized");
		}
		if(!results.hasErrors()) {
			Messenger.SendMessageResponse response =  messenger.sendUserMessage(messageForm.content(), target, userAccount.get());
			if(response != Messenger.SendMessageResponse.SUCCESS) return "redirect:/messenger";
			return "redirect:/chat/user/" + messageForm.id();
		}
		UiMessageFactory uiMessageFactory = new UiMessageFactory(userAccount.get());
		model.addAttribute("messages", messenger.findFullChatMessages(userAccount.get(), target).map(uiMessageFactory::fromMessage).toList());
		model.addAttribute("accountId", messageForm.id());
		model.addAttribute("chatName", userAccountManagement.get(UserAccount.UserAccountIdentifier.of(messageForm.id)).orElse(null).getUsername());
		model.addAttribute("groupName", null);
		model.addAttribute("chats", messenger.getUiSenders(userAccount.get()));
		return "chat";
	}

	/**
	 * method to send a group message
	 * @param model reference to model
	 * @param userAccount user sending the message
	 * @param groupMessageForm form containing the name of the Group and content of the message
	 * @param results reference to Errors
	 * @return view name of redirect to messenger or the group chat
	 */
	@PostMapping("/chat/group/**")
	@PreAuthorize("hasAnyRole('MANAGER', 'FESTIVALLEITER')")
	String sendGroupMessage(Model model,
							@LoggedIn Optional<UserAccount> userAccount,
							@Valid GroupMessageForm groupMessageForm,
							Errors results) {
		if(results.hasFieldErrors("group")) {
			//no soft fail because chat can't be rendered
			return "redirect:/messenger";
		}
		AccountManagement.UserRole group;
		try {
			group = AccountManagement.UserRole.valueOf(groupMessageForm.group);
		} catch (IllegalArgumentException e) {
			//no soft fail because chat can't be rendered
			return "redirect:/messenger";
		}
		Assert.isTrue(userAccount.isPresent(), "user account must exist");
		if(!results.hasErrors()) {
			Messenger.SendMessageResponse response =  messenger.sendGroupMessage(groupMessageForm.content(), group, userAccount.get());
			if(response != Messenger.SendMessageResponse.SUCCESS) return "redirect:/messenger";
		}
		return "redirect:/chat/group/" + groupMessageForm.group;
	}

	/**
	 * class to represent message form from "chat" view
	 * @param content content of the message
	 * @param id UserAccountIdentifier of receiving User as String
	 */
	public record MessageForm(@NotEmpty String content, @NotEmpty String id) {}

	/**
	 * class to represent group message form from "chat" view
	 * @param content content of the message
	 * @param group name of the group as String value of accounts.AccountManagement.UserRole
	 */
	public record GroupMessageForm(@NotEmpty String content, @NotEmpty String group) {}
}
