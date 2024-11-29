package festivalmanager.artist;

import festivalmanager.festival.Festival;
import org.jetbrains.annotations.NotNull;
import org.salespointframework.catalog.Catalog;
import org.springframework.data.util.Streamable;

public interface ArtistCatalog extends Catalog<Artist> {
	/**
	 * @return Streamable with all Artists in catalog
	 */
	@NotNull
	@Override
	Streamable<Artist> findAll();

}
