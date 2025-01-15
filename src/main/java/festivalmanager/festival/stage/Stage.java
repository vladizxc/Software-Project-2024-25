package festivalmanager.festival.stage;

import com.mysema.commons.lang.Assert;
import festivalmanager.festival.Festival;
import festivalmanager.festival.lineup.LineupEntry;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Stage {
	@Id
	private Long id;
	private String name;

	@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL)
	private List<LineupEntry> lineupEntries = new ArrayList<>();

	@ManyToOne
	@JoinColumn(name = "festival_id", nullable = false)
	private Festival festival;

	protected Stage() {}

	/**
	 * constructor for the stage
	 * @param id
	 * @param name
	 */
	public Stage(Long id, String name) {
		Assert.notNull(name, "name cannot be null");
		if (id <= 0) {
			throw new IllegalArgumentException("id must be greater than zero");
		}
		this.id = id;
		this.name = name;
	}

	/**
	 * setter for festival
	 * @param festival
	 */
	public void setFestival(Festival festival) {
		Assert.notNull(festival, "festival cannot be null");
		this.festival = festival;
	}

	/**
	 * getter for Festival
	 * @return festival of the current stage
	 */
	public Festival getFestival() {
		return festival;
	}

	public List<LineupEntry> getLineupEntries() {
		return lineupEntries;
	}

	public void setLineupEntries(List<LineupEntry> lineupEntries) {
		this.lineupEntries = lineupEntries;
	}

	/**
	 * setter for the id of the stage
	 * @param id
	 */
	public void setId(Long id) {
		if (id <= 0) {
			throw new IllegalArgumentException("id must be greater than zero");
		}
		this.id = id;
	}

	/**
	 * getter for the id of the stage
	 * @return id of the current stage
	 */
	public Long getId() {
		return id;
	}

	/**
	 * getter for the name of the stage
	 * @return name of the current stage
	 */
	public String getName() {
		return name;
	}

	/**
	 * setter for the name of the stage
	 * @param name
	 */
	public void setName(String name) {
		Assert.notNull(name, "name cannot be null");
		this.name = name;
	}
}
