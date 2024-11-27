package festivalmanager.messenger;

import org.salespointframework.useraccount.UserAccount;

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

	public Boolean getUnread() {
		return unread;
	}

	public UiSender setUnread(Boolean unread) {
		this.unread = unread;
		return this;
	}

	public String getName() {
		return name;
	}

	public UserAccount.UserAccountIdentifier getUserId() {
		return userId;
	}

	public UserAccount getAccount() {
		return account;
	}

	public String getLink() {
		if(account == null) {
			return "system";
		} else {
			return "user/" + userId.toString();
		}
	}

	public static UiSender fromUserAccount(UserAccount account) {
		UserAccount.UserAccountIdentifier userId = account.getId();
		String name = account.getUsername();
		return new UiSender(name, false, userId, account);
	}
}
