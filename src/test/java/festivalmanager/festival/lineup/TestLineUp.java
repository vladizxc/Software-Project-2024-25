package festivalmanager.festival.lineup;

import festivalmanager.artist.Artist;
import festivalmanager.festival.Festival;
import festivalmanager.festival.lineup.Lineup;
import festivalmanager.festival.stage.Stage;
import org.salespointframework.time.Interval;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class TestLineUp {
	@Autowired
	private Lineup lineup;
	@Autowired
	private Festival festival;
	@Autowired
	Artist artist;
	@Autowired
	Stage stage;
	@Test
	public void testLineUp() {
		LocalDate date = LocalDate.of(2024, 12, 25);
		festival = new Festival(0, LocalDate.parse("2020-02-02"), LocalDate.parse("2020-02-05"), "Festival1", 1, null, 10.0, 10.0, Money.of(5,"EUR"));
		lineup = new Lineup(date, "lineup1");
		lineup.setFestival(festival);
		Assertions.assertEquals(lineup.getId(), lineup.getId());
		Assertions.assertEquals("lineup1", lineup.getName());
		Assertions.assertEquals(LocalDate.of(2024, 12, 25), lineup.getDate());
		artist = new Artist("ArtistA", Money.of(5000, "USD"));
		LocalDate datestart = LocalDate.of(2024, 12, 25);
		LocalTime timestart = LocalTime.of(15,30);
		LocalDate dateend = LocalDate.of(2024, 12, 25);
		LocalTime timeend = LocalTime.of(16,30);
		lineup.addArtist(artist, LocalDateTime.of(datestart, timestart), LocalDateTime.of(dateend, timeend), stage);
		Assertions.assertEquals(1, lineup.getLineupEntries().size());
		lineup.setName("TestName123");
		Assertions.assertEquals("TestName123", lineup.getName());
		Interval interval = Interval.from(LocalDateTime.of(datestart, timestart)).to(LocalDateTime.of(dateend, timeend));
		Assertions.assertTrue(lineup.isSameDay(interval));
		Assertions.assertTrue(lineup.isAlreadyTaken(interval));
	}

}
