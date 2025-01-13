package festivalmanager.resources;

import org.javamoney.moneta.Money;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.money.MonetaryAmount;

@Service
@Transactional
public class ResourceManagement {
	private final ResourceCatalog resourceCatalog;
	private final UniqueInventory<UniqueInventoryItem> inventory;

	/**
	 * constructor
	 * @param resourceCatalog
	 * @param inventory
	 */
	public ResourceManagement(ResourceCatalog resourceCatalog, UniqueInventory<UniqueInventoryItem> inventory) {
		this.resourceCatalog = resourceCatalog;
		this.inventory = inventory;
	}

	/**
	 * exposes findAll from catalog
	 * @return Streamble with all resources
	 */
	public Streamable<Resource> findAll(){
		return resourceCatalog.findAll();
	}

	/**
	 * returns a resource with the correct Productidentifier
	 * @param id
	 * @return Resource
	 */
	public Resource findById(Resource.ProductIdentifier id){
		return resourceCatalog.findById(id).orElse(null);
	}

	/**
	 * creates a new Resource in the Repository
	 * @param name
	 * @param category
	 * @param price
	 * @return Resource
	 */
	public Resource newResource(String name, String category, Money price){
  if (resourceCatalog
			.findAll()
			.map(resource1 -> resource1.getName().equals(name))
			.stream().reduce(false, (a, b) -> a || b)
		) {
			throw new IllegalArgumentException("name muss einzigartig sein");
		}

		Resource resource = new Resource(name, price);
		resource.addCategory(category);
		System.out.println(resource.getId());
		inventory.save(new UniqueInventoryItem(resourceCatalog.save(resource), Quantity.of(0)));
		return resource;
	}

	/**
	 * deletes a Resource from the repository
	 * @param resource
	 */
	public void deleteResource(Resource resource){
		inventory.delete(inventory.findByProductIdentifier(resource.getId()).orElse(null));
		resourceCatalog.delete(resource);
	}

	/**
	 * returns the quantity of the resource with the given id
	 * @param id
	 * @return Quantity
	 */
	public Quantity getQuantity(Resource.ProductIdentifier id){
		return inventory.findByProductIdentifier(id).orElse(null).getQuantity();
	}
	public Quantity getQuantity(Resource resource){
		return inventory.findByProductIdentifier(resource.getId()).orElse(null).getQuantity();
	}

	/**
	 * edits a resource in the repository
	 * @param resource
	 * @param name
	 * @param category
	 * @param price
	 * @param quantity
	 * @return Resource
	 */

	public Resource editResource(Resource resource, String name, String category, Money price, Quantity quantity){
  if (resourceCatalog
			.findAll()
			.filter(resource1 -> !resource1.getId().equals(resource.getId()))
			.map(resource1 -> resource1.getName().equals(name))
			.stream().reduce(false, (a, b) -> a || b)
		) {
			throw new IllegalArgumentException("name muss einzigartig sein");
		}
		resource.setName(name);
		resource.setPrice(price);
		resource.removeCategory(resource.getCategory());
		resource.addCategory(category);
		System.out.println(resource.getId());
		inventory.delete(inventory.findByProductIdentifier(resource.getId()).orElse(null));
		inventory.save(new UniqueInventoryItem(resourceCatalog.save(resource), quantity));
		return resource;
	}
}
