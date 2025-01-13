package festivalmanager.festival.resources;


import jakarta.validation.constraints.NotNull;
import org.salespointframework.catalog.Catalog;
import org.springframework.data.util.Streamable;

public interface ResourceCatalog extends Catalog<Resource> {
	/**
	 * @return Streamable with all resources
	 */
	@NotNull
	@Override
	Streamable<Resource> findAll();
}
