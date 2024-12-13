package festivalmanager.festival.lineup;

import org.salespointframework.catalog.Product;
import java.time.LocalTime;

public class LineupEntryForm {

	private final LocalTime start, end;

	private final Product.ProductIdentifier artistId;

	private final Long stageId;

	/**
	 * constructor for the lineupentryform
	 * @param artistId
	 * @param start
	 * @param end
	 * @param stageId
	 */
	public LineupEntryForm(Product.ProductIdentifier artistId, LocalTime start, LocalTime end, Long stageId) {
		this.artistId = artistId;
		this.start = start;
		this.end = end;
		this.stageId = stageId;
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

	/**
	 * getter for the stageId of the lineupentryform
	 * @return the stageId for the lineupentryform
	 */
	public Long getStageId(){return this.stageId;}
}
