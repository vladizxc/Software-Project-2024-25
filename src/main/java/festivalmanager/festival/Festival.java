package festivalmanager.festival;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
public class Festival {
	@Id
	private Integer id;
	private LocalDate startDate;
	private LocalDate endDate;
	private String name;

	protected Festival() {}
	protected Festival(int id, LocalDate startDate, LocalDate endDate, String name) {
		this.id = id;
		this.startDate = startDate;
		this.endDate = endDate;
		this.name = name;
	}
	public int getId() {
		return id;
	}
	public LocalDate getStartDate() {
		return startDate;
	}
	public LocalDate getEndDate() {
		return endDate;
	}
	public String getName() {
		return name;
	}
}

