package festivalmanager.festival;

import festivalmanager.festival.accounts.AccountManagement;
import festivalmanager.festival.accounts.FestivalUserAccount;
import festivalmanager.festival.area.Area;
import festivalmanager.location.Location;
import festivalmanager.location.LocationRepository;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.Role;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * adds festivals to the database when Application is run
 */
@Component
@Order(10)
class FestivalDataInitializer implements DataInitializer {
	private final LocationRepository locationRepository;
	private final FestivalManagement festivalManagement;
	private final AccountManagement accountManagement;

	/**
	 * constructor
	 * @param festivalManagement
	 * @param locationRepository
	 * @param accountManagement
	 */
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
		int secureRandomId = LocationRepository.secureRandom.nextInt(1_000_000);
		locationRepository.save(new Location(secureRandomId, "location1", "adress", 5000));
		Long leiterId = accountManagement.findAllFestivalUsers().stream().filter(account -> account.getUserAccount().getRoles().toList().contains(Role.of("FESTIVALLEITER"))).findFirst().orElse(null).getId();
		FestivalUserAccount security = accountManagement.findAllFestivalUsers().stream().filter(account -> account.getUserAccount().getRoles().toList().contains(Role.of("SICHERHEITSPERSONAL"))).findFirst().orElseThrow();
		festivalManagement.resetId();
		Festival festival1 = festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-02-05"),"Festival1",secureRandomId, leiterId, 5.0, 453.0, 4);
		Area area1 = new Area("Area1", Area.AreaType.CATERING, 14, festival1);
		area1.assignUser(security, 12);
		festival1.addArea(area1);
		festivalManagement.updateFestival(festival1);
		secureRandomId = LocationRepository.secureRandom.nextInt(1_000_000);
		locationRepository.save(new Location(secureRandomId, "location2", "adress", 5000));
		Festival festival2 = festivalManagement.newFestival(LocalDate.parse("2020-01-02"), LocalDate.parse("2020-01-08"),"Festival2",secureRandomId, leiterId, 100.0, 200.0, 4);
		Area area2 = new Area("Area1", Area.AreaType.CAMPING, 100, festival2);
		area2.assignUser(security, 5);
		festival2.addArea(area2);
		festival2.setSellable(true);
		festivalManagement.updateFestival(festival2);
		secureRandomId = LocationRepository.secureRandom.nextInt(1_000_000);
		locationRepository.save(new Location(secureRandomId, "location3", "adress", 5000));
		Festival festival3 = festivalManagement.newFestival(LocalDate.parse("2020-03-02"), LocalDate.parse("2020-03-02"),"Festival3",secureRandomId, leiterId, 200.0, 300.0, 4);
		Area area3 = new Area("Area1", Area.AreaType.STAGE, 1, festival3);
		area3.assignUser(security,1);
		FestivalUserAccount planung = accountManagement.findAllFestivalUsers().stream().filter(account -> account.getUserAccount().getRoles().toList().contains(Role.of("PLANUNGSTEAMMITGLIED"))).findFirst().orElseThrow();
		area3.assignUser(planung, 22);
		festival3.addArea(area3);
		festival3.setSellable(true);
		festivalManagement.updateFestival(festival3);
	}
}