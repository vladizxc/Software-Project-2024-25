package festivalmanager.festival.messenger;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jetbrains.annotations.NotNull;
import org.salespointframework.useraccount.AuthenticationManagement;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.util.Assert;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * Intercepts Controller calls to add hasUnreadMessages to the model, to mark unread messages in the navbar
 */
public class UnreadNotificationInterceptor implements HandlerInterceptor {
	private final Messenger messenger;
	private final AuthenticationManagement authenticationManagement;

	/**
	 * Constructor of UnreadNotificationInterceptor
	 * @param messenger Messenger Service this uses
	 * @param authenticationManagement salespoint authentication to find the current User to show unread status of
	 */
	public UnreadNotificationInterceptor(Messenger messenger, AuthenticationManagement authenticationManagement) {
		Assert.notNull(messenger, "messenger must not be null");
		Assert.notNull(authenticationManagement, "authentication management must not be null");

		this.messenger = messenger;
		this.authenticationManagement = authenticationManagement;
	}

	/**
	 * method that is called after every controller method to add the model attribute
	 * @param request Http request the client sent
	 * @param response Http response the server will send
	 * @param handler the controller that just handled the request
	 * @param modelAndView the model and view returned by the controller that will be used to render the html
	 */
	@Override
	public void postHandle(@NotNull HttpServletRequest request,
						   @NotNull HttpServletResponse response,
						   @NotNull Object handler,
						   ModelAndView modelAndView) {
		// get logged in user
		UserAccount user = authenticationManagement.getCurrentUser().orElse(null);

		// not a page that a user is accessing, so no hasUnreadMessages
		if(user == null) return;

		if(modelAndView == null) return;

		//if view name starts with redirect don't add to the model, which would be query parameters
		if(modelAndView.getViewName() == null) return;
		if(modelAndView.getViewName().startsWith("redirect:")) return;

		modelAndView.getModel().put("hasUnreadMessages", messenger.hasUnreadMessages(user));
	}
}
