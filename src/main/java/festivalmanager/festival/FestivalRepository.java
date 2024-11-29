package festivalmanager.festival;

import org.jetbrains.annotations.NotNull;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

public interface FestivalRepository extends CrudRepository<Festival, Integer> {
	/**
	 * @return Streamable with all festivals in repository
	 */
	@NotNull
	@Override
	Streamable<Festival> findAll();
}
