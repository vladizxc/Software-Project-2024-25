package festivalmanager.festival.lineup;

import festivalmanager.artist.Artist;
import festivalmanager.festival.Festival;
import festivalmanager.festival.stage.Stage;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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

	private String name;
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

	/**
	 * constructor for the lineup with the given parameters
	 * @param date
	 * @param name
	 */
	public Lineup(LocalDate date, String name) {
		this.date = date;
		this.name = name;
	}

	public void setFestival(Festival festival) {
		this.festival = festival;
	}

	public Festival getFestival() {
		return festival;
	}

	/**
	 * getter for the id of a lineup
	 * @return the id
	 */
	public Long getId(){return this.id;}

	/**
	 * getter for the name of a lineup
	 * @return the name
	 */
	public String getName(){return this.name;}

	/**
	 * getter for the date of the lineup
	 * @return the date
	 */
	public LocalDate getDate(){return this.date;}

	//public Map<Artist, Interval> getArtistLineup(){return this.artistLineup;}

	/**
	 * getter for all the entries in the specific lineup
	 * @return a List with all entries for a single lineup
	 */
	public List<LineupEntry> getLineupEntries(){return this.lineupEntries;}

	/**
	 * add an artist to a lineup if he is free in the specific time
	 * @param artist
	 * @param start
	 * @param end
	 */
	public void addArtist(Artist artist, LocalDateTime start, LocalDateTime end, Stage stage){
		Interval interval = Interval.from(start).to(end);

		//if artist doesnt have time -> Error
		//if(!artist.isAvailable(start, end)){throw new IllegalArgumentException("Artist not available during this period.");}

		//if its not the same day -> Error
		if(!isSameDay(interval)){throw new IllegalArgumentException("Time Interval excceeds the Lineup Date.");}

		//if interval is already taken in the lineup -> Error
		//if(isAlreadyTaken(interval)){throw new IllegalArgumentException("Time Interval already Taken in Lineup.");}

		//assign him to the given time
		artist.assign(start, end);

		//add him to the map
		//artistLineup.put(artist, interval);

		//if artist is already scheduled -> Error
		if (isArtistAlreadyScheduled(artist, interval)) {
			throw new IllegalArgumentException("Artist is already scheduled during this period.");
		}

		//only one artist can be during a period on a stage -> Error
		if (isStageOccupied(stage, interval)) {
			throw new IllegalArgumentException("Stage is already occupied during this period.");
		}

		//add him to the list
		LineupEntry lineupEntry = new LineupEntry(this, artist, interval, stage);
		lineupEntries.add(lineupEntry);
	}

	/**
	 * check if its the same day
	 * @param interval
	 * @return the status, if the two days are the same day
	 */
	public boolean isSameDay(Interval interval){
		LocalDate startDate = interval.getStart().toLocalDate();
		LocalDate endDate = interval.getEnd().toLocalDate();

		return startDate.equals(endDate);
	}

	/**
	 * check, if an interval is already taken
	 * @param interval
	 * @return true if the interval is already taken in the lineup, false if not
	 */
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

	/**
	 * checks if artist already scheduled
	 * @param artist
	 * @param interval
	 * @return returns true if yes, returns false if not
	 */
	public boolean isArtistAlreadyScheduled(Artist artist, Interval interval) {
		for (LineupEntry lineupEntry : lineupEntries) {
			if (lineupEntry.getArtist().equals(artist) && lineupEntry.getInterval().overlaps(interval)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * checks if one artist already on the stage during the period
	 * @param stage
	 * @param interval
	 * @return true if yes, false if not
	 */
	public boolean isStageOccupied(Stage stage, Interval interval) {
		for (LineupEntry lineupEntry : lineupEntries) {
			if (lineupEntry.getStage().equals(stage) && lineupEntry.getInterval().overlaps(interval)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * setter for the name of the lineup
	 * @param name
	 */
	public void setName(String name){
		this.name = name;
	}
}
