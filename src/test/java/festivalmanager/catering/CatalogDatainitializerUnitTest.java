package festivalmanager.catering;

import festivalmanager.catering.CatalogDatainitializer;
import festivalmanager.catering.CateringCatalog;
import festivalmanager.catering.Food;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.util.Streamable;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class CatalogDatainitializerUnitTest {

	@Mock
	private CateringCatalog mockCatalog;

	private CatalogDatainitializer initializer;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		initializer = new CatalogDatainitializer(mockCatalog);
	}

	@Test
	@DisplayName("Checks if constructor IllegalArgumentException throws if argument == null")
	void constructorTest(){
		assertThrows(IllegalArgumentException.class, () -> new CatalogDatainitializer(null));
	}

	@Test
	@DisplayName("Checks if new data initialized")
	void initializeTest(){

		when(mockCatalog.findAll()).thenReturn(Streamable.of(Collections.emptyList()));
		initializer.initialize();

		verify(mockCatalog, times(2)).save(any(Food.class));
	}
}
