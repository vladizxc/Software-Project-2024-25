package festivalmanager.festival.messenger;

import festivalmanager.festival.accounts.AccountManagement;
import org.salespointframework.useraccount.UserAccount;

/**
 * Class to represent the possible chats a user could receive messages from, including if there are unread messages in them
 */
public class UiSender {
	final private String name;
	private Boolean unread;
	final private UserAccount.UserAccountIdentifier userId;
	final private UserAccount account;
	final private AccountManagement.UserRole role;

	/**
	 * Constructor of UiSender
	 * @param name name of chat to be shown to user
	 * @param unread whether the user has unread messages in that chat, may start false and be set later
	 * @param userId  UserId of the User the chat is with otherwise null
	 * @param account  UserAccount of the User the chat is with otherwise null
	 * @param role UserRole of the groupChat otherwise null
	 */
	protected UiSender(String name, Boolean unread, UserAccount.UserAccountIdentifier userId, UserAccount account, AccountManagement.UserRole role) {
		this.name = name;
		this.unread = unread;
		this.userId = userId;
		this.account = account;
		this.role = role;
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
		if(account != null) {
			return "user/" + userId.toString();
		} else if (role != null) {
			return "group/" + role.getRoleName();
		} else {
			return "system";
		}
	}

	/**
	 * @return group of the group chat or null if not a group chat
	 */
	public AccountManagement.UserRole getRole() {
		return role;
	}

	/**
	 * Create UiSender for a UserRole, doesn't set unread status
	 * @param role the UserRole
	 * @return UiSender for the role
	 */
	protected static UiSender fromRole(AccountManagement.UserRole role) {
		return new UiSender("Group:" + role.getRoleName(), false, null, null, role);
	}

	/**
	 * Create UiSender for a UserAccount, doesn't set unread status
	 * @param account the UserAccount
	 * @return UiSender for that account
	 */
	protected static UiSender fromUserAccount(UserAccount account) {
		UserAccount.UserAccountIdentifier userId = account.getId();
		String name = account.getUsername();
		return new UiSender(name, false, userId, account, null);
	}
}
