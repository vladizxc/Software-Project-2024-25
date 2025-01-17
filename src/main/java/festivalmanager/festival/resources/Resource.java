package festivalmanager.festival.resources;

import jakarta.persistence.Entity;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;


/**
 * Represents rentable Objects that can be assigned to festival areas
 */
@Entity
public class Resource extends Product {
	/**
	 * constructor for resource
	 * @param name name of the resource
	 * @param price price of the resource
	 */
	public Resource(String name, Money price) {
		super(name, price);
	}

	/**
	 * empty constructor for reflection
	 */
	public Resource() {
		super();
	}

	/**
	 * gets the category of a resource
	 * @return Category of the resource
	 */
	public String getCategory() {
		return this.getCategories().stream().findFirst().orElse(null);
	}
}
