package festivalmanager.festival.area;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import org.javamoney.moneta.Money;

/**
 * maps a userId to a wage
 */
@Entity
public class WageEntry {
	@GeneratedValue
	@Id
	private int id;
	@ManyToOne
	@JoinColumn(name = "area_id", nullable = false)
	private Area area;
	private  final Long userId;
	private Money wage;

	/**
	 * empty constructor for reflection
	 */
	protected WageEntry() {
		userId = null;
	}

	/**
	 * constructor
	 * @param userId of festivaluseraccount
	 * @param wage per day
	 * @param area the employye is assigned to
	 */
	public WageEntry(Long userId, Money wage, Area area) {
		this.area = area;
		this.userId = userId;
		this.wage = wage;
	}
	public Long getUserId() {
		return userId;
	}
	public Money getWage() {
		return wage;
	}
	public void setWage(Money wage) {
		this.wage = wage;
	}
}
