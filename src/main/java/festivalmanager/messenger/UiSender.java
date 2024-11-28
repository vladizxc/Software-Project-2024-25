package festivalmanager.messenger;

import org.salespointframework.useraccount.UserAccount;

/**
 * Class to represent the possible chats a user could receive messages from, including if there are unread messages in them
 */
public class UiSender {
	final private String name;
	private Boolean unread;
	final private UserAccount.UserAccountIdentifier userId;
	final private UserAccount account;

	protected UiSender(String name, Boolean unread, UserAccount.UserAccountIdentifier userId, UserAccount account) {
		this.name = name;
		this.unread = unread;
		this.userId = userId;
		this.account = account;
	}

	/**
	 * @return true if there are unread messages in the chat
	 */
	public Boolean getUnread() {
		return unread;
	}

	protected UiSender setUnread(Boolean unread) {
		this.unread = unread;
		return this;
	}

	/**
	 * @return name of the Sender in the chat, may be "System"
	 */
	public String getName() {
		return name;
	}

	protected UserAccount getAccount() {
		return account;
	}

	/**
	 * function called from "messenger" view to get the end of the link to the represented chat
	 * @return end of the link either "system" or "user/{id}"
	 */
	public String getLink() {
		if(account == null) {
			return "system";
		} else {
			return "user/" + userId.toString();
		}
	}

	protected static UiSender fromUserAccount(UserAccount account) {
		UserAccount.UserAccountIdentifier userId = account.getId();
		String name = account.getUsername();
		return new UiSender(name, false, userId, account);
	}
}
