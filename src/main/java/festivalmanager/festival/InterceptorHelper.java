package festivalmanager.festival;

import festivalmanager.festival.messenger.Messenger;
import festivalmanager.festival.messenger.UnreadNotificationInterceptor;
import org.salespointframework.useraccount.AuthenticationManagement;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;

/**
 * adds the UnreadNotificationInterceptor to the application
 */
@Service
public class InterceptorHelper {
	private final Messenger messenger;
	private final AuthenticationManagement authenticationManagement;

	/**
	 * constructor
	 * @param messenger
	 * @param authenticationManagement
	 */
	public InterceptorHelper(Messenger messenger, AuthenticationManagement authenticationManagement) {
		Assert.notNull(messenger, "messenger must not be null");
		Assert.notNull(authenticationManagement, "authentication management must not be null");

		this.messenger = messenger;
		this.authenticationManagement = authenticationManagement;
	}

	/**
	 * adds interceptors to the InterceptorRegistry
	 * @param registry
	 */
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(new UnreadNotificationInterceptor(messenger, authenticationManagement));
	}
}
