package festivalmanager.festival;

import org.salespointframework.core.DataInitializer;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@Order(10)
class FestivalDataInitializer implements DataInitializer {

	private final FestivalManagement festivalManagement;

	public FestivalDataInitializer(FestivalManagement festivalManagement) {
		this.festivalManagement = festivalManagement;
	}


	/**
	 * adds test festivals to the repository
	 */
	@Override
	@Transactional
	public void initialize() {

		festivalManagement.resetId();
		festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-02-05"),"Festival1");
		festivalManagement.newFestival(LocalDate.parse("2020-01-02"), LocalDate.parse("2020-01-08"),"Festival2");
		festivalManagement.newFestival(LocalDate.parse("2020-03-02"), LocalDate.parse("2020-03-02"),"Festival3");
	}
}