package festivalmanager.catering;

import jakarta.persistence.Entity;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

/**
 * A class for objekts that represents products at catering.
 **/
@Entity
public class Food extends Product {

	private Food(){}

	public Food(String name, Money price) {
		super(name, price);
	}

}