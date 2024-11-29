package festivalmanager.festival.lineup;

import festivalmanager.artist.Artist;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import javax.sound.sampled.Line;

public interface LineupRepository extends CrudRepository<Lineup, Long> {

	/**
	 * @return Streamable with all lineups in repository
	 */
	@NotNull
	@Override
	Streamable<Lineup> findAll();

}
