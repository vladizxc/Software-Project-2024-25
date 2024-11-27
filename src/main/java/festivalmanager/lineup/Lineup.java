package festivalmanager.lineup;

import festivalmanager.artist.Artist;
import jakarta.persistence.*;
import org.salespointframework.time.Interval;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Entity
public class Lineup {

	@Id
	@GeneratedValue
	private Long id;

	private String name; //Vielleicht der einfachheit halber -> int -> nummer des lineups
	private LocalDate date;

	@ElementCollection
	private Map<Artist, Interval> artistLineup = new HashMap<>();

	protected Lineup(){}

	public Lineup(LocalDate date, String name){
		this.date = date;
		this.name = name;
	}

	public Long getId(){return this.id;}

	public String getName(){return this.name;}

	public LocalDate getDate(){return this.date;}

	public Map<Artist, Interval> getArtistLineup(){return this.artistLineup;}

	//Artist und Zeit Interval hinzufügen, wenn Artist zeit hat und Interval vom Lineup frei ist und am selben Tag ist
	public void addArtist(Artist artist, LocalDateTime start, LocalDateTime end){
		Interval interval = Interval.from(start).to(end);

		//wenn artist keine zeit hat -> Fehler (doppelt an sich siehe klasse artist)
		if(!artist.isAvailable(start, end)){throw new IllegalArgumentException("Artist not available during this period.");}

		//wenn es nicht am selben Tag ist -> Fehler
		if(!isSameDay(interval)){throw new IllegalArgumentException("Time Interval excceeds the Lineup Date.");}

		//Wenn intervall schon im Lineup belegt -> Fehler
		if(isAlreadyTaken(interval)){throw new IllegalArgumentException("Time Interval already Taken in Lineup.");}

		//zu der zeit assignen
		artist.assign(start, end);
		System.out.println("Artist bookings: " + artist.getBookingPeriods());
		//zu Map hinzufügen
		artistLineup.put(artist, interval);

		System.out.println("LINEUP MTI DER ID: " + this.getId());
		System.out.println("Artistlineup: " + this.getArtistLineup());
	}

	public boolean isSameDay(Interval interval){
		LocalDate startDate = interval.getStart().toLocalDate();
		LocalDate endDate = interval.getEnd().toLocalDate();

		return startDate.equals(endDate);
	}

	public boolean isAlreadyTaken(Interval interval){

		for(Map.Entry<Artist, Interval> entry : artistLineup.entrySet()){
			Interval value = entry.getValue();

			if(value.overlaps(interval)){
				return true;
			}
		}

		return false;
	}
}
