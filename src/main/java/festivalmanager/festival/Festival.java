package festivalmanager.festival;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

@Entity
public class Festival {
	@Id
	private Integer id;
	private LocalDate startDate;
	private LocalDate endDate;
	private String name;
	private String mapPath;

	protected Festival() {}
	protected Festival(int id, LocalDate startDate, LocalDate endDate, String name) {
		this.id = id;
		this.startDate = startDate;
		this.endDate = endDate;
		this.name = name;
		this.mapPath = "";
	}

	public String getMapPath() {
		return mapPath;
	}

	public void setMapPath(String mapPath) {
		this.mapPath = mapPath;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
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
	public String getStringOfStartDate() {
		return startDate.toString();
	}
	public String getStringOfEndDate() {
		return endDate.toString();
	}
	public String getName() {
		return name;
	}
	public void deleteMap() {
		try {
			Path path = Paths.get(mapPath);
			if (Files.exists(path)) {
				Files.delete(path);
			}
		} catch (IOException e) {}
	}
}

