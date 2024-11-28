package festivalmanager.resources;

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
	public ResourceManagement(ResourceCatalog resourceCatalog, UniqueInventory<UniqueInventoryItem> inventory) {
		this.resourceCatalog = resourceCatalog;
		this.inventory = inventory;
	}
	public Streamable<Resource> findAll(){
		return resourceCatalog.findAll();
	}
	public Resource findById(Resource.ProductIdentifier id){
		return resourceCatalog.findById(id).orElse(null);
	}
	public Resource newResource(String name, String category, MonetaryAmount price){

		Resource resource = new Resource(name, price);
		resource.addCategory(category);
		inventory.save(new UniqueInventoryItem(resourceCatalog.save(resource), Quantity.of(0)));
		return resource;
	}
	public void deleteResource(Resource resource){
		inventory.delete(inventory.findByProductIdentifier(resource.getId()).orElse(null));
		resourceCatalog.delete(resource);
	}

	public Quantity getQuantity(Resource.ProductIdentifier id){
		return inventory.findByProductIdentifier(id).orElse(null).getQuantity();
	}

	public Resource editResource(Resource resource, String name, String category, MonetaryAmount price, Quantity quantity){
		resource.setName(name);
		resource.setPrice(price);
		resource.removeCategory(resource.getCategory());
		resource.addCategory(category);

		inventory.delete(inventory.findByProductIdentifier(resource.getId()).orElse(null));
		inventory.save(new UniqueInventoryItem(resourceCatalog.save(resource), quantity));
		return resource;
	}
}
