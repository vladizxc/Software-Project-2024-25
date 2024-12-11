package festivalmanager.festival.lineup;

import festivalmanager.artist.Artist;
import festivalmanager.festival.stage.Stage;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import org.salespointframework.time.Interval;

@Entity
public class LineupEntry {

	@Id
	@GeneratedValue
	private Long id;

	private Interval interval;

	@ManyToOne
	@JoinColumn(name = "lineup_id", nullable = false)
	private Lineup lineup;

	@ManyToOne
	@JoinColumn(name = "artist_id", nullable = false)
	private Artist artist;

	@ManyToOne
	@JoinColumn(name = "stage_id", nullable = false)
	private Stage stage;

	protected LineupEntry(){}

	/**
	 * constructor for the lineupentry
	 * @param lineup
	 * @param artist
	 * @param interval
	 * @param stage
	 */
	public LineupEntry(Lineup lineup, Artist artist, Interval interval, Stage stage) {
		this.artist = artist;
		this.interval = interval;
		this.lineup = lineup;
		this.stage = stage;
	}

	/**
	 * getter for the artist
	 * @return the artist in the lineupentry
	 */
	public Artist getArtist(){return this.artist;}

	/**
	 * getter for the interval in the lineupentry
	 * @return the interval of the lineupentry
	 */
	public Interval getInterval(){return this.interval;}

	/**
	 * getter for the id
	 * @return the id of the lineupentry
	 */
	public Long getId(){return this.id;}

	/**
	 * getter for the stage
	 * @return the object of the class Stage
	 */
	public Stage getStage(){return this.stage;}

	/**
	 * getter for the lineup
	 * @return the lineup
	 */
	public Lineup getLineup(){return this.lineup;}
}
