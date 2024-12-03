package festivalmanager.location;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.springframework.util.Assert;

@Entity
public class Location {
	@Id
	private Integer id;
	private String name;
	private String address;

	protected Location() {}
	protected Location(Integer id, String name, String address) {
		Assert.notNull(name, "Name must not be null");
		Assert.notNull(address, "Address must not be null");
		if (id <= 0) {
			throw new IllegalArgumentException("Id must be greater than 0");
		}
		this.id = id;
		this.name = name;
		this.address = address;
	}
	public String getName() {
		return name;
	}

	public void setName(String newName) {
		name = newName;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String newAddress) {
		address = newAddress;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getId() {
		return id;
	}
}
