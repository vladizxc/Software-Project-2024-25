package festivalmanager.festival.area;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.javamoney.moneta.Money;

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
	protected WageEntry() {
		userId = null;
	}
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
