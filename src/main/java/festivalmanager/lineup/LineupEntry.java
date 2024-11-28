package festivalmanager.lineup;

import festivalmanager.artist.Artist;
import festivalmanager.artist.ArtistManagement;
import jakarta.persistence.*;
import org.salespointframework.catalog.Product;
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

	public LineupEntry(Lineup lineup, Artist artist, Interval interval){
		this.artist = artist;
		this.interval = interval;
		this.lineup = lineup;
	}

	public Artist getArtist(){return this.artist;}
	public Interval getInterval(){return this.interval;}

	public Long getId(){return this.id;}

}
