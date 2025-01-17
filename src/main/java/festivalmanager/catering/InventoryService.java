package festivalmanager.catering;


import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.salespointframework.catalog.Product;
import org.salespointframework.quantity.Quantity;


import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class InventoryService {

	private final UniqueInventory<UniqueInventoryItem> inventory;

	public InventoryService(UniqueInventory<UniqueInventoryItem> inventory) {
		this.inventory = inventory;
	}

	public UniqueInventory<UniqueInventoryItem> getInventory() {
		return this.inventory;
	}

	public void createNewInventoryItem(Product product, Quantity quantity) {
		UniqueInventoryItem item = new UniqueInventoryItem(product, quantity);
		inventory.save(item);
	}

	public UniqueInventoryItem getInventoryItem(Product product) {
		return inventory.findByProduct(product).orElse(null);
	}
	public Streamable<UniqueInventoryItem> findAll() {
		return inventory.findAll().filter(uniqueInventoryItem ->
			!(uniqueInventoryItem.getProduct().getCategories().toList().contains("stage")
				|| uniqueInventoryItem.getProduct().getCategories().toList().contains("toilet")
				|| uniqueInventoryItem.getProduct().getCategories().toList().contains("catering")));
	}
	public Map<Product, Quantity> getAllProductsWithQuantities() {
		Map<Product, Quantity> productQuantityMap = new HashMap<>();
		inventory.findAll().filter(uniqueInventoryItem ->
			!(uniqueInventoryItem.getProduct().getCategories().toList().contains("stage")
			|| uniqueInventoryItem.getProduct().getCategories().toList().contains("toilet")
			|| uniqueInventoryItem.getProduct().getCategories().toList().contains("catering")))
			.forEach(item -> {
			productQuantityMap.put(item.getProduct(), item.getQuantity());
		});
		return productQuantityMap;
	}

	public Quantity getQuantityByItem(UniqueInventoryItem item) {
		return item.getQuantity();
	}

	public Optional<Product.ProductIdentifier> findByProduct(Product product){
		return Optional.of(product.getId());
	}

	public void updateProductQuantity(Product product, int quantity) {
		inventory.findByProduct(product).ifPresent(item -> {
			item.increaseQuantity(Quantity.of(quantity));
			inventory.save(item);
		});
	}

	public void removeProduct(Product product) {
		inventory.findByProduct(product).ifPresent(inventory::delete);
	}
}
