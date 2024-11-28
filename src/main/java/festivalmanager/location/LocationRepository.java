package festivalmanager.location;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

interface LocationRepository extends CrudRepository<Location, Integer> {
	@Override
	Streamable<Location> findAll();
}
