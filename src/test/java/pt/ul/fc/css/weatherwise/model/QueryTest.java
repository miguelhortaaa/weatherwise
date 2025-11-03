package pt.ul.fc.css.weatherwise.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class QueryTest {

  @Test
  void testQueryCreation() {
    LocalDateTime now = LocalDateTime.now();
    Query query = new Query("TestUser", "Lisboa", now);

    assertEquals("TestUser", query.getAutor());
    assertEquals("Lisboa", query.getLocalidade());
    assertEquals(now, query.getDateTime());
  }

  @Test
  void testGetDateTimeFormatted() {
    LocalDateTime dateTime = LocalDateTime.of(2025, 10, 15, 14, 30, 0);
    Query query = new Query("TestUser", "Lisboa", dateTime);

    String expected = "2025-10-15T14:30:00";
    assertEquals(expected, query.getDateTimeFormatted());
  }

  @Test
  void testQueryWithNullValues() {
    Query query = new Query(null, null, null);

    assertNull(query.getAutor());
    assertNull(query.getLocalidade());
    assertNull(query.getDateTime());
    assertThrows(NullPointerException.class, query::getDateTimeFormatted);
  }
}
