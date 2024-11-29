package festivalmanager.artist;


public class ArtistForm {

	private final String name;
	private final Number price;

	/**
	 * constructor for the ArtistForm
	 * @param name
	 * @param price
	 */
	public ArtistForm(String name, Number price){
		this.name = name;
		this.price = price;
	}

	/**
	 * getter for the ArtistName
	 * @return the name of the artist
	 */
	public String getName(){
		return this.name;
	}

	/**
	 * getter for the price of the artist
	 * @return the price of the artist
	 */
	public Number getPrice(){
		return this.price;
	}
}

