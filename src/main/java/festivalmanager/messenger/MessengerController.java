package festivalmanager.messenger;

import jakarta.validation.Valid;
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

	@GetMapping("/messenger")
	@PreAuthorize("isAuthenticated()")
	String messenger(Model model, @LoggedIn Optional<UserAccount> userAccount) {
		Assert.isTrue(userAccount.isPresent(), "user account must exist");
		model.addAttribute("chats", messenger.getUiSenders(userAccount.get()));
		return "messenger";
	}

	@GetMapping("/chat/system")
	@PreAuthorize("isAuthenticated()")
	String systemChat(Model model, @LoggedIn Optional<UserAccount> userAccount, MessageForm messageForm) {
		Assert.isTrue(userAccount.isPresent(), "user account must exist");
		model.addAttribute("messages", messenger.findSystemMessagesByUser(userAccount.get()));
		messenger.findSystemMessagesByUser(userAccount.get()).stream().forEach(messenger::markRead);
		model.addAttribute("accountId", null);
		return "chat";
	}

	@GetMapping("/chat/user/{id}")
	@PreAuthorize("isAuthenticated()")
	String systemChat(Model model, @LoggedIn Optional<UserAccount> userAccount, @PathVariable String id, MessageForm messageForm) {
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

	@PostMapping("/chat/user/**")
	@PreAuthorize("isAuthenticated()")
	String sendMessage(Model model, @LoggedIn Optional<UserAccount> userAccount, @Valid MessageForm messageForm, Errors results) {
		if(results.hasFieldErrors("id")) {
			return "redirect:/messenger";
		}
		Assert.isTrue(userAccount.isPresent(), "user account must exist");
		UserAccount target = userAccountManagement.findAll()
			.filter(account -> (account.getId() != null))
			.filter(account -> account.getId().equals(UserAccount.UserAccountIdentifier.of(messageForm.getId())))
			.stream().findFirst().orElse(null);
		if(target == null) {
			return "redirect:/messenger";
		}
		if(!results.hasErrors()) messenger.sendUserMessage(messageForm.getContent(), target, userAccount.get());
		model.addAttribute("messages", messenger.findFullChatMessages(userAccount.get(), target));
		messenger.findMessagesByUserAndSender(userAccount.get(), target).stream().forEach(messenger::markRead);
		model.addAttribute("accountId", messageForm.getId());
		return "chat";
	}
}
