package festivalmanager.lager;

import static org.mockito.Mockito.*;
import festivalmanager.catering.CateringCatalog;
import festivalmanager.catering.Food;
import festivalmanager.lager.Lager;
import festivalmanager.lager.LagerInitializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.data.util.Streamable;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class LagerInitializerUnitTest {
    @Mock
    private CateringCatalog mockCatalog;

    @Mock
    private UniqueInventory<UniqueInventoryItem> mockInventory;

    @Mock
    private Lager lager;

	@Mock
	private Watcher watcher;

    private LagerInitializer lagerInitializer;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.initMocks(this);
        lagerInitializer = new LagerInitializer(mockInventory, mockCatalog, lager, watcher);
    }

    @Test
    @DisplayName("Checks if constructor NullPointerException throws if one of the arguments is null")
    void constructorNullPointerException() {
        assertThrows(IllegalArgumentException.class, () -> new LagerInitializer(null, mockCatalog, null, null));
        assertThrows(IllegalArgumentException.class, () -> new LagerInitializer(mockInventory, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> new LagerInitializer(null, null, lager, null));
		assertThrows(IllegalArgumentException.class, () -> new LagerInitializer(null, null, null, watcher));
		assertThrows(IllegalArgumentException.class, () -> new LagerInitializer(null, null, null, null));
    }

    @Test
    @DisplayName("Checks if method initializes inventory item if it not existing yet")
    void initializeNewTest() {
        Food mockFood = mock(Food.class);
        when(mockCatalog.findAll()).thenReturn(Streamable.of(mockFood));
        when(mockInventory.findByProduct(mockFood)).thenReturn(Optional.empty());

        lagerInitializer.initialize();

        verify(mockInventory, times(1)).save(any(UniqueInventoryItem.class));
        verify(lager, times(1)).setMinQuantity(mockFood, Quantity.of(3));
    }

    @Test
    @DisplayName("Checks if method doesnt initialize item if it already existing")
    void initializeExistedTest() {
        Food mockFood = mock(Food.class);
        when(mockCatalog.findAll()).thenReturn(Streamable.of(mockFood));
        when(mockInventory.findByProduct(mockFood)).thenReturn(Optional.of(mock(UniqueInventoryItem.class)));

        lagerInitializer.initialize();

        verify(mockInventory, never()).save(any(UniqueInventoryItem.class));
    }
}