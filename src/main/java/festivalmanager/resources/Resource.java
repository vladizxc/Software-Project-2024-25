package festivalmanager.resources;

import jakarta.persistence.Entity;
import org.salespointframework.catalog.Product;

import javax.money.MonetaryAmount;

@Entity
public class Resource extends Product {
	private long quantity;

	public void setQuantity(long quantity) {
		this.quantity = quantity;
	}

	public long getQuantity(){
		return quantity;
	}
	public Resource(String name, MonetaryAmount price) {
		super(name, price);
	}
	public Resource() {
		super();
	}
	public String getCategory() {
		return this.getCategories().stream().findFirst().orElse(null);
	}
	public String getStringOfPrice(){
		return this.getPrice().toString();
	}


}
