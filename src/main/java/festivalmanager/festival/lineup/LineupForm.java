package festivalmanager.festival.lineup;

import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDate;

public class LineupForm {

	private final LocalDate date;
	private  final String name;

	/**
	 * constructor for the lineupform
	 * @param date
	 * @param name
	 */
	public LineupForm(@NotEmpty LocalDate date,@NotEmpty String name){
		this.date = date;
		this.name = name;
	}

	/**
	 * getter for the name of the lineupform
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * getter for the date of the lineupform
	 * @return the name
	 */
	public LocalDate getDate() {
		return date;
	}
}
