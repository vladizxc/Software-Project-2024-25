package festivalmanager.festival.lineup;

import festivalmanager.artist.Artist;
import festivalmanager.festival.Festival;
import festivalmanager.festival.lineup.Lineup;
import festivalmanager.festival.lineup.LineupEntry;
import festivalmanager.festival.stage.Stage;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.salespointframework.time.Interval;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class TestLineupEntry {
	@Autowired
	Artist artist;
	@Autowired
	Lineup lineup;
	@Autowired
	Interval interval;
	@Autowired
	Festival festival;
	@Autowired
	Stage stage;
	@Test
	public void testLineUpEntry() {
		LocalDate date = LocalDate.of(2024, 12, 25);
		LocalDate datestart = LocalDate.of(2024, 12, 25);
		LocalTime timestart = LocalTime.of(15,30);
		LocalDate dateend = LocalDate.of(2024, 12, 25);
		LocalTime timeend = LocalTime.of(16,30);
		artist = new Artist("ArtistA", Money.of(5000, "USD"));
		festival = new Festival(0, LocalDate.parse("2020-02-02"), LocalDate.parse("2020-02-05"), "Festival1", 1, null, 10.0, 10.0, Money.of(5,"EUR"));
		lineup = new Lineup(date, "lineup1");
		lineup.setFestival(festival);
		Interval interval = Interval.from(LocalDateTime.of(datestart, timestart)).to(LocalDateTime.of(dateend, timeend));
		LineupEntry lineupentry = new LineupEntry(lineup, artist, interval, stage);
		Assertions.assertEquals(artist, lineupentry.getArtist());
		Assertions.assertEquals(interval, lineupentry.getInterval());
		Assertions.assertNull(lineupentry.getId());
	}
}
