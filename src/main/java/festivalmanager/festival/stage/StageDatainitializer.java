package festivalmanager.festival.stage;

import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalRepository;
import org.salespointframework.core.DataInitializer;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
@Component
public class StageDatainitializer implements DataInitializer {
	private final StageRepository stageRepository;
	private final FestivalRepository festivalRepository;

	public StageDatainitializer(StageRepository stageRepository, FestivalRepository festivalRepository) {
		Assert.notNull(stageRepository, "StageRepository must not be null");
		Assert.notNull(festivalRepository, "FestivalRepository must not be null");
		this.stageRepository = stageRepository;
		this.festivalRepository = festivalRepository;
	}

	@Override
	public void initialize() {
		Festival festival = festivalRepository.findAll().stream().findFirst().orElse(null);
		Stage stage1 = new Stage(Long.valueOf(1), "Bühne 1");
		Stage stage2 = new Stage(Long.valueOf(2), "Bühne 2");
		stage1.setFestival(festival);
		stage2.setFestival(festival);
		stageRepository.save(stage1);
		stageRepository.save(stage2);
	}
}
