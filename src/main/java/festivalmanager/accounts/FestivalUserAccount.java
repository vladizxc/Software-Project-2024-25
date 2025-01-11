package festivalmanager.accounts;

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

	@OneToOne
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

	public Number getSalaryPerDayNumber() { return this.salaryPerDay.getNumber(); }

	public Money getSalaryPerDay() { return this.salaryPerDay; }

	public void setSalaryPerDay(Money newSalary){
		this.salaryPerDay = newSalary;
	}

	public void setUserAccount(UserAccount userAccount){ this.userAccount = userAccount; }
}
