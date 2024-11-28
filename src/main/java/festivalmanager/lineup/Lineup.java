package festivalmanager.lineup;

import festivalmanager.artist.Artist;
import festivalmanager.festival.Festival;
import jakarta.persistence.*;
import org.salespointframework.time.Interval;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Lineup {

	@Id
	@GeneratedValue
	private Long id;

	private String name; //Vielleicht der einfachheit halber -> int -> nummer des lineups
	private LocalDate date;

	/*
	@ElementCollection
	private Map<Artist, Interval> artistLineup = new HashMap<>();
	*/

	@OneToMany(mappedBy = "lineup", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<LineupEntry> lineupEntries = new ArrayList<>();

	@ManyToOne
	@JoinColumn(name = "festival_id", nullable = false)
	private Festival festival;


	protected Lineup(){}

	public Lineup(Festival festival, LocalDate date, String name){
		this.date = date;
		this.name = name;
		this.festival = festival;
	}

	public Long getId(){return this.id;}

	public String getName(){return this.name;}

	public LocalDate getDate(){return this.date;}

	//public Map<Artist, Interval> getArtistLineup(){return this.artistLineup;}

	public List<LineupEntry> getLineupEntries(){return this.lineupEntries;}

	//Artist und Zeit Interval hinzufügen, wenn Artist zeit hat und Interval vom Lineup frei ist und am selben Tag ist
	public void addArtist(Artist artist, LocalDateTime start, LocalDateTime end){
		Interval interval = Interval.from(start).to(end);

		//wenn artist keine zeit hat -> Fehler (doppelt an sich - siehe klasse artist)
		if(!artist.isAvailable(start, end)){throw new IllegalArgumentException("Artist not available during this period.");}

		//wenn es nicht am selben Tag ist -> Fehler
		if(!isSameDay(interval)){throw new IllegalArgumentException("Time Interval excceeds the Lineup Date.");}

		//Wenn intervall schon im Lineup belegt -> Fehler
		if(isAlreadyTaken(interval)){throw new IllegalArgumentException("Time Interval already Taken in Lineup.");}

		//zu der zeit assignen
		artist.assign(start, end);

		//zu Map hinzufügen
		//artistLineup.put(artist, interval);

		//zu Liste hinzufügen
		LineupEntry lineupEntry = new LineupEntry(this, artist, interval);
		lineupEntries.add(lineupEntry);
	}

	public boolean isSameDay(Interval interval){
		LocalDate startDate = interval.getStart().toLocalDate();
		LocalDate endDate = interval.getEnd().toLocalDate();

		return startDate.equals(endDate);
	}

	public boolean isAlreadyTaken(Interval interval){

		/*
		for(Map.Entry<Artist, Interval> entry : artistLineup.entrySet()){
			Interval value = entry.getValue();

			if(value.overlaps(interval)){
				return true;
			}
		}

		return false;

		 */

		for(LineupEntry lineupEntry : lineupEntries){
			Interval value = lineupEntry.getInterval();

			if(value.overlaps(interval)){
				return true;
			}

		}

		return false;
	}

	public void setName(String name){
		this.name = name;
	}
}
