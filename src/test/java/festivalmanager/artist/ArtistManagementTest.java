package festivalmanager.artist;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

@SpringBootTest
public class ArtistManagementTest {
	@Autowired
	ArtistCatalog artistCatalog;
	@Autowired
	ArtistManagement artistManagement;

	@Test
	public void testcreateArtist() {

		long previousCount = artistCatalog.findAll().stream().count();
		artistManagement.createArtist("ArtistA", Money.of(5000, "USD"));
		artistManagement.createArtist("ArtistB", Money.of(5000, "USD"));
		artistManagement.createArtist("ArtistC", Money.of(5000, "USD"));
		Assertions.assertEquals(previousCount + 3, artistCatalog.findAll().stream().count());

	}



}
