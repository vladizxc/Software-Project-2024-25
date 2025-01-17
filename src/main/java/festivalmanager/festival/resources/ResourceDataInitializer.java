package festivalmanager.festival.resources;

import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.money.Monetary;

/**
 * Adds Resources when Application is run
 */
@Component
@Order(10)
public class ResourceDataInitializer implements DataInitializer {
	private final ResourceManagement resourceManagement;

	/**
	 * constructor
	 * @param resourceManagement
	 */
	public ResourceDataInitializer(ResourceManagement resourceManagement) {
		this.resourceManagement = resourceManagement;
	}

	/**
	 * adds resources when application is run
	 */
	@Override
	@Transactional
	public void initialize() {
		Money price = Money.of(430, Monetary.getCurrency("EUR"));
		resourceManagement.newResource("Stage1", "stage", price);
		price = Money.of(80, Monetary.getCurrency("EUR"));
		resourceManagement.newResource("Toilet1", "toilet", price);
		price = Money.of(80, Monetary.getCurrency("EUR"));
		resourceManagement.newResource("CrêpeStand", "catering", price);
	}
}
