package festivalmanager.artist;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.time.Interval;

import java.time.LocalDateTime;
import java.time.temporal.TemporalAmount;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Artist extends Product {

	@ElementCollection
	private List<Interval> bookingPeriods = new ArrayList<>();


	protected Artist(){
		super("no-arg", Money.of(0, "EUR"));
	}

	public Artist(String name, Money price){
		super(name, price);
	}


	public List<Interval> getBookingPeriods(){ return this.bookingPeriods; }

	//Methode um zu checken, ob in einem Zeitintervall verfügbar ist
	public boolean isAvailable(LocalDateTime start, LocalDateTime end){
		Interval interval = Interval.from(start).to(end);

		for (Interval i : bookingPeriods){
			if(i.overlaps(interval)){
				return false;
			}
		}

		return true;

	}

	/*
	public boolean isAvailableRelative(LocalDateTime start, TemporalAmount amount){
		Interval interval = Interval.from(start).withLength(amount);

		for (Interval i : bookingPeriods){
			if(i.overlaps(interval)){
				return false;
			}
		}

		return true;

	}
	*/

	public void assign(LocalDateTime start, LocalDateTime end){

		System.out.println("ASSIGN VOM ARTIST + " + this.getName());

		if(!this.isAvailable(start, end)){
			throw new IllegalArgumentException("Artist is not avaiable during this time Interval!");
		}

		Interval interval = Interval.from(start).to(end);
		bookingPeriods.add(interval);
	}

	/*
	public void assignRelative(LocalDateTime start, TemporalAmount amount){

		if(this.isAvailableRelative(start, amount)){
			throw new IllegalArgumentException("Artist is not avaiable during this time Interval!");
		}

		Interval interval = Interval.from(start).withLength(amount);
		bookingPeriods.add(interval);
	}
	*/

}
