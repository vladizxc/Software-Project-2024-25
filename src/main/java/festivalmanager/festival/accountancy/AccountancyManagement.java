package festivalmanager.festival.accountancy;

import festivalmanager.festival.accounts.AccountManagement;
import festivalmanager.festival.accounts.FestivalUserAccount;
import festivalmanager.artist.Artist;
import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.area.Area;
import festivalmanager.festival.area.AssignedResourceAmount;
import festivalmanager.festival.lager.Lager;
import festivalmanager.festival.lager.LagerManagement;
import festivalmanager.festival.lager.LagerManagement;
import festivalmanager.festival.lineup.Lineup;
import festivalmanager.festival.lineup.LineupEntry;
import festivalmanager.festival.lineup.LineupManagement;
import festivalmanager.festival.ticket.Ticket;
import festivalmanager.festival.ticket.TicketManagement;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.time.Interval;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.money.MonetaryAmount;
import java.math.BigDecimal;
import java.math.RoundingMode;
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
	private final LagerManagement lagerManagement;

	public AccountancyManagement(AccountManagement accountManagement,
								 TicketManagement ticketManagement,
								 FestivalManagement festivalManagement,
								 LagerManagement lagerManagement) {
		this.accountManagement = accountManagement;
		this.ticketManagement = ticketManagement;
		this.festivalManagement = festivalManagement;
		this.lagerManagement = lagerManagement;
	}

	/**
	 * Returns all Employees, assignes to the specific festival
	 *
	 * @param festival
	 * @return List<FestivalUserAccount> employees
	 */
	public List<FestivalUserAccount> getEmployeesOfFestival(Festival festival) {
		List<FestivalUserAccount> employees = new ArrayList<>();

		//get all areas from the festival
		List<Area> areas = this.getAllAreasOfFestival(festival);

		//go through each area in that festival to get every employee of that festival
		for (Area area : areas) {
			List<FestivalUserAccount> assignedEmployees = area.getAssignedUsers();

			//add all employees from that area to the list
			for (FestivalUserAccount user : assignedEmployees) {
				employees.add(user);
			}
		}

		return employees;
	}

	public AccountManagement getAccountManagement() {
		return accountManagement;
	}

	/**
	 * Returns the Festival Duration in Days
	 *
	 * @param festival
	 * @return Long festivalDurationInDays
	 */
	public Long getFestivalDurationInDays(Festival festival) {
		//get fetival duration in days
		LocalDateTime startDate = festival.getStartDate().atStartOfDay();
		LocalDateTime endDate = festival.getEndDate().atStartOfDay();
		Long festivalDurationInDays = Interval.from(startDate).to(endDate).getDuration().toDays() + 1;
		return festivalDurationInDays;
	}

	/**
	 * Returns the total paycheck value for every employee of that festival
	 *
	 * @param festival
	 * @return double totalSalary
	 */
	public double getTotalSalariesOfFestival(Festival festival) {
		return
			(
				festival.getAreas().stream()
					.map(area -> area.getWagemap().stream()
						.map(wageEntry -> wageEntry.getWage().getNumber().doubleValue())
						.reduce(0.0, Double::sum)
					).reduce(0.0, Double::sum)
				+ festival.getLeiterWage().getNumber().doubleValue()
			)
			* this.getFestivalDurationInDays(festival);
	}
	/**
	 * Returns a List of all Assigned Resources of a Festival
	 *
	 * @param festival
	 * @return List<AssignedResourceAmount> resources
	 */
	public List<AssignedResourceAmount> getResourcesOfFestival(Festival festival) {

		List<AssignedResourceAmount> resources = new ArrayList();

		List<Area> areas = this.getAllAreasOfFestival(festival);

		for (Area area : areas) {
			List<AssignedResourceAmount> assignedResources = area.getResources();

			for (AssignedResourceAmount resourceAmount : assignedResources) {
				resources.add(resourceAmount);
			}
		}

		return resources;

	}

	/**
	 * Returns all Areas of a Festival
	 *
	 * @param festival
	 * @return List<Area> areas
	 */
	public List<Area> getAllAreasOfFestival(Festival festival) {
		List<Area> areas = festival.getAreas();
		return areas;
	}

	/**
	 * Returns the Total Price of all Resources of a Festival
	 *
	 * @param resources
	 * @return double totalPriceResources
	 */
	public double getTotalResourcesPriceOfFestival(List<AssignedResourceAmount> resources) {
		double totalPriceResources = 0;

		for (AssignedResourceAmount resourceAmount : resources) {
			totalPriceResources += resourceAmount.getAmount() * resourceAmount.getResource().getPrice().getNumber().doubleValue();
		}

		return totalPriceResources;
	}

	/**
	 * Returns all Lineups of a Festival
	 *
	 * @param festival
	 * @return List<Lineup> lineups
	 */
	public List<Lineup> getLineupsOfFestival(Festival festival) {
		List<Lineup> lineups = festival.getLineups();
		return lineups;
	}

	/**
	 * Returns all Artists, assigned to the Festival
	 *
	 * @param festival
	 * @return Map<Artist, Double> artists
	 */
	public Map<Artist, Double> getAllArtistsOfFestival(Festival festival) {
		//time has to be rounded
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
	 *
	 * @param artists
	 * @return double totalArtistPrice
	 */
	public double getTotalArtistPriceOfFestival(Map<Artist, Double> artists) {

		double totalArtistPrice = 0;

		for (Artist artist : artists.keySet()) {
			totalArtistPrice += artist.getPrice().getNumber().doubleValue() * artists.get(artist);
		}

		return totalArtistPrice;
	}

	/**
	 * calculates the entire profit for both tickettypes and the total profit for the tickets
	 *
	 * @param festival
	 * @return a double array with all vars for the profits, which got calculated before
	 */
	public Double[] getTotalTicketProfitOfFestival(Festival festival) {

		Streamable<Ticket> tickets = ticketManagement.findAll().filter(ticket -> ticket.getFestivalId() == festival.getId());

		Double dayTicketProfit = tickets.filter(ticket -> ticket.getTicketType().equals(Ticket.TicketType.DAY_TICKET))
			.map(Ticket::getBoughtPrice)
			.stream().reduce(0., Double::sum);
		Double campTicketProfit = tickets.filter(ticket -> ticket.getTicketType().equals(Ticket.TicketType.CAMPING_TICKET))
			.map(Ticket::getBoughtPrice)
			.stream().reduce(0., Double::sum);

		return new Double[]{dayTicketProfit, campTicketProfit};
	}

	/**
	 * a method to search all festivals to which the leiter was assigned
	 * @return List with festivals
	 */
	public List<Festival> getFestivalsByLeiterId() {
		Long leiterId = accountManagement.getAuthenticatedUserId();

		List<Integer> allFestivalId = festivalManagement.findLagerIdsByLeiterId(leiterId);

		List<Festival> allFestival = new ArrayList<>();
		for (Integer id : allFestivalId) {
			Festival festival = festivalManagement.findById(id);
			allFestival.add(festival);
		}
		return allFestival;
	}

	/**
	 * a method to get all names of employees of the festival
	 * @param festival
	 * @return List with names
	 */
	public List<String> getEmployeeNamesOfFestival(Festival festival) {
		List<FestivalUserAccount> employees = getEmployeesOfFestival(festival);
		List<String> employeeNames = new ArrayList<>();
		for (FestivalUserAccount employee : employees) {
			String name = employee.getUserAccount().getUsername();
			employeeNames.add(name);
		}
		employeeNames.add(accountManagement.findById(festival.getLeiterId()).orElse(null).getUserAccount().getUsername());
		return employeeNames;
	}

	/**
	 * a method to get all salaries per day of the employees of the festival
	 * @param festival
	 * @return List with day-salaries
	 */
	public List<Double> employeesSalaries(Festival festival) {
		List<Double> salaries = new ArrayList<>();
		for (FestivalUserAccount employye : this.getEmployeesOfFestival(festival)) {
			salaries.add(festival.getMoneyById(employye.getId()).getNumber().doubleValue());
		}
		salaries.add(festival.getLeiterWage().getNumber().doubleValue());
		return salaries;
	}

	/**
	 * a method to get all salaries of the employees per festival
	 * @param festival
	 * @return List with festival-salaries
	 */
	public List<Double> employeesFestivalSalaries(Festival festival) {
		List<Double> festivalSalaries = new ArrayList<>();
		Long festivalDuration = this.getFestivalDurationInDays(festival);
		for (FestivalUserAccount employee : this.getEmployeesOfFestival(festival)) {
			festivalSalaries.add(festival.getMoneyById(employee.getId()).getNumber().doubleValue() * festivalDuration);
		}
		festivalSalaries.add(festival.getLeiterWage().getNumber().doubleValue() * festivalDuration);
		return festivalSalaries;
	}

	/**
	 * a method to get names of the resources of the festival
	 * @param festival
	 * @return List with names
	 */
	public List<String> resourcesNames(Festival festival) {
		List<String> resourceNames = new ArrayList<>();
		for (AssignedResourceAmount resource : this.getResourcesOfFestival(festival)) {
			resourceNames.add(resource.getResource().getName());
		}
		return resourceNames;
	}

	/**
	 * a method to get price/resource of the festival
	 * @param festival
	 * @return list with prices
	 */
	public List<Double> resourcesCosts(Festival festival) {
		List<Double> resourcesCosts = new ArrayList<>();
		for (AssignedResourceAmount resource : this.getResourcesOfFestival(festival)) {
			resourcesCosts.add(resource.getResource().getPrice().getNumber().doubleValue());
		}
		return resourcesCosts;
	}

	/**
	 * a method to get prices/resources of the festival
	 * @param festival
	 * @return list with prices
	 */
	public List<Double> resourcesFestivalCosts(Festival festival) {
		List<Double> resourcesCostsOfFestival = new ArrayList<>();
		for (AssignedResourceAmount resource : this.getResourcesOfFestival(festival)) {
			Double resourceCost = resource.getResource().getPrice().getNumber().doubleValue() * resource.getAmount().doubleValue();
			resourcesCostsOfFestival.add(resourceCost);
		}
		return resourcesCostsOfFestival;
	}

	/**
	 * a method to get names of artists of the festival
	 * @param festival
	 * @return list with names
	 */
	public List<String> artistsNames(Festival festival) {
		List<String> artistNames = new ArrayList<>();
		for (Artist artist : getAllArtistsOfFestival(festival).keySet()) {
			artistNames.add(artist.getName());
		}
		return artistNames;
	}

	/**
	 * a method to get price/artist of the festival
	 * @param festival
	 * @return list with prices
	 */
	public List<Double> artistsCosts(Festival festival) {
		List<Double> artistsCosts = new ArrayList<>();
		for (Artist artist : getAllArtistsOfFestival(festival).keySet()) {
			Double artistCost = artist.getPrice().getNumber().doubleValue();
			artistsCosts.add(artistCost);
		}
		return artistsCosts;
	}

	/**
	 * a method to get prices/artists of the festival
	 * @param festival
	 * @return list with prices
	 */
	public List<Double> artistsFestivalCosts(Festival festival) {
		List<Double> artistsCostsOfFestival = new ArrayList<>();
		for (Artist artist : getAllArtistsOfFestival(festival).keySet()) {
			Double artistCost = getAllArtistsOfFestival(festival).get(artist);
			//should be rounded but doesnt work
			BigDecimal bd = new BigDecimal(artistCost).setScale(2, RoundingMode.HALF_UP);
			double roundedCost = bd.doubleValue();
			artistsCostsOfFestival.add(roundedCost);
		}
		return artistsCostsOfFestival;
	}

	/**
	 * a method to get all products with the amount that were sold
	 * @param festival
	 * @return a map with products-quantity
	 */
	public Map<Product, Integer> allSoldProducts(Festival festival) {
		Lager lager = festival.getLager();
		return lager.getSoldProducts();
	}

	/**
	 * a method to get all names of the sold products
	 * @param festival
	 * @return list with names
	 */
	public List<String> allProductsNames(Festival festival) {
		List<String> productNames = new ArrayList<>();
		for (Product product : this.allSoldProducts(festival).keySet()) {
			productNames.add(product.getName());
		}
		return productNames;
	}

	/**
	 * a method to get price/sold product of the festival
	 * @param festival
	 * @return list with prices
	 */
	public List<Double> productPrices(Festival festival) {
		List<Double> productCosts = new ArrayList<>();
		for (Product product : this.allSoldProducts(festival).keySet()) {
			Double productCost = product.getPrice().getNumber().doubleValue();
			productCosts.add(productCost);
		}
		return productCosts;
	}

	/**
	 * a method to get prices/sold products of the festival
	 * @param festival
	 * @return list with prices
	 */
	public List<Double> productsCosts(Festival festival) {
		List<Double> productsCosts = new ArrayList<>();
		for (Product product : this.allSoldProducts(festival).keySet()) {
			int amount = this.allSoldProducts(festival).get(product);
			double price = product.getPrice().getNumber().doubleValue();
			productsCosts.add(amount * price);
		}
		return productsCosts;
	}

	/**
	 * a method to get all products with amount that were bought
	 * @param festival
	 * @return map with product-quantity
	 */
	public Map<Product, Integer> allBoughtProducts(Festival festival) {
		Lager lager = festival.getLager();
		return lager.getBoughtProducts();
	}

	/**
	 * a method to get all names of the bought products of the festival
	 * @param festival
	 * @return list with names
	 */
	public List<String> allBoughtProductsNames(Festival festival) {
		List<String> productNames = new ArrayList<>();
		for (Product product : this.allBoughtProducts(festival).keySet()) {
			productNames.add(product.getName());
		}
		return productNames;
	}

	/**
	 * a method to get price/bought product of the festival
	 * @param festival
	 * @return list with prices
	 */
	public List<Double> boughtProductPrices(Festival festival) {
		List<Double> productPrices = new ArrayList<>();
		Lager lager = festival.getLager();
		for (Product product : this.allBoughtProducts(festival).keySet()) {
			double price = lager.getPrice(product).getNumber().doubleValue();
			productPrices.add(price);
		}
		return productPrices;
	}

	/**
	 * a method to get prices/bought products of the festival
	 * @param festival
	 * @return list with prices
	 */
	public List<Double> boughtProductsCosts(Festival festival) {
		List<Double> productsCosts = new ArrayList<>();
		Lager lager = festival.getLager();
		for (Product product : this.allBoughtProducts(festival).keySet()) {
			int amount = this.allBoughtProducts(festival).get(product);
			double price = lager.getPrice(product).getNumber().doubleValue();
			productsCosts.add(amount * price);
		}
		return productsCosts;
	}
}


