package festivalmanager.artist;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class ArtistManagement {

	private final ArtistCatalog artistCatalog;

	public ArtistManagement(ArtistCatalog artistCatalog){
		this.artistCatalog = artistCatalog;
	}

	public Artist createArtist(String name, Money price){
		Artist artist = new Artist(name, price);
		return artistCatalog.save(artist);
	}

	public void removeArtist(Product.ProductIdentifier id){

		Optional<Artist> optionalArtist = artistCatalog.findById(id);

		if(optionalArtist.get() == null){
			//Fehler o.ä. ausgeben [WORK]
			throw new NullPointerException("No Artist with this ID");
		}
		Artist artist = optionalArtist.get();

		artistCatalog.delete(artist);
	}

	public void changeArtistName(Product.ProductIdentifier id, String name){

		Optional<Artist> optionalArtist = artistCatalog.findById(id);

		if(optionalArtist.get() == null){
			//Fehler o.ä. ausgeben [WORK]
			throw new NullPointerException("No Artist with this ID");
		}

		Artist artist = optionalArtist.get();


		artist.setName(name);
		artistCatalog.save(artist);
	}

	public void changeArtistPrice(Product.ProductIdentifier id, Money price){

		Optional<Artist> optionalArtist = artistCatalog.findById(id);

		if(optionalArtist.get() == null){
			//Fehler o.ä. ausgeben [WORK]
			throw new NullPointerException("No Artist with this ID");
		}

		Artist artist = optionalArtist.get();


		artist.setPrice(price);
		artistCatalog.save(artist);

	}

	public Iterable<Artist> findAll(){
		return artistCatalog.findAll();
	}

}
