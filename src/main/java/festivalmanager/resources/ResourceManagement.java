package festivalmanager.resources;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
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
		return resourceCatalog.save(resource);

	}
	public void deleteResource(Resource resource){
		resourceCatalog.delete(resource);
	}
}
