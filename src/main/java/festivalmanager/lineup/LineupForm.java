package festivalmanager.lineup;

import festivalmanager.artist.Artist;
import org.salespointframework.catalog.Product;

import java.time.LocalTime;

public class LineupForm {

	private final LocalTime start, end;

	private final Product.ProductIdentifier artistId;

	public LineupForm(Product.ProductIdentifier artistId, LocalTime start, LocalTime end){
		this.artistId = artistId;
		this.start = start;
		this.end = end;
	}

	public LocalTime getStart(){return this.start;}
	public LocalTime getEnd(){return this.end;}
	public Product.ProductIdentifier getArtistId(){return this.artistId;}

}
