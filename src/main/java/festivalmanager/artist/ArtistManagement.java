package festivalmanager.artist;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import java.util.stream.Stream;

@Service
@Transactional
public class ArtistManagement {

	private final ArtistCatalog artistCatalog;

	/**
	 * constructor of the ArtistManagement
	 * @param artistCatalog
	 */
	public ArtistManagement(ArtistCatalog artistCatalog){
		this.artistCatalog = artistCatalog;
	}

	/**
	 * creates an Artist with the given parameters
	 * @param name
	 * @param price
	 * @return the status of the saved new artist in the artistcatalog
	 */
	public Artist createArtist(String name, Money price){
		Artist artist = new Artist(name, price);
		return artistCatalog.save(artist);
	}

	/**
	 * removes an artist by his id
	 * @param id
	 */
	public void removeArtist(Product.ProductIdentifier id){

		Artist artist = findById(id);

		artistCatalog.delete(artist);
	}

	/**
	 * changes the name of the artist
	 * @param id
	 * @param name
	 */
	public void changeArtistName(Product.ProductIdentifier id, String name){

		Artist artist = findById(id);
		artist.setName(name);
		artistCatalog.save(artist);
	}

	/**
	 * changes the price of the artist
	 * @param id
	 * @param price
	 */
	public void changeArtistPrice(Product.ProductIdentifier id, Money price){

		Artist artist = findById(id);
		artist.setPrice(price);
		artistCatalog.save(artist);

	}

	/**
	 * searches the whole catalog for all elements
	 * @return an Iterable with every artist in the catalog
	 */
	public Streamable<Artist> findAll(){
		return artistCatalog.findAll();
	}

	/**
	 * getter for the artistCatalog
	 * @return the artistCatalog
	 */
	public ArtistCatalog getArtistCatalog(){return this.artistCatalog;}

	/**
	 * finds an artist by the given id
	 * @param id
	 * @return the artist if he exists or throws a NullPointerException
	 */
	public Artist findById(Product.ProductIdentifier id){
		Optional<Artist> optionalArtist = artistCatalog.findById(id);

		if(optionalArtist.get() == null){
			//Fehler o.ä. ausgeben [WORK]
			throw new NullPointerException("No Artist with this ID");
		}
		Artist artist = optionalArtist.get();

		return artist;
	}

}
