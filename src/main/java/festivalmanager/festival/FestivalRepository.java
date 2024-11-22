package festivalmanager.festival;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

public interface FestivalRepository extends CrudRepository<Festival, Integer> {
	@Override
	Streamable<Festival> findAll();
}
