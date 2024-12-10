package festivalmanager.catering;

import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import static org.salespointframework.core.Currencies.EURO;

/**
 * a basic datainitializer for catering catalog
 */
@Component
public class CatalogDatainitializer implements DataInitializer {
	private final CateringCatalog cateringCatalog;

	/**
	 * constructor for Catalogdatainitalizer with
	 * @param cateringCatalog
	 */
	public CatalogDatainitializer(CateringCatalog cateringCatalog) {
		Assert.notNull(cateringCatalog, "Catering catalog must not be null");
		this.cateringCatalog = cateringCatalog;
	}

	/**
	 * adds objects of the class food to the catering catalog
	 */
	@Override
	public void initialize() {

		if (cateringCatalog.findAll().iterator().hasNext()) {
			return;
		}

		cateringCatalog.save(new Food( "Bratwurst", Money.of(4.99, EURO)));
		cateringCatalog.save(new Food( "Crêpe", Money.of(5.99, EURO)));
	}
}
