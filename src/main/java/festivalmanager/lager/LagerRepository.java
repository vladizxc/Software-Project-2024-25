package festivalmanager.lager;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.repository.CrudRepository;

public interface LagerRepository extends CrudRepository<Lager, Integer> {

}