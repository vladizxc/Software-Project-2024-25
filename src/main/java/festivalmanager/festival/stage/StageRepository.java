package festivalmanager.festival.stage;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

/**
 * Repository for the objects of the class Stage
 */
public interface StageRepository extends CrudRepository<Stage, Long> {
	@Override
	Streamable<Stage> findAll();
}
