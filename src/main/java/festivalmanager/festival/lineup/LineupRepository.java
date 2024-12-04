package festivalmanager.festival.lineup;

import org.jetbrains.annotations.NotNull;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

public interface LineupRepository extends CrudRepository<Lineup, Long> {

	/**
	 * @return Streamable with all lineups in repository
	 */
	@NotNull
	@Override
	Streamable<Lineup> findAll();

}
