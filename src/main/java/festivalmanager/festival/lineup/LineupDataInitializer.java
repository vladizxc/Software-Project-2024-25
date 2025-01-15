package festivalmanager.festival.lineup;

import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.location.Location;
import festivalmanager.location.LocationRepository;
import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

@Component
@Order(10)
public class LineupDataInitializer implements DataInitializer {

	private final LocationRepository locationRepository;
	private final LineupManagement lineupManagement;
	private final FestivalManagement festivalManagement;

	/**
	 * constructor for the lineupdatainitializer
	 * @param lineupManagement
	 * @param festivalManagement
	 */
	public LineupDataInitializer(LineupManagement lineupManagement,
								 FestivalManagement festivalManagement,
								 LocationRepository locationRepository) {
		this.lineupManagement = lineupManagement;
		this.festivalManagement = festivalManagement;
		this.locationRepository = locationRepository;
	}

	/**
	 * initialize all lineups into the festivals
	 */

	@Override
	@Transactional
	public void initialize(){

		LocalDate dateEnd = LocalDate.of(2024, 12, 12);
		LocalDate date1 = LocalDate.of(2024, 12, 06);
		LocalDate date2 = LocalDate.of(2025, 10, 05);

		int secureRandomId = LocationRepository.secureRandom.nextInt(1_000_000);
		locationRepository.save(new Location(secureRandomId, "location4", "adress", 6000));
		Festival testfestival = festivalManagement.newFestival(
			date1,
			dateEnd,
			"test",
			secureRandomId,
			Long.valueOf(2),
			10.0,
			10.0,
			4);


		secureRandomId = LocationRepository.secureRandom.nextInt(1_000_000);
		locationRepository.save(new Location(secureRandomId, "location5", "adress", 6000));
		Festival testfestival2 = festivalManagement.newFestival(
			date1,
			dateEnd,
			"test2",
			secureRandomId,
			Long.valueOf(2),
			10.0,
			10.0,
			4);

		Lineup lineup1 = lineupManagement.createLineup(testfestival, date1, "Lineup1");
		Lineup lineup2 = lineupManagement.createLineup(testfestival, date1, "Lineup2");
		Lineup lineup3 = lineupManagement.createLineup(testfestival, date2, "Lineup3");
		Lineup lineup4 = lineupManagement.createLineup(testfestival2, date2, "Lineup4");
		Lineup lineup5 = lineupManagement.createLineup(testfestival2, date2, "Lineup5");

	}

}
