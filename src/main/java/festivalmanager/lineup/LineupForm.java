package festivalmanager.lineup;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;

public class LineupForm {

	private final LocalDate date;
	private  final String name;

	public LineupForm(@NotEmpty LocalDate date,@NotEmpty String name){
		this.date = date;
		this.name = name;
	}

	public String getName() {
		return name;
	}

	public LocalDate getDate() {
		return date;
	}
}
