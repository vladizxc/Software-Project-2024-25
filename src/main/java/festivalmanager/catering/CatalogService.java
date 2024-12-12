package festivalmanager.catering;


import org.salespointframework.catalog.Product;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CatalogService {
	private final CateringCatalog cateringCatalog;


	public CatalogService(CateringCatalog cateringCatalog) {
		this.cateringCatalog = cateringCatalog;
	}

	public Streamable<Food> getAllProducts() {
		return cateringCatalog.findAll();
	}

	public void saveProduct(Food food) {
		cateringCatalog.save(food);
	}

	public void deleteProduct(Food food) {
		cateringCatalog.delete(food);
	}

	public Optional<Food> getProduct(Product.ProductIdentifier id) {
		return cateringCatalog.findById(id);
	}
}
