package festivalmanager.lineup;

import festivalmanager.artist.Artist;
import festivalmanager.festival.Festival;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@Transactional
public class LineupManagement {

	private final LineupRepository lineupRepository;

	public LineupManagement(LineupRepository lineupRepository){
		this.lineupRepository = lineupRepository;
	}

	public Lineup createLineup(Festival festival, LocalDate date, String name){
		Lineup lineup = new Lineup(festival, date, name);
		return lineupRepository.save(lineup);
	}

	public void removeLineup(Long id){
		Lineup lineup = findById(id);
		lineupRepository.delete(lineup);
	}

	public Iterable<Lineup> findAll(){
		return lineupRepository.findAll();
	}

	public Lineup findById(Long id){

		Optional<Lineup> optionalLineup = lineupRepository.findById(id);

		if(optionalLineup.get() == null){
			//Fehler o.ä. ausgeben [WORK]
			throw new NullPointerException("No Lineup with this ID");
		}
		Lineup lineup = optionalLineup.get();

		return lineup;
	}

	public void save (Lineup lineup){
		lineupRepository.save(lineup);
	}
}
