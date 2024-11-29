package festivalmanager.festival.lineup;

import org.salespointframework.catalog.Product;
import java.time.LocalTime;

public class LineupEntryForm {

	private final LocalTime start, end;

	private final Product.ProductIdentifier artistId;

	/**
	 * constructor for the lineupentryform
	 * @param artistId
	 * @param start
	 * @param end
	 */
	public LineupEntryForm(Product.ProductIdentifier artistId, LocalTime start, LocalTime end){
		this.artistId = artistId;
		this.start = start;
		this.end = end;
	}

	/**
	 * getter for the startdate of the lineupentryform
	 * @return the startdate of the lineupentryform
	 */
	public LocalTime getStart(){return this.start;}

	/**
	 * getter for the enddate of the lineupentryform
	 * @return the enddate of the lineupentryform
	 */
	public LocalTime getEnd(){return this.end;}

	/**
	 * getter for the artistId of the lineupentryform
	 * @return the artistId of the lineupentryform
	 */
	public Product.ProductIdentifier getArtistId(){return this.artistId;}

}
