package festivalmanager.festival;

import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;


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
	public Festival newFestival(LocalDate startDate, LocalDate endDate, String name, Integer locationId, UserAccount.UserAccountIdentifier leiterId) {
		nextId++;
		if (startDate.isAfter(endDate)) {
			throw new IllegalArgumentException("start darf nicht nach ende sein");
		}
		return festivalRepository.save(new Festival(nextId, startDate, endDate, name, locationId, leiterId));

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
}
