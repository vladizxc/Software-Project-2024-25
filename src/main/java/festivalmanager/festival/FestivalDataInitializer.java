package festivalmanager.festival;

import festivalmanager.accounts.AccountManagement;
import festivalmanager.festival.area.Area;
import festivalmanager.location.Location;
import festivalmanager.location.LocationRepository;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@Order(10)
class FestivalDataInitializer implements DataInitializer {
	private final LocationRepository locationRepository;
	private final FestivalManagement festivalManagement;
	private final AccountManagement accountManagement;

	public FestivalDataInitializer(FestivalManagement festivalManagement, LocationRepository locationRepository, AccountManagement accountManagement) {
		this.festivalManagement = festivalManagement;
		this.locationRepository = locationRepository;
		this.accountManagement = accountManagement;

	}


	/**
	 * adds test festivals to the repository
	 */
	@Override
	@Transactional
	public void initialize() {
		locationRepository.save(new Location(1, "location1", "adress"));
		Long leiterId = accountManagement.findAllFestivalUsers().stream().filter(account -> account.getUserAccount().getRoles().toList().contains(Role.of("FESTIVALLEITER"))).findFirst().orElse(null).getId();

		festivalManagement.resetId();
		Festival festival1 = festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-02-05"),"Festival1",1, leiterId);
		festival1.setSellable(true);
		festival1.addArea(new Area("Area1", Area.AreaType.CATERING, 14, festival1));
		festivalManagement.updateFestival(festival1);
		Festival festival2 = festivalManagement.newFestival(LocalDate.parse("2020-01-02"), LocalDate.parse("2020-01-08"),"Festival2",1, leiterId);
		festival2.setSellable(true);
		festival2.addArea(new Area("Area1", Area.AreaType.CAMPING, 100, festival2));
		festivalManagement.updateFestival(festival2);
		Festival festival3 = festivalManagement.newFestival(LocalDate.parse("2020-03-02"), LocalDate.parse("2020-03-02"),"Festival3",1, leiterId);
		festival3.setSellable(true);
		festival3.addArea(new Area("Area1", Area.AreaType.STAGE, 1, festival3));
		festivalManagement.updateFestival(festival3);
	}
}