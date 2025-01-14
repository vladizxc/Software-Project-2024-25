package festivalmanager.festival.area;

import festivalmanager.festival.accounts.FestivalUserAccount;
import festivalmanager.festival.Festival;
import festivalmanager.festival.resources.Resource;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import org.salespointframework.useraccount.Role;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
public class Area {
	public enum AreaType {
		CATERING("CATERING"),
		STAGE("STAGE"),
		CAMPING("CAMPING"),
		PARKING("PARKING"),
		;

		private final String typeName;

		AreaType(String typeName){
			this.typeName = typeName;
		}

		public String getTypeName(){
			return typeName;
		}

	}
	String name;
	@NotNull
	AreaType type;
	Integer capacity;
	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
	List<AssignedResourceAmount> resources = new ArrayList<>();
	@ManyToMany(cascade = CascadeType.ALL)
	@JoinTable(name = "assinged_users",
		joinColumns = @JoinColumn(name = "area_id"),
		inverseJoinColumns = @JoinColumn(name = "user_id")
	)
	List<FestivalUserAccount> assignedUsers = new ArrayList<>();
	String legend;
	@ManyToOne
	@JoinColumn(name = "festival_id", nullable = false)
	private Festival festival;
	private Boolean closed;
	@Id
	UUID id;

	public Area() {
	}

	/**
	 * constructor for Area
	 * @param name String
	 * @param type AreaType
	 * @param capacity Integer
	 * @param festival Festival
	 */
	public Area(String name, AreaType type, Integer capacity, Festival festival) {
		if (festival.getSellable() && capacity!=0) {
			throw new IllegalArgumentException("hinzufügen von Bereichen mit Kapazität zu Festivals die Verkauft werden nicht möglich");
		}
		if (capacity <0) {
			throw new IllegalArgumentException("Kapazität kann nicht negativ sein");
		}
		if (name.isEmpty()) {
			throw new IllegalArgumentException("Keine Name angegeben");
		}
		this.name = name;
		this.type = type;
		this.capacity = capacity;
		this.legend = "";
		this.id = UUID.randomUUID();
		this.festival = festival;
		this.closed = false;
	}
	public String getLegend() {
		return legend;
	}

	/**
	 * ads a user entity to the assignedUsers
	 * @param user FestivalUserAccount
	 */
	public void assignUser(FestivalUserAccount user) {
		if (!assignedUsers.contains(user)) {
			assignedUsers.add(user);
		}
	}
    
	/**
	 * removes a user from the assignedUsers
	 * @param identifier Long
	 */
	public void unassignUser(Long identifier ) {
		if (festival.getSellable()
			&& assignedUsers
			.stream()
			.filter(user -> user.getId().equals(identifier))
			.findFirst()
			.map(FestivalUserAccount::getUserAccount)
			.filter(user -> user.hasRole(Role.of("SICHERHEITSPERSONAL")))
			.isPresent()
			&& this.capacity + 100 > 100 * this.countSecurity()
		) {
			throw new IllegalArgumentException("sicherheitspersonal von verkaufbaren festivals darf nicht zu gering werden");
		}
		var remove = assignedUsers.stream().filter(user->user.getId().equals(identifier)).toList();
		assignedUsers.removeAll(remove);
	}

	/**
	 * gives the amount of security accounts assigned to the Area
	 * @return long
	 */
	public long countSecurity(){
		return assignedUsers
			.stream()
			.filter(user->user.getUserAccount().hasRole(Role.of("SICHERHEITSPERSONAL")))
			.count();
	}

	public List<FestivalUserAccount> getAssignedUsers(){
		return assignedUsers;
	}


	public Boolean getClosed() {
		return closed;
	}

	/**
	 * opens the area
	 */
	public void open() {
		closed = false;
	}

	/**
	 * closes the area
	 */
	public void close() {
		closed = true;
	}

	public void setLegend(String legend) {
		this.legend = legend;
	}
	public UUID getId() {
		return id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		if (name.isEmpty()) {
			throw new IllegalArgumentException("Keine Name angegeben");
		}
		this.name = name;
	}
	public AreaType getType() {
		return type;
	}
	public void setType(AreaType type) {
		this.type = type;
	}
	public Integer getCapacity() {
		return capacity;
	}
	public void setCapacity(Integer capacity) {
		if (festival.getSellable() && capacity > 100*this.countSecurity()) {
			throw new IllegalArgumentException("Kapazität kann bei verkaufbaren festivals nicht über sicherheitsdeckung erhöht werden");
		}
		if (capacity <0) {
			throw new IllegalArgumentException("Kapazität kann nicht negativ sein");
		}
		this.capacity = capacity;
	}
	public List<AssignedResourceAmount> getResources() {
		return resources;
	}

	/**
	 * adds a resource to the resources List
	 * @param resource Resource
	 */
	public void addResource(Resource resource) {
		resources.add(new AssignedResourceAmount(resource));
	}

	/**
	 * changes the amount of a scertain resource asigned to an area
	 * @param id UUID assignedResourceAmount
	 * @param amount Integer
	 */
	public void changeResourceAmount(UUID id, Integer amount) {
		resources.stream().filter(aRA->aRA.getId().equals(id)).forEach(aRA->aRA.setAmount(amount));
	}

	/**
	 * removes a resource from an area
	 * @param id UUID assignedResourceAmount
	 */
	public void removeResource(UUID id) {
		var remove = resources.stream().filter(aRA->aRA.getId().equals(id)).toList();
		resources.removeAll(remove);
	}


}
