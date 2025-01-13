package festivalmanager.festival.resources;

import jakarta.persistence.Entity;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

import javax.money.MonetaryAmount;

@Entity
public class Resource extends Product {
	public Resource(String name, Money price) {
		super(name, price);
	}
	public Resource() {
		super();
	}
	public String getCategory() {
		return this.getCategories().stream().findFirst().orElse(null);
	}
//	public String getStringOfPrice(){
//		return this.getPrice().getNumber().toString();
//	}


}
