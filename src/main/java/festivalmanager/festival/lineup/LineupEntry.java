package festivalmanager.festival.lineup;

import festivalmanager.artist.Artist;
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

	protected LineupEntry(){}

	/**
	 * constructor for the lineupentry
	 * @param lineup
	 * @param artist
	 * @param interval
	 */
	public LineupEntry(Lineup lineup, Artist artist, Interval interval){
		this.artist = artist;
		this.interval = interval;
		this.lineup = lineup;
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

}
