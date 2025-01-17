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

	/**
	 * Constructor for InventoryService
	 * @param inventory
	 */
	public InventoryService(UniqueInventory<UniqueInventoryItem> inventory) {
		this.inventory = inventory;
	}

	/**
	 * getter for inventory
	 * @return inventory
	 */
	public UniqueInventory<UniqueInventoryItem> getInventory() {
		return this.inventory;
	}

	/**
	 * method to create and save a new UniqueInventoryItem
	 * @param product
	 * @param quantity
	 */
	public void createNewInventoryItem(Product product, Quantity quantity) {
		UniqueInventoryItem item = new UniqueInventoryItem(product, quantity);
		inventory.save(item);
	}

	/**
	 * method to get an inventory item
	 * @param product
	 * @return item
	 */
	public UniqueInventoryItem getInventoryItem(Product product) {
		return inventory.findByProduct(product).orElse(null);
	}

	/**
	 * method to get all items
	 * @return items
	 */
	public Streamable<UniqueInventoryItem> findAll() {
		return inventory.findAll().filter(uniqueInventoryItem ->
			!(uniqueInventoryItem.getProduct().getCategories().toList().contains("stage")
				|| uniqueInventoryItem.getProduct().getCategories().toList().contains("toilet")
				|| uniqueInventoryItem.getProduct().getCategories().toList().contains("catering")));
	}

	/**
	 * method to get all items with their quantities
	 * @return map <product, quantity>
	 */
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

	/**
	 * method to get a quantity of a specific item
	 * @param item
	 * @return quantity
	 */
	public Quantity getQuantityByItem(UniqueInventoryItem item) {
		return item.getQuantity();
	}

	/**
	 * method to find an item by given product
	 * @param product
	 * @return id of product
	 */
	public Optional<Product.ProductIdentifier> findByProduct(Product product){
		return Optional.of(product.getId());
	}

	/**
	 * method to update quantity of the product in inventory
	 * @param product
	 * @param quantity
	 */
	public void updateProductQuantity(Product product, int quantity) {
		inventory.findByProduct(product).ifPresent(item -> {
			item.increaseQuantity(Quantity.of(quantity));
			inventory.save(item);
		});
	}

	/**
	 * method to remove product from inventory
	 * @param product
	 */
	public void removeProduct(Product product) {
		inventory.findByProduct(product).ifPresent(inventory::delete);
	}
}
