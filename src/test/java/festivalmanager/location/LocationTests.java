package festivalmanager.location;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

class LocationTests {

	private Location validLocation;

	@BeforeEach
	void setUp() {
		validLocation = new Location(1, "Festival Platz", "123 Location");
	}

	@Test
	void testLocationConstructor_validArguments() {
		assertNotNull(validLocation);
		assertEquals("Festival Platz", validLocation.getName());
		assertEquals("123 Location", validLocation.getAddress());
		assertEquals(1, validLocation.getId());
	}

	@Test
	void testLocationConstructor_nameIsNull() {
		Executable executable = () -> new Location(1, null, "123 Location");
		assertThrows(IllegalArgumentException.class, executable, "Name must not be null");
	}

	@Test
	void testLocationConstructor_addressIsNull() {
		Executable executable = () -> new Location(1, "Festival Platz", null);
		assertThrows(IllegalArgumentException.class, executable, "Address must not be null");
	}

	@Test
	void testLocationConstructor_invalidId() {
		Executable executable = () -> new Location(-1, "Festival Platz", "123 Location");
		assertThrows(IllegalArgumentException.class, executable, "Id must be greater than 0");
	}
}
