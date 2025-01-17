package festivalmanager.festival;

import festivalmanager.festival.accounts.FestivalUserAccount;
import festivalmanager.festival.area.Area;
import festivalmanager.festival.area.WageEntry;
import festivalmanager.festival.lager.Lager;

import java.util.stream.Collectors;
import festivalmanager.festival.lineup.Lineup;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import org.javamoney.moneta.Money;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * class representing a festival
 */
@Entity
public class Festival {
	@Id
	private Integer id;
	private LocalDate startDate;
	private LocalDate endDate;
	private String name;
	private Money leiterWage;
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
    public Festival(int id, LocalDate startDate, LocalDate endDate, String name, Integer locationId, Long leiterId, Double dayTicketPrice, Double campTicketPrice, Money leiterWage) {
		this.id = id;
		this.startDate = startDate;
		this.endDate = endDate;
		this.name = name;
		this.mapPath = "";
		this.locationId = locationId;
		this.leiterId = leiterId;
		this.Sellable = false;
		this.dayTicketPrice = dayTicketPrice;
		this.campTicketPrice = campTicketPrice;
		this.lager = new Lager(this.id, this);
		this.leiterWage = leiterWage;
	}

	/**
	 * @return path of the map image
	 */
	public String getMapPath() {
		return mapPath;
	}

	/**
	 * add an area to the festival
	 * @param area
	 */
	public void addArea(Area area) {
		this.areaDesignation.add(area);
	}

	/**
	 * remove an area from the festival
	 * @param area
	 */
	public void removeArea(Area area) {
		area.getAssignedUsers()
			.stream()
			.toList()
			.stream()
			.map(FestivalUserAccount::getId)
			.forEach(area::unassignUser);
		this.areaDesignation.remove(area);
	}

	public Money getMoneyById(Long userId){
		return Money.of(
			this.areaDesignation.stream()
				.map(area -> area.getWagemap().stream()
					.filter(WageEntry -> WageEntry.getUserId().equals(userId))
					.map(WageEntry::getWage)
					.map(Money::getNumber)
					.map(Number::doubleValue)
					.reduce(0.0, Double::sum)
				)
				.reduce(0.0, Double::sum)
			,"EUR"
		);
	}

	public List<Area> getAreas(){
		return this.areaDesignation;
	}


	public Lager getLager(){
		return this.lager;
	}

	public Money getLeiterWage() {
		return leiterWage;
	}

	public void setLeiterWage(Money leiterWage) {
		this.leiterWage = leiterWage;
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
		if (sellable &&
			!this.areaDesignation
				.stream()
				.map(area -> area.countSecurity()*100 >= area.getCapacity())
				.reduce(true, Boolean::logicalAnd)
		) {
			throw new IllegalArgumentException("nicht genug Sicherheitspersonal");
		}
		if (dayTicketPrice <= 0.0 && campTicketPrice <= 0.0) {throw new IllegalArgumentException("Ticketpreis noch nicht festgelegt");}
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

	/**
	 * returns an area wirh the given id
	 * @param id
	 * @return area or null
	 */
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

	/**
	 * adds a lineup to the festival
	 * @param lineup to be added
	 */
	public void addLineup(Lineup lineup){
		lineups.add(lineup);
	}

	public List<Lineup> getLineups(){return this.lineups;}

	/**
	 * removes a lineup
	 * @param lineup
	 */
	public void removeLineup(Lineup lineup){
		lineups.remove(lineup);
	}

	public long getCapacity(){
		return areaDesignation.stream().mapToLong(Area::getCapacity).sum();
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setLocation(Integer location) {
		this.locationId = location;
	}

	public void setLeiter(Long festivalLeiter) {
		this.leiterId = festivalLeiter;
	}
}

