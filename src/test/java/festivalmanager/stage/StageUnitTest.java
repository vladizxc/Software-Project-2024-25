package festivalmanager.stage;


import festivalmanager.accounts.AccountManagement;
import festivalmanager.festival.Festival;
import festivalmanager.festival.FestivalManagement;
import festivalmanager.festival.stage.Stage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@SpringBootTest
@Transactional
public class StageUnitTest {
	private Stage stage;
	@Autowired
	AccountManagement accountManagement;
	@Autowired
	FestivalManagement festivalManagement;

	@BeforeEach
	void setUp() {
		stage = new Stage(Long.valueOf(1), "Bühne1");
	}

	@Test
	void testConstructor_nameIsNull() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new Stage(Long.valueOf(1), null));
	}

	@Test
	void testConstructor_negativeId() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new Stage(Long.valueOf(-1), "Bühne 1"));
	}

	@Test
	void testConstructor_IdIsZero() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new Stage(Long.valueOf(0), "Bühne 1"));
	}

	@Test
	void testSetFestival_festivalIsNull() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> stage.setFestival(null));
	}

	@Test
	void testSetFestival_festivalIsValid() {
		UserAccount.UserAccountIdentifier leiterId = accountManagement.findAllUsers().stream().filter(account -> account.getRoles().toList().contains(Role.of("FESTIVALLEITER"))).findFirst().orElse(null).getId();
		Festival festival = festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-02-05"),"Festival1",1, leiterId);
		stage.setFestival(festival);
		Assertions.assertNotNull(stage.getFestival());
		Assertions.assertEquals(festival, stage.getFestival());
	}

	@Test
	void testGetFestival_festivalIsInvalid() {
		UserAccount.UserAccountIdentifier leiterId = accountManagement.findAllUsers().stream().filter(account -> account.getRoles().toList().contains(Role.of("FESTIVALLEITER"))).findFirst().orElse(null).getId();
		Festival festival = festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-02-05"),"Festival1",1, leiterId);
		stage.setFestival(festival);
		Assertions.assertNotNull(stage.getFestival());
		Assertions.assertEquals(festival, stage.getFestival());
	}

	@Test
	void testSetId_negativeId() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> stage.setId(Long.valueOf(-1)));
	}

	@Test
	void testSetId_idIsZero() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> stage.setId(Long.valueOf(0)));
	}

	@Test
	void testSetId_idIsValid() {
		stage.setId(Long.valueOf(1));
		Assertions.assertNotNull(stage.getId());
		Assertions.assertEquals(Long.valueOf(1), stage.getId());
	}

	@Test
	void testSetName_nameIsNull() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> stage.setName(null));
	}

	@Test
	void testSetName_nameIsValid() {
		stage.setName("Bühne1");
		Assertions.assertNotNull(stage.getName());
		Assertions.assertEquals("Bühne1", stage.getName());
	}
}
