package festivalmanager.location;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import java.security.SecureRandom;

/**
 * Repository for the objects of the class Location
 */
public interface LocationRepository extends CrudRepository<Location, Integer> {
	@Override
	Streamable<Location> findAll();
	SecureRandom secureRandom = new SecureRandom();

	boolean existsLocationByName(String name);
}
