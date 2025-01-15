package festivalmanager.festival;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Streamable;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@SpringBootTest
@Transactional
public class FestivalManagementTests {
	@Autowired
	FestivalManagement festivalManagement;

	@Test
	public void testNewFestival() {
		long previousCount = festivalManagement.findAll().stream().count();
		festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-02-05"), "Festival1", 1, null, 10.0, 10.0,5);
		festivalManagement.newFestival(LocalDate.parse("2020-01-02"), LocalDate.parse("2020-01-08"), "Festival2", 1, null, 10.0, 10.0,5);
		festivalManagement.newFestival(LocalDate.parse("2020-03-02"), LocalDate.parse("2020-03-02"), "Festival3", 1, null, 10.0, 10.0,5);
		Assertions.assertEquals(previousCount + 3, festivalManagement.findAll().stream().count());
	}

	@Test
	public void testUpdateFestival(){
		Festival festival = festivalManagement.newFestival(LocalDate.parse("2020-02-02"), LocalDate.parse("2020-02-05"), "Festival1", 1, null, 10.0, 10.0,5);
		Assertions.assertEquals(festival, festivalManagement.findById(festival.getId()));
		festival.setStartDate(LocalDate.parse("2020-01-08"));
		festivalManagement.updateFestival(festival);
		Assertions.assertEquals(LocalDate.parse("2020-01-08"), festivalManagement.findById(festival.getId()).getStartDate());
	}
}
