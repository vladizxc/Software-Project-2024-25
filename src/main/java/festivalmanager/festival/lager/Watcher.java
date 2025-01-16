package festivalmanager.festival.lager;

import festivalmanager.festival.accounts.AccountManagement;
import festivalmanager.festival.messenger.Messenger;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import static festivalmanager.festival.accounts.AccountManagement.UserRole.FESTIVALLEITER;
/**
 * part of the Observer Pattern (Concrete Subscriber)
 */
@Component
public class Watcher implements LagerWatcher {

	private final Messenger messenger;
	private final AccountManagement accountManagement;

	/**
	 * constructor for the Watcher with
	 * @param messenger messenger
	 * @param accountManagement accountmanagement
	 */
	public Watcher(Messenger messenger, AccountManagement accountManagement) {
		Assert.notNull(messenger, "Messenger must not be null");
		Assert.notNull(accountManagement, "AccountManagement must not be null");
		this.messenger = messenger;
		this.accountManagement = accountManagement;
	}

	/**
	 * realizes a method of the LagerWatcher-Interface
	 * if some products on lager are below the minimum Level than festival-leiter will be notified via messenger
	 */
	@Override
	public void stockBelowMinimum(){
		accountManagement.findAllFestivalUsers().stream()
			.filter(userAccount -> userAccount.getUserAccount().hasRole(FESTIVALLEITER.toRole()))
			.findFirst()
			.ifPresent(leiter -> {
				messenger.sendSystemMessage("Es gibt Produkte mit niedrigem Lagerbestand. Bitte überprüfen Sie das Lager.", leiter.getUserAccount());
			});
	}
}
