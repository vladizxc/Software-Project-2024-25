package festivalmanager.festival.resources;


import jakarta.validation.constraints.NotNull;
import org.salespointframework.catalog.Catalog;
import org.springframework.data.util.Streamable;

/**
 * catalog of all rentable objects
 */
public interface ResourceCatalog extends Catalog<Resource> {
	/**
	 * finds all resources
	 * @return Streamable with all resources
	 */
	@NotNull
	@Override
	Streamable<Resource> findAll();
}
