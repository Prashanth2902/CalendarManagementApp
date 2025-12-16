import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.time.LocalDateTime;
import model.Event;
import model.EventImpl;
import model.EventStatus;
import org.junit.Test;

/**
 * This tests the events and its related methods useful for calendar operations and management.
 */
public class EventTest {
  private final String testSubject = "Test Subject";
  private final String testDescription = "Test Description";
  private final String testLocation = "Test Location";
  private final LocalDateTime testStart = LocalDateTime.parse("2025-05-06T14:00:00");
  private final LocalDateTime testEnd = LocalDateTime.parse("2025-05-06T15:30:00");
  private final EventStatus testStatus = EventStatus.PUBLIC;


  @Test
  public void testCreateEvent() {
    Event event =
        new EventImpl.EventBuilder(testSubject, testStart, testEnd).description(testDescription)
            .location(
                testLocation).status(testStatus).build();
    assertEquals(testSubject, event.getSubject());
    assertEquals(testStart, event.getStartDateTime());
    assertEquals(testEnd, event.getEndDateTime());
    assertEquals(testDescription, event.getDescription());
    assertEquals(testLocation, event.getLocation());
    assertEquals(testStatus, event.getStatus());
  }

  @Test
  public void testIsAllDayEvent() {
    LocalDateTime start = LocalDateTime.parse("2025-05-06T08:00:00");
    LocalDateTime end = LocalDateTime.parse("2025-05-06T17:00:00");

    Event event = new EventImpl.EventBuilder(testSubject, start, end).build();
    assertTrue(event.isAllDay());
  }

  @Test
  public void testIsNotAllDayEvent() {
    LocalDateTime startBoundary = LocalDateTime.parse("2025-05-06T08:00:00");
    LocalDateTime endBoundary = LocalDateTime.parse("2025-05-06T17:00:00");
    LocalDateTime start = LocalDateTime.parse("2025-05-06T07:00:00");
    LocalDateTime end = LocalDateTime.parse("2025-05-06T18:00:00");
    LocalDateTime endNotSameDay = LocalDateTime.parse("2025-06-20T18:00:00");
    Event event1 = new EventImpl.EventBuilder(testSubject, startBoundary, end).build();
    Event event2 = new EventImpl.EventBuilder(testSubject, start, endBoundary).build();
    Event event3 = new EventImpl.EventBuilder(testSubject, start, endNotSameDay).build();

    assertFalse(event1.isAllDay());
    assertFalse(event2.isAllDay());
    assertFalse(event3.isAllDay());
  }

  @Test
  public void testEqualEvent() {
    Event event1 = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    Event event2 = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    assertEquals(event1, event2);
    assertEquals(event1, event1);
  }

  @Test
  public void testUnequalEvent() {
    LocalDateTime end = LocalDateTime.parse("2025-05-06T18:00:00");
    Event event1 = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    Event event2 = new EventImpl.EventBuilder(testSubject, testStart, end).build();
    assertNotEquals(event1, event2);
    assertNotEquals(event1, new Object());
  }

  @Test
  public void testEqualHashCode() {
    Event event1 = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    Event event2 = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    assertEquals(event1.hashCode(), event2.hashCode());
  }

  @Test
  public void testUnEqualHashCode() {
    LocalDateTime end = LocalDateTime.parse("2025-05-06T18:00:00");
    Event event1 = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    Event event2 = new EventImpl.EventBuilder(testSubject, testStart, end).build();
    assertNotEquals(event1.hashCode(), event2.hashCode());
  }

  @Test
  public void testEventInvalidArgs() {
    assertThrows(IllegalArgumentException.class,
        () -> new EventImpl.EventBuilder(null, testStart, testEnd));
    assertThrows(IllegalArgumentException.class,
        () -> new EventImpl.EventBuilder(testSubject, null, testEnd));
    assertThrows(IllegalArgumentException.class,
        () -> new EventImpl.EventBuilder(testSubject, testStart, null));
    LocalDateTime end = LocalDateTime.parse("2025-05-05T14:00:00");
    assertThrows(IllegalArgumentException.class,
        () -> new EventImpl.EventBuilder(testSubject, testStart, end));
  }
}
