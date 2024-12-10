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

	/**
	 * constructor for the Objekts of the class Location
	 */
	protected Location() {}
	public Location(Integer id, String name, String address) {
		Assert.notNull(name, "Name must not be null");
		Assert.notNull(address, "Address must not be null");
		if (id <= 0) {
			throw new IllegalArgumentException("Id must be greater than 0");
		}
		this.id = id;
		this.name = name;
		this.address = address;
	}

	/**
	 * returns name of the Location
	 * @return name
	 */
	public String getName() {
		return name;
	}

	/**
	 * sets new name of the location
	 * @param newName new name
	 */
	public void setName(String newName) {
		Assert.notNull(newName, "Name must not be null");
		name = newName;
	}

	/**
	 * returns the address of the location
	 * @return address
	 */
	public String getAddress() {
		return address;
	}

	/**
	 * sets new address of the location
	 * @param newAddress new address
	 */
	public void setAddress(String newAddress) {
		Assert.notNull(newAddress, "Address must not be null");
		address = newAddress;
	}

	/**
	 * sets id of the location
	 * @param id id
	 */
	public void setId(Integer id) {
		if (id <= 0) {
			throw new IllegalArgumentException("Id must be greater than 0");
		}
		this.id = id;
	}

	/**
	 * returns id of the location
	 * @return id
	 */
	public Integer getId() {
		return id;
	}
}
