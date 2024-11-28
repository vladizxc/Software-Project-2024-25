package festivalmanager.messenger;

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
		return "messenger";
	}

	/**
	 * method to get the System chat of a user
	 * @param model reference to model, will contain System messages after method completion
	 * @param userAccount account of the user, of which the System messages will be shown
	 * @param messageForm MessageForm for the initial state of the form in the chat view, may be empty
	 * @return String "chat", used as view
	 */
	@GetMapping("/chat/system")
	@PreAuthorize("isAuthenticated()")
	String systemChat(Model model, @LoggedIn Optional<UserAccount> userAccount, MessageForm messageForm) {
		Assert.isTrue(userAccount.isPresent(), "user account must exist");
		model.addAttribute("messages", messenger.findSystemMessagesByUser(userAccount.get()));
		messenger.findSystemMessagesByUser(userAccount.get()).stream().forEach(messenger::markRead);
		model.addAttribute("accountId", null);
		return "chat";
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
		UserAccount sender = userAccountManagement.findAll()
			.filter(account -> (account.getId() != null))
			.filter(account -> account.getId().equals(UserAccount.UserAccountIdentifier.of(id)))
			.stream().findFirst().orElse(null);
		if(sender == null) {
			return "redirect:/messenger";
		}
		model.addAttribute("messages", messenger.findFullChatMessages(userAccount.get(), sender));
		messenger.findMessagesByUserAndSender(userAccount.get(), sender).stream().forEach(messenger::markRead);
		model.addAttribute("accountId", id);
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
			return "redirect:/messenger";
		}
		Assert.isTrue(userAccount.isPresent(), "user account must exist");
		UserAccount target = userAccountManagement.findAll()
			.filter(account -> (account.getId() != null))
			.filter(account -> account.getId().equals(UserAccount.UserAccountIdentifier.of(messageForm.id())))
			.stream().findFirst().orElse(null);
		if(target == null) {
			return "redirect:/messenger";
		}
		if(!results.hasErrors()) {
			Messenger.SendMessageResponse response =  messenger.sendUserMessage(messageForm.content(), target, userAccount.get());
			if(response != Messenger.SendMessageResponse.SUCCESS) return "redirect:/messenger";
			return "redirect:/chat/user/" + messageForm.id();
		}
		model.addAttribute("messages", messenger.findFullChatMessages(userAccount.get(), target));
		model.addAttribute("accountId", messageForm.id());
		return "chat";
	}

	/**
	 * class to represent message form from "chat" view
	 * @param content content of the message
	 * @param id UserAccountIdentifier of receiving User as String
	 */
	public record MessageForm(@NotEmpty String content, @NotEmpty String id) {}
}
