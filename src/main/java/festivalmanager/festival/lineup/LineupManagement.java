package festivalmanager.festival.lineup;

import festivalmanager.festival.Festival;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@Transactional
public class LineupManagement {

	private final LineupRepository lineupRepository;

	/**
	 * constructor for the lineupmanagement
	 * @param lineupRepository
	 */
	public LineupManagement(LineupRepository lineupRepository){
		this.lineupRepository = lineupRepository;
	}

	/**
	 * creates a lineup and saves it in the repository
	 * @param festival
	 * @param date
	 * @param name
	 * @return the status of the saving of the lineup
	 */
	public Lineup createLineup(Festival festival, LocalDate date, String name){
		Lineup lineup = new Lineup(date, name);
		lineup.setFestival(festival);
		return lineupRepository.save(lineup);
	}

	/**
	 * removing the lineup given by the id
	 * @param id
	 */
	public void removeLineup(Long id){
		Lineup lineup = findById(id);
		lineupRepository.delete(lineup);
	}

	/**
	 * finds all entries in the repo for all lineups
	 * @return an Iterable with every lineup in the repo
	 */
	public Streamable<Lineup> findAll(){
		return lineupRepository.findAll();
	}

	/**
	 * find a lineup by its id
	 * @param id
	 * @return lineup if there are no errors, throws NullPointerException if it doesn't find a lineup
	 */
	public Lineup findById(Long id){

		Optional<Lineup> optionalLineup = lineupRepository.findById(id);

		if(optionalLineup.get() == null){
			//Fehler o.ä. ausgeben [WORK]
			throw new NullPointerException("No Lineup with this ID");
		}
		Lineup lineup = optionalLineup.get();

		return lineup;
	}

	/**
	 * saves a lineup in the repository
	 * @param lineup
	 */
	public void save (Lineup lineup){
		lineupRepository.save(lineup);
	}
}
