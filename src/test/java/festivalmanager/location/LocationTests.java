package festivalmanager.location;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.*;

class LocationTests {

	private Location validLocation;

	@BeforeEach
	void setUp() {
		validLocation = new Location(1, "Festival Platz", "123 Location", 10000);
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
		Executable executable = () -> new Location(1, null, "123 Location", 10000);
		assertThrows(IllegalArgumentException.class, executable, "Name must not be null");
	}

	@Test
	void testLocationConstructor_addressIsNull() {
		Executable executable = () -> new Location(1, "Festival Platz", null, 10000);
		assertThrows(IllegalArgumentException.class, executable, "Address must not be null");
	}

	@Test
	void testLocationConstructor_invalidId() {
		Executable executable = () -> new Location(-1, "Festival Platz", "123 Location", 10000);
		assertThrows(IllegalArgumentException.class, executable, "Id must be greater than 0");
	}

	@Test
	void testLocationSetName_nameIsNull() {
		Executable executable = () -> validLocation.setName(null);
		assertThrows(IllegalArgumentException.class, executable, "Name must not be null");
	}

	@Test
	void testLocationSetName_nameIsValid() {
		validLocation.setName("new Festival");
		assertEquals("new Festival", validLocation.getName());
	}

	@Test
	void testLocationSetAddress_addressIsNull() {
		Executable executable = () -> validLocation.setAddress(null);
		assertThrows(IllegalArgumentException.class, () -> validLocation.setAddress(null));
	}

	@Test
	void testLocationSetAddress_addressIsValid() {
		validLocation.setAddress("123");
		assertEquals("123", validLocation.getAddress());
	}

	@Test
	void testLocationSetId_idIsNegative() {
		Executable executable = () -> validLocation.setId(-1);
		assertThrows(IllegalArgumentException.class, executable, "Id must be greater than 0");
	}

	@Test
	void testLocationSetId_idIsZero() {
		Executable executable = () -> validLocation.setId(0);
		assertThrows(IllegalArgumentException.class, executable, "Id must be greater than 0");
	}

	@Test
	void testLocationSetId_validId() {
		validLocation.setId(1);
		assertEquals(1, validLocation.getId());
	}
}
