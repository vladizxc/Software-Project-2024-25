package festivalmanager.festival;

import festivalmanager.catering.CateringCatalog;
import festivalmanager.festival.area.Area;
import festivalmanager.lager.Lager;
import jakarta.persistence.*;

import java.util.stream.Collectors;
import festivalmanager.festival.lineup.Lineup;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
public class Festival {
	@Id
	private Integer id;
	private LocalDate startDate;
	private LocalDate endDate;
	private String name;
	private String mapPath;
	private Integer locationId;
	private Double dayTicketPrice;
	private Double campTicketPrice;
	private Boolean Sellable;
	private Long leiterId;
	@OneToMany(mappedBy = "festival", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Area> areaDesignation = new ArrayList<>();

	@OneToMany(mappedBy = "festival", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Lineup> lineups = new ArrayList<>();

	@OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
	private Lager lager;


	/**
	 * no arg constructor for entity
	 */
	protected Festival() {
	}


	/**
	 * constructor for use in FestivalManagement
	 * @param id
	 * @param startDate
	 * @param endDate
	 * @param name
	 */
    public Festival(int id, LocalDate startDate, LocalDate endDate, String name, Integer locationId, Long leiterId) {
		this.id = id;
		this.startDate = startDate;
		this.endDate = endDate;
		this.name = name;
		this.mapPath = "";
		this.locationId = locationId;
		this.leiterId = leiterId;
		this.Sellable = false;
		this.dayTicketPrice = 0.0;
		this.campTicketPrice = 0.0;
		this.lager = new Lager(this.id, this);
	}

	/**
	 * @return path of the map image
	 */
	public String getMapPath() {
		return mapPath;
	}

	public void addArea(Area area) {
		this.areaDesignation.add(area);
	}

	public void removeArea(Area area) {
		this.areaDesignation.remove(area);
	}

	public List<Area> getAreas(){
		return this.areaDesignation;
	}

	public void updateArea(Area newArea) {

	}

	public Lager getLager(){
		return this.lager;
	}


	public Integer getLocationId() {
		return locationId;
	}

	public Long getLeiterId() {
		return leiterId;
	}

	public Boolean getSellable() {
		return Sellable;
	}

	public void setSellable(Boolean sellable) {
		Sellable = sellable;
	}

	/**
	 * @param mapPath
	 */
	public void setMapPath(String mapPath) {
		this.mapPath = mapPath;
	}

	/**
	 * @param endDate
	 */
	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	/**
	 * @param startDate
	 */
	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public void setDayTicketPrice(Double dayTicketPrice) {
		this.dayTicketPrice = dayTicketPrice;
	}

	public void setCampTicketPrice(Double campTicketPrice) {
		this.campTicketPrice = campTicketPrice;
	}

	/**
	 * @return id of the festival in the repository
	 */
	public int getId() {
		return id;
	}

	/**
	 * @return startDate of festival
	 */
	public LocalDate getStartDate() {
		return startDate;
	}

	/**
	 * @return endDate of festival
	 */
	public LocalDate getEndDate() {
		return endDate;
	}

	/**
	 * @return startDate of festival as string
	 */
	public String getStringOfStartDate() {
		return startDate.toString();
	}

	/**
	 * @return endDate of festival as string
	 */
	public String getStringOfEndDate() {
		return endDate.toString();
	}

	/**
	 * @return name of festival
	 */
	public String getName() {
		return name;
	}

	public Double getDayTicketPrice() {
		return dayTicketPrice.doubleValue();
	}

	public Double getCampTicketPrice() {
		return campTicketPrice.doubleValue();
	}

	/**
	 * deletes the file at the mapPath
	 */
	public void deleteMap() {
		try {
			Path path = Paths.get(mapPath);
			if (Files.exists(path)) {
				Files.delete(path);
			}
		} catch (IOException e) {}
	}
	public Area findAreaById(UUID id){
		return areaDesignation
			.stream()
			.filter(area -> area.getId().equals(id))
			.findFirst()
			.orElse(null);
	}

	/**
	 * get the date range of the Festival including start and end Date
	 * @return ArrayList of the Dates
	 */
	public ArrayList<LocalDate> getDates() {
		ArrayList<LocalDate> dates = startDate.datesUntil(endDate).collect(Collectors.toCollection(ArrayList::new));
		dates.add(endDate);
		return dates;
  }
	public void addLineup(Lineup lineup){
		lineups.add(lineup);
	}

	public List<Lineup> getLineups(){return this.lineups;}

	public void removeLineup(Lineup lineup){
		lineups.remove(lineup);
	}
}

