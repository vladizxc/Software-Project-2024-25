package festivalmanager.artist;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ArtistFormTest {
	private Artist artist;
	@Test
	public void testArtistForm(){
		artist = new Artist("ArtistA", Money.of(5000, "USD"));
		Assertions.assertEquals("ArtistA", artist.getName());
		Assertions.assertEquals(Money.of(5000, "USD"), artist.getPrice());
	}
}
