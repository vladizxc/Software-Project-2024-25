package festivalmanager.artist;


public class ArtistForm {

	private final String name;
	private final Number price;


	public ArtistForm(String name, Number price){
		this.name = name;
		this.price = price;
	}

	public String getName(){
		return this.name;
	}

	public Number getPrice(){
		return this.price;
	}
}

