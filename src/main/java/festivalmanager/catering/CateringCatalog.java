package festivalmanager.catering;

import jakarta.persistence.Embeddable;
import org.salespointframework.catalog.Catalog;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.Streamable;

/**
 *  a repository for the objects of the class Food
 */

public interface CateringCatalog extends Catalog<Food> {
	static final Sort DEFAULT_SORT = Sort.sort(Food.class).by(Food::getId).descending();

	Streamable<Food> findByName(String name);

	// kann feature für ESSEN/GETRÄNKE SORTIERUNG
}
