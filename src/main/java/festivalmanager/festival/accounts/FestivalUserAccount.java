package festivalmanager.festival.accounts;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import org.javamoney.moneta.Money;
import org.salespointframework.useraccount.UserAccount;

@Entity
public class FestivalUserAccount{

	@Id
	@GeneratedValue
	private Long id;

	private Money salaryPerDay;

	@OneToOne(cascade = CascadeType.REMOVE)
	private UserAccount userAccount;

	/**
	 * No-Arg Constructor for FestivalUserAccount
	 */
	protected FestivalUserAccount(){}

	/**
	 * Constructor for FestivalUserAccount
	 * @param userAccount
	 * @param salaryPerDay
	 */
	public FestivalUserAccount(UserAccount userAccount, Money salaryPerDay){
		this.userAccount = userAccount;
		this.salaryPerDay = salaryPerDay;
	}

	public Long getId() { return this.id; }

	public UserAccount getUserAccount(){ return this.userAccount; }
}
