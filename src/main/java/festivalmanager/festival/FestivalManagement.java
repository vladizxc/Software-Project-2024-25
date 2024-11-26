package festivalmanager.festival;

import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class FestivalManagement {
	private final FestivalRepository festivalRepository;
	private Integer nextId;
	public FestivalManagement(FestivalRepository festivalRepository) {
		this.festivalRepository = festivalRepository;
		this.nextId = 0;
	}

	public Festival newFestival(LocalDate startDate, LocalDate endDate, String name) {
		nextId++;
		return festivalRepository.save(new Festival(nextId, startDate, endDate, name));

	}

	public Streamable<Festival> findAll() {
		return festivalRepository.findAll();
	}

	public long count(){
		return festivalRepository.count();
	}

	public void save(Festival festival) {
		festivalRepository.save(festival);
	}

	public Festival findById(Integer id){
		return festivalRepository.findById(id).orElse(null);
	}
}
