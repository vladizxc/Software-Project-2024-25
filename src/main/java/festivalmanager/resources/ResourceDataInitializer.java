package festivalmanager.resources;

import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.money.Monetary;
import javax.money.MonetaryAmount;

@Component
@Order(10)
public class ResourceDataInitializer implements DataInitializer {
	private final ResourceManagement resourceManagement;
	public ResourceDataInitializer(ResourceManagement resourceManagement) {
		this.resourceManagement = resourceManagement;
	}
	@Override
	@Transactional
	public void initialize() {
		MonetaryAmount price = Monetary.getDefaultAmountFactory()
			.setCurrency(Monetary.getCurrency("EUR"))
			.setNumber(430)
			.create();
		resourceManagement.newResource("Stage1", "stage", price);
		price = Monetary.getDefaultAmountFactory()
			.setCurrency(Monetary.getCurrency("EUR"))
			.setNumber(80)
			.create();
		resourceManagement.newResource("Toilet1", "toilet", price);
		price = Monetary.getDefaultAmountFactory()
			.setCurrency(Monetary.getCurrency("EUR"))
			.setNumber(80)
			.create();
		resourceManagement.newResource("CrêpeStand", "catering", price);
	}
}
