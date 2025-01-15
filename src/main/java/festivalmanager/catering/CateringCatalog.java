package festivalmanager.catering;


import org.salespointframework.catalog.Catalog;

import org.springframework.data.util.Streamable;

/**
 *  a repository for the objects of the class Food
 */

public interface CateringCatalog extends Catalog<Food> {

	Streamable<Food> findByName(String name);

}
