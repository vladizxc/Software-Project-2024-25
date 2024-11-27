package festivalmanager.lineup;

import festivalmanager.artist.ArtistCatalog;
import festivalmanager.artist.ArtistManagement;
import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

@Component
@Order(10)
public class LineupDataInitializer implements DataInitializer {

	private final LineupManagement lineupManagement;

	public LineupDataInitializer(LineupManagement lineupManagement){
		this.lineupManagement = lineupManagement;
	}

	@Override
	@Transactional
	public void initialize(){


		LocalDate date1 = LocalDate.of(2024, 12, 06);
		LocalDate date2 = LocalDate.of(2025, 10, 05);
		Lineup lineup1 = lineupManagement.createLineup(date1, "Lineup1");
		Lineup lineup2 = lineupManagement.createLineup(date2, "Lineup2");

	}

}
