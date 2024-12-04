package festivalmanager.artist;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.time.Interval;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Artist extends Product {

	@ElementCollection
	private List<Interval> bookingPeriods = new ArrayList<>();


	protected Artist(){
		super("no-arg", Money.of(0, "EUR"));
	}

	/**
	 * constructor for the Artist, which uses the constructor of Product
	 * @param name
	 * @param price
	 */
	public Artist(String name, Money price){
		super(name, price);
	}

	/**
	 * getter for the bookingperiods
	 * @return List of all Bookings of the Artist
	 */
	public List<Interval> getBookingPeriods(){ return this.bookingPeriods; }

	/**
	 * checks if the artist is available in the given interval
	 * @param start
	 * @param end
	 * @return false if he isnt available, true if he is
	 */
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

	/**
	 * assign an interval to an artist in which he is booked
	 * @param start
	 * @param end
	 */
	public void assign(LocalDateTime start, LocalDateTime end){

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
