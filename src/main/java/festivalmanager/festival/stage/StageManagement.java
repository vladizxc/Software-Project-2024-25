package festivalmanager.festival.stage;

import festivalmanager.festival.Festival;
import festivalmanager.festival.lineup.Lineup;
import festivalmanager.festival.lineup.LineupEntry;
import festivalmanager.festival.lineup.LineupManagement;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class StageManagement {
	private final StageRepository stageRepository;
	private final LineupManagement lineupManagement;

	/**
	 * constructor for the StageManagement
	 * @param stageRepository
	 * @param lineupManagement
	 */
	public StageManagement(StageRepository stageRepository, LineupManagement lineupManagement) {
		Assert.notNull(stageRepository, "stage repository must not be null");
		this.stageRepository = stageRepository;
		this.lineupManagement = lineupManagement;
	}

	/**
	 * method to find all stages
	 * @return all stages
	 */
	public Streamable<Stage> findAll() {
		return stageRepository.findAll();
	}

	/**
	 * method to create a stage for a specific festival
	 * @param id
	 * @param name
	 * @return
	 */
	public Stage createStage(Long id, String name, Festival festival) {
		Assert.notNull(name, "name must not be null");
		Assert.notNull(festival, "festival must not be null");
		if(id < 0){
			throw new IllegalArgumentException("id must not be negative");
		}
		Stage stage = new Stage(id, name);
		stage.setFestival(festival);
		return stageRepository.save(stage);
	}

	/**
	 * method to remove stage
	 * @param id
	 */
	public void removeStage(Long id) {
		if(id < 0){
			throw new IllegalArgumentException("id must not be negative");
		}
		stageRepository.deleteById(id);
	}

	/**
	 * method to find stage by its id
	 * @param id
	 * @return
	 */
	public Stage findById(Long id) {
		Optional<Stage> optionalStage = stageRepository.findById(id);
		if(optionalStage.get() == null) {
			throw new NullPointerException("stage with id " + id + " not found");
		}
		Stage stage = optionalStage.get();
		return stage;
	}

	/**
	 * method to sava a stage in a repository
	 * @param stage
	 */
	public void save(Stage stage) {
		stageRepository.save(stage);
	}

	/**
	 * Groups all lineups by their associated stages and organizes them by date.
	 * @return map where each key represents a stage and the corresponding value is a nested map.
	 * The nested map has dates as keys and lists of lineup entries as values.
	 */
	public Map<Stage, Map<LocalDate, List<LineupEntry>>> groupLineupsByDate() {
		Map<Stage, Map<LocalDate, List<LineupEntry>>> stageLineupsMap = new HashMap<>();

		Streamable<Stage> stages = findAll();

		for (Stage stage : stages) {
			Map<LocalDate, List<LineupEntry>> dateLineupMap = new HashMap<>();

			List<Lineup> allLineups = lineupManagement.findAll().toList();
			List<LineupEntry> allEntriesForStage = new ArrayList<>();
			for (Lineup lineup : allLineups) {
				lineup.getLineupEntries()
					.stream()
					.filter(lineupEntry -> lineupEntry.getStage().equals(stage))
					.forEach(allEntriesForStage::add);
			}

			for (LineupEntry entry : allEntriesForStage) {
				LocalDate date = entry.getLineup().getDate();
				dateLineupMap.computeIfAbsent(date, k -> new ArrayList<>()).add(entry);
			}

			stageLineupsMap.put(stage, dateLineupMap);
		}

		return stageLineupsMap;
	}

	/**
	 * map between stage IDs and the list of dates associated with those stages.
	 * @return map where each key is a stage ID and the value is
	 * a list of dates associated with that stage.
	 */
	public Map<Long, List<LocalDate>> getStageDates() {
		Map<Long, List<LocalDate>> stageDatesMap = new HashMap<>();
		for (Stage stage : findAll()) {
			Map<LocalDate, List<LineupEntry>> dateLineups = groupLineupsByDate().get(stage);
			if (dateLineups != null) {
				stageDatesMap.put(stage.getId(), new ArrayList<>(dateLineups.keySet()));
			}
		}
		return stageDatesMap;
	}
}
