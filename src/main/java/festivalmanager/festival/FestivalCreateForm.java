package festivalmanager.festival;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * form to package data needed for festival creation
 */
public class FestivalCreateForm {
	private final @NotEmpty String name, startDate, endDate;
	private final @NotNull Long festivalLeiter;
	private final @NotNull Integer location;
	private final @NotNull Number leiterWage;

	/**
	 * constructor
	 * @param name
	 * @param startDate
	 * @param endDate
	 * @param festivalLeiter
	 * @param location
	 * @param leiterWage
	 */
	public FestivalCreateForm(String name, String startDate, String endDate, Long festivalLeiter, Integer location, Number leiterWage) {
		this.name = name;
		this.startDate = startDate;
		this.endDate = endDate;
		this.festivalLeiter = festivalLeiter;
		this.location = location;
		this.leiterWage = leiterWage;
	}
	public String getName() {
		return name;
	}
	public String getStartDate() {
		return startDate;
	}
	public String getEndDate() {
		return endDate;
	}
	public Long getFestivalLeiter() {
		return festivalLeiter;
	}
	public Integer getLocation() {
		return location;
	}
	public Number getLeiterWage() {
		return leiterWage;
	}
}
