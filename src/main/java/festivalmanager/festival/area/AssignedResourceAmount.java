package festivalmanager.festival.area;

import festivalmanager.festival.resources.Resource;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.util.UUID;

/**
 * represents a resource assigned to an area
 */
@Entity
public class AssignedResourceAmount {
	@ManyToOne
	private Resource resource;
	private Integer amount;
	@Id
	private UUID uuid;

	/**
	 * constructor for AssignedResourceAmount assigns an amount of 1
	 * @param resource Resource
	 */
	public AssignedResourceAmount(Resource resource) {
		this.resource = resource;
		this.amount = 1;
		this.uuid = UUID.randomUUID();
	}

	/**
	 * empty constructor for reflection
	 */
	public AssignedResourceAmount(){
		this.uuid = UUID.randomUUID();
	}

	public UUID getId() {
		return uuid;
	}

	public Integer getAmount() {
		return amount;
	}
	public AssignedResourceAmount setAmount(Integer amount) {
		this.amount = amount;
		return this;
	}
	public Resource getResource() {
		return resource;
	}
	public void setResource(Resource resource) {
		this.resource = resource;
	}

}
