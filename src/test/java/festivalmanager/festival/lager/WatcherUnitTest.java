package festivalmanager.festival.lager;

import festivalmanager.accounts.AccountManagement;
import festivalmanager.festival.lager.Watcher;
import festivalmanager.messenger.Messenger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
public class WatcherUnitTest {

	@Autowired
	private Messenger messenger;

	@Autowired
	private AccountManagement accountManagement;

	@Autowired
	private Watcher watcher;

	@Test
	void testWatcherConstructor_messengerIsNull() {
		assertThrows(IllegalArgumentException.class, () -> new Watcher(null, accountManagement));
	}

	@Test
	void testWatcherConstructor_accountManagementIsNull() {
		assertThrows(IllegalArgumentException.class, () -> new Watcher(messenger, null));
	}

}
