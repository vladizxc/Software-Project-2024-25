package festivalmanager.festival;

import festivalmanager.festival.lager.Lager;
import org.javamoney.moneta.Money;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * Proxy for FestivalRepository
 */
@Service
public class FestivalManagement {
	private final FestivalRepository festivalRepository;
	private Integer nextId;

	protected void resetId(){
		nextId = 0;
	}
	/**
	 * constructor
	 * @param festivalRepository
	 */
	public FestivalManagement(FestivalRepository festivalRepository) {
		this.festivalRepository = festivalRepository;
		this.nextId = 0;
	}

	/**
	 * adds a Festival to the repository
	 * @param startDate
	 * @param endDate
	 * @param name
	 * @return new Festival
	 */
	public Festival newFestival(LocalDate startDate, LocalDate endDate, String name, Integer locationId, Long leiterId, Double dayTicketPrice, Double campTicketPrice, Number leiterWage) throws IllegalArgumentException {
		nextId++;
		if (startDate.isAfter(endDate)) {
			throw new IllegalArgumentException("start darf nicht nach ende sein");
		}
		if (festivalRepository
				.findAll()
				.filter(festival1 -> festival1.getLocationId().equals(locationId))
				.stream()
				.map(festival1 -> {var dates = festival1.getDates();
				dates.retainAll(startDate.datesUntil(endDate).collect(Collectors.toCollection(ArrayList::new)));
				return !dates.isEmpty();})
				.reduce(false, (a, b) -> a || b)
		) {
			throw new IllegalArgumentException("Location zu angegebenem datum schon besetzt");
		}
		if (leiterWage.doubleValue() <= 0.0){
			throw new IllegalArgumentException("Festivalleiter muss bezahlt werden");
		}
		return festivalRepository.save(new Festival(nextId, startDate, endDate, name, locationId, leiterId, dayTicketPrice, campTicketPrice, Money.of(leiterWage, "EUR")));

	}

	/**
	 * @return Streamable off all Festivals
	 */

	public Streamable<Festival> findAll() {
		return festivalRepository.findAll();
	}

	/**
	 * updates a Festival in the repository
	 * @param festival
	 */
	public Festival updateFestival(Festival festival) {
		if (festival.getStartDate().isAfter(festival.getEndDate())) {
			throw new IllegalArgumentException("start darf nicht nach ende sein");
		}
		if (festivalRepository
				.findAll()
				.filter(festival1 -> ! (festival1.getId() == festival.getId()))
				.filter(festival1 -> festival1.getLocationId().equals(festival.getLocationId()))
				.stream()
				.map(festival1 -> {var dates = festival1.getDates();
				dates.retainAll(festival.getStartDate().datesUntil(festival.getEndDate()).collect(Collectors.toCollection(ArrayList::new)));
				return !dates.isEmpty();})
			.reduce(false, (a, b) -> a || b)
		) {
			throw new IllegalArgumentException("Location zu angegebenem datum schon besetzt");
		}
		if (festival.getLeiterWage().getNumber().doubleValue() <= 0.0){
			throw new IllegalArgumentException("Festivalleiter muss bezahlt werden");
		}
		return festivalRepository.save(festival);
	}

	/**
	 * finds a festival by its id
	 * @param id
	 * @return Festival
	 */
	public Festival findById(Integer id){
		return festivalRepository.findById(id).orElse(null);
	}

	/**
	 * @return Streamable off all Festivals that are available for sale
	 */
	public Streamable<Festival> findAllSellable(){
		return festivalRepository.findAll().filter(Festival::getSellable);
	}

	/**
	 * creates a map with every festivalleiter with his festival
	 * @return map with festivalleiter - festival
	 */
	public Map<Long, List<Integer>> mapLeiterToFestivals() {
		List<Festival> festivals = festivalRepository.findAll().toList();

		Map<Long, List<Integer>> leiterFestivalMap = festivals.stream()
			.collect(Collectors.groupingBy(
				Festival::getLeiterId,
				Collectors.mapping(Festival::getId, Collectors.toList())
			));

		return leiterFestivalMap;
	}

	/**
	 * finds lager,which belong to festivalleiter and his festival
	 * @param leiterId
	 * @return list
	 */
	public List<Integer> findLagerIdsByLeiterId(Long leiterId) {
		Map<Long, List<Integer>> leiterFestivalMap = mapLeiterToFestivals();
		return leiterFestivalMap.get(leiterId);
	}

	/**
	 * getter for the capacity of a festival
	 * @param id
	 * @return
	 */
	public long getCapacityOfId(Integer id){
		return festivalRepository.findById(id).get().getCapacity();
	}
}
