package festivalmanager.artist;

import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(10)
public class ArtistDataInitializer implements DataInitializer {

	private final ArtistManagement artistManagement;

	public ArtistDataInitializer(ArtistManagement artistManagement){
		this.artistManagement = artistManagement;
	}

	@Override
	@Transactional
	public void initialize(){
		artistManagement.createArtist("Michael Jackson", Money.of(5000, "USD"));
		artistManagement.createArtist("SSIO", Money.of(500, "EUR"));
		artistManagement.createArtist("GehLekTek", Money.of(50, "EUR"));

	}

}
