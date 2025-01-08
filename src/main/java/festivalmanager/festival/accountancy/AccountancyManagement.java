package festivalmanager.festival.accountancy;

import festivalmanager.accounts.AccountManagement;
import festivalmanager.accounts.FestivalUserAccount;
import festivalmanager.artist.Artist;
import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.area.Area;
import festivalmanager.festival.area.AssignedResourceAmount;
import festivalmanager.festival.lager.Lager;
import festivalmanager.festival.lineup.Lineup;
import festivalmanager.festival.lineup.LineupEntry;
import festivalmanager.festival.lineup.LineupManagement;
import festivalmanager.festival.ticket.Ticket;
import festivalmanager.festival.ticket.TicketManagement;
import org.salespointframework.time.Interval;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AccountancyManagement {

	private final TicketManagement ticketManagement;
	AccountManagement accountManagement;
	private final FestivalManagement festivalManagement;

	public AccountancyManagement(AccountManagement accountManagement, TicketManagement ticketManagement, FestivalManagement festivalManagement) {
		this.accountManagement = accountManagement;
		this.ticketManagement = ticketManagement;
		this.festivalManagement = festivalManagement;
	}

	/**
	 * Returns all Employees, assignes to the specific festival
	 * @param festival
	 * @return List<FestivalUserAccount> employees
	 */
	public List<FestivalUserAccount> getEmployeesOfFestival(Festival festival){

		List<FestivalUserAccount> employees = new ArrayList<>();

		//add festivalleiter
		employees.add(accountManagement.findById(festival.getLeiterId()).orElse(null));

		//get all areas from the festival
		List<Area> areas = this.getAllAreasOfFestival(festival);

		//go through each area in that festival to get every employee of that festival
		for(Area area : areas){
			List<FestivalUserAccount> assignedEmployees = area.getAssignedUsers();

			//add all employees from that area to the list
			for(FestivalUserAccount user : assignedEmployees){
				employees.add(user);
			}
		}

		return employees;
	}

	/**
	 * Returns the Festival Duration in Days
	 * @param festival
	 * @return Long festivalDurationInDays
	 */
	public Long getFestivalDurationInDays(Festival festival){
		//get fetival duration in days
		LocalDateTime startDate = festival.getStartDate().atStartOfDay();
		LocalDateTime endDate = festival.getEndDate().atStartOfDay();
		Long festivalDurationInDays = Interval.from(startDate).to(endDate).getDuration().toDays() + 1;
		return festivalDurationInDays;
	}

	/**
	 * Returns the total paycheck value for every employee of that festival
	 * @param festival
	 * @return double totalSalary
	 */
	public double getTotalSalariesOfFestival(Festival festival){

		//Salary of all employees
		double totalSalary = 0;

		List<FestivalUserAccount> employees = this.getEmployeesOfFestival(festival);

		for(FestivalUserAccount employee : employees){
			totalSalary += employee.getSalaryPerDayNumber().doubleValue();
		}

		Long festivalDurationInDays = this.getFestivalDurationInDays(festival);

		totalSalary *= festivalDurationInDays;

		return totalSalary;
	}

	/**
	 * Returns a List of all Assigned Resources of a Festival
	 * @param festival
	 * @return List<AssignedResourceAmount> resources
	 */
	public List<AssignedResourceAmount> getResourcesOfFestival(Festival festival){

		List<AssignedResourceAmount> resources = new ArrayList();

		List<Area> areas = this.getAllAreasOfFestival(festival);

		for(Area area : areas){
			List<AssignedResourceAmount> assignedResources = area.getResources();

			for(AssignedResourceAmount resourceAmount : assignedResources){
				resources.add(resourceAmount);
			}
		}

		return resources;

	}

	/**
	 * Returns all Areas of a Festival
	 * @param festival
	 * @return List<Area> areas
	 */
	public List<Area> getAllAreasOfFestival(Festival festival){
		List<Area> areas = festival.getAreas();
		return areas;
	}

	/**
	 * Returns the Total Price of all Resources of a Festival
	 * @param resources
	 * @return double totalPriceResources
	 */
	public double getTotalResourcesPriceOfFestival(List<AssignedResourceAmount> resources){
		double totalPriceResources = 0;

		for(AssignedResourceAmount resourceAmount : resources){
			totalPriceResources += resourceAmount.getAmount() * resourceAmount.getResource().getPrice().getNumber().doubleValue();
		}

		return totalPriceResources;
	}

	/**
	 * Returns all Lineups of a Festival
	 * @param festival
	 * @return List<Lineup> lineups
	 */
	public List<Lineup> getLineupsOfFestival(Festival festival){
		List<Lineup> lineups =  festival.getLineups();
		return lineups;
	}

	/**
	 * Returns all Artists, assigned to the Festival
	 * @param festival
	 * @return Map<Artist, Double> artists
	 */
	public Map<Artist, Double> getAllArtistsOfFestival(Festival festival){

		Map<Artist, Double> artists = new HashMap<>();

		//get all lineups of that festival
		List<Lineup> lineups = this.getLineupsOfFestival(festival);

		//get every artist from every lineup
		for (Lineup lineup : lineups) {

			List<LineupEntry> lineupEntries = lineup.getLineupEntries();

			for (LineupEntry lineupEntry : lineupEntries) {
				Artist artist = lineupEntry.getArtist();

				//get the duration where the artist performed
				int durationInMinutes = lineupEntry.getInterval().getDuration().toHoursPart() * 60;

				durationInMinutes += lineupEntry.getInterval().getDuration().toMinutesPart();

				Double durationInHours = (double) (durationInMinutes) / 60;

				if (artists.containsKey(artist)) {
					Double oldDuration = artists.get(artist);
					artists.replace(artist, durationInHours + oldDuration);
				} else {
					artists.put(artist, durationInHours);
				}

			}

		}

		return artists;
	}

	/**
	 * Returns the total paycheck of all artists of a festival
	 * @param artists
	 * @return double totalArtistPrice
	 */
	public double getTotalArtistPriceOfFestival(Map<Artist, Double> artists){

		double totalArtistPrice = 0;

		for(Artist artist : artists.keySet()){
			totalArtistPrice += artist.getPrice().getNumber().doubleValue() * artists.get(artist);
		}

		return totalArtistPrice;
	}

	/**
	 * calculates the entire profit for both tickettypes and the total profit for the tickets
	 * @param festival
	 * @return a double array with all vars for the profits, which got calculated before
	 */
	public Double[] getTotalTicketProfitOfFestival(Festival festival){

		Streamable<Ticket> tickets = ticketManagement.findAll().filter(ticket -> ticket.getFestivalId() == festival.getId());
		Integer dayTicketCount = 0;
		Integer campTicketCount = 0;
		for (Ticket ticket : tickets) {
			if (ticket.getTicketType() == Ticket.TicketType.DAY_TICKET) {
				dayTicketCount++;
			} else {
				campTicketCount++;
			}
		}
		Double dayTicketProfit = (double )dayTicketCount * festival.getDayTicketPrice();
		Double campTicketProfit = (double )campTicketCount * festival.getCampTicketPrice();

		return new Double[]{dayTicketProfit, campTicketProfit};
	}

	public List<Festival> getFestivalsByLeiterId(){
		Long leiterId = accountManagement.getAuthenticatedUserId();

		List<Integer> allFestivalId = festivalManagement.findLagerIdsByLeiterId(leiterId);

		List<Festival> allFestival = new ArrayList<>();
		for(Integer id : allFestivalId){
			Festival festival = festivalManagement.findById(id);
			allFestival.add(festival);
		}
		return allFestival;
	}

}
