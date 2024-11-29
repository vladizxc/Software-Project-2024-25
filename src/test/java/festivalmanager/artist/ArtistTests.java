package festivalmanager.artist;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.LocalDateTime;

@SpringBootTest
@Transactional

public class ArtistTests {

	private Artist artist;
	@Test
	public void testArtist(){

		artist = new Artist("ArtistA", Money.of(5000, "USD"));
		LocalDate datestart = LocalDate.of(2024, 12, 25);
		LocalTime timestart = LocalTime.of(15,30);
		LocalDate dateend = LocalDate.of(2024, 12, 25);
		LocalTime timeend = LocalTime.of(16,30);
		artist.assign(LocalDateTime.of(datestart, timestart), LocalDateTime.of(dateend, timeend));
		Assertions.assertFalse(artist.isAvailable(LocalDateTime.of(datestart, timestart), LocalDateTime.of(dateend, timeend)));

	}

}
