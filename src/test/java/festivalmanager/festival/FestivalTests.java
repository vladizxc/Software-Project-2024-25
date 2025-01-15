package festivalmanager.festival;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;

@SpringBootTest
@Transactional
public class FestivalTests {
	private Festival festival;
	@Test
	public void testFestival() {
		festival = new Festival(0, LocalDate.parse("2020-02-02"), LocalDate.parse("2020-02-05"), "Festival1", 1, null, 10.0, 10.0, Money.of(5,"EUR"));
		Assertions.assertEquals(0, festival.getId());
		Assertions.assertEquals(LocalDate.parse("2020-02-02"), festival.getStartDate());
		Assertions.assertEquals(LocalDate.parse("2020-02-05"), festival.getEndDate());
		Assertions.assertEquals("2020-02-02", festival.getStringOfStartDate());
		Assertions.assertEquals("2020-02-05", festival.getStringOfEndDate());
		Assertions.assertEquals("Festival1", festival.getName());
	}
	@Test
	public void testDeleteMap() {
		festival = new Festival();
		festival.setMapPath("uploads/test.txt");
		Path path = Paths.get(festival.getMapPath());
		try {
			Files.createDirectories(path.getParent());
			Files.write(path, "".getBytes());
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		Assertions.assertTrue(Files.exists(Paths.get(festival.getMapPath())));
		festival.deleteMap();
		Assertions.assertFalse(Files.exists(Paths.get(festival.getMapPath())));

	}
	@Test
	public void dateRangeTest() {
		LocalDate startDate = LocalDate.parse("2024-01-01");
		LocalDate endDate = LocalDate.parse("2024-01-31");
		festival = new Festival(0, startDate, endDate, "name", 1, null, 10.0, 10.0, Money.of(5,"EUR"));
		ArrayList<LocalDate> returnedDates = festival.getDates();
		Assertions.assertEquals(31, returnedDates.size());
		Assertions.assertTrue(returnedDates.contains(startDate));
		Assertions.assertTrue(returnedDates.contains(endDate));
	}
}
