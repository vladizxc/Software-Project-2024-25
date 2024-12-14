package festivalmanager.catering;


import org.salespointframework.catalog.Product;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CatalogService {
	private final CateringCatalog cateringCatalog;

	/**
	 * constructor for the CatalogService
	 * @param cateringCatalog cateringCatalog
	 */
	public CatalogService(CateringCatalog cateringCatalog) {
		this.cateringCatalog = cateringCatalog;
	}

	/**
	 * returns all products
	 * @return
	 */
	public Streamable<Food> getAllProducts() {
		return cateringCatalog.findAll();
	}

	public CateringCatalog getCateringCatalog() {
		return cateringCatalog;
	}

	/**
	 * saves a product in the catalog
	 * @param food food
	 */
	public void saveProduct(Food food) {
		cateringCatalog.save(food);
	}
	/**
	 * deletes a product from the catalog
	 * @param food food
	 */
	public void deleteProduct(Food food) {
		cateringCatalog.delete(food);
	}

	/**
	 * returns a product by its id
	 * @param id productIdentifier
	 * @return
	 */
	public Optional<Food> getProduct(Product.ProductIdentifier id) {
		return cateringCatalog.findById(id);
	}
}
