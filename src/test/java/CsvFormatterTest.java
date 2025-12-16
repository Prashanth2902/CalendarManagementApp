import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import model.Event;
import model.EventImpl;
import model.EventStatus;
import org.junit.Before;
import org.junit.Test;
import util.CsvFormatter;

/**
 * Comprehensive test suite for CsvFormatter.
 * Tests CSV formatting, escaping, time/date formatting, and edge cases.
 */
public class CsvFormatterTest {

  private CsvFormatter formatter;

  /**
   * setup.
   */
  @Before
  public void setUp() {
    formatter = new CsvFormatter();
  }

  @Test(expected = IllegalArgumentException.class)
  public void testformatNullEventsList() {
    formatter.format(null);
  }

  @Test
  public void testformatEmptyList() {
    List<Event> events = new ArrayList<>();
    String result = formatter.format(events);

    assertTrue(result.contains("Subject,Start Date,Start Time"));
    String[] lines = result.split("\n");
    assertEquals(1, lines.length);
  }

  @Test
  public void testformatSingleEvent() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 10, 30),
        LocalDateTime.of(2025, 11, 1, 11, 30)
    ).build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertTrue(result.contains("Meeting"));
    assertTrue(result.contains("11/01/2025"));
    assertTrue(result.contains("10:30 AM"));
    assertTrue(result.contains("11:30 AM"));
  }

  @Test
  public void testFormatAllDayEvent() {
    Event allDayEvent = new EventImpl.EventBuilder(
        "Conference",
        LocalDateTime.of(2025, 11, 1, 8, 0),
        LocalDateTime.of(2025, 11, 1, 17, 0)
    ).build();

    List<Event> events = Collections.singletonList(allDayEvent);
    String result = formatter.format(events);

    assertTrue(result.contains("Conference"));
    assertTrue(result.contains("True"));
    assertTrue(result.contains("11/01/2025,,11/01/2025,,"));
  }

  @Test
  public void testFormatTimedEvent() {
    Event timedEvent = new EventImpl.EventBuilder(
        "Lunch",
        LocalDateTime.of(2025, 11, 1, 12, 0),
        LocalDateTime.of(2025, 11, 1, 13, 0)
    ).build();

    List<Event> events = Collections.singletonList(timedEvent);
    String result = formatter.format(events);

    assertTrue(result.contains("Lunch"));
    assertTrue(result.contains("False"));
    assertTrue(result.contains("12:00 PM"));
    assertTrue(result.contains("01:00 PM"));
  }

  @Test
  public void testFormatTimeMorning() {
    Event morningEvent = new EventImpl.EventBuilder(
        "Breakfast",
        LocalDateTime.of(2025, 11, 1, 8, 30),
        LocalDateTime.of(2025, 11, 1, 9, 30)
    ).build();

    String result = formatter.format(Collections.singletonList(morningEvent));

    assertTrue(result.contains("08:30 AM"));
    assertTrue(result.contains("09:30 AM"));
  }

  @Test
  public void testFormatTimeAfternoon() {
    Event afternoonEvent = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 14, 15),
        LocalDateTime.of(2025, 11, 1, 15, 45)
    ).build();

    String result = formatter.format(Collections.singletonList(afternoonEvent));

    assertTrue(result.contains("02:15 PM"));
    assertTrue(result.contains("03:45 PM"));
  }

  @Test
  public void testFormatTimeMidnight() {
    Event midnightEvent = new EventImpl.EventBuilder(
        "New Year",
        LocalDateTime.of(2025, 1, 1, 0, 0),
        LocalDateTime.of(2025, 1, 1, 1, 0)
    ).build();

    String result = formatter.format(Collections.singletonList(midnightEvent));

    assertTrue(result.contains("12:00 AM"));
  }

  @Test
  public void testFormatTimeNoon() {
    Event noonEvent = new EventImpl.EventBuilder(
        "Lunch",
        LocalDateTime.of(2025, 11, 1, 12, 0),
        LocalDateTime.of(2025, 11, 1, 13, 0)
    ).build();

    String result = formatter.format(Collections.singletonList(noonEvent));

    assertTrue(result.contains("12:00 PM"));
  }

  @Test
  public void testFormatEventWithStatus() {
    Event eventWithStatus = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).status(EventStatus.PRIVATE).build();

    String result = formatter.format(Collections.singletonList(eventWithStatus));

    assertTrue(result.contains("private"));
  }

  @Test
  public void testFormatEventWithoutStatus() {
    Event eventWithoutStatus = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).build();

    String result = formatter.format(Collections.singletonList(eventWithoutStatus));

    assertTrue(result.contains(",,\n") || result.endsWith(",,\n"));
  }

  @Test
  public void testFormatEventWithDescription() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).description("Team meeting for Q4 planning").build();

    String result = formatter.format(Collections.singletonList(event));

    assertTrue(result.contains("Team meeting for Q4 planning"));
  }

  @Test
  public void testFormatEventWithLocation() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).location("Room 101").build();

    String result = formatter.format(Collections.singletonList(event));

    assertTrue(result.contains("Room 101"));
  }

  @Test
  public void testFormatEventWithoutDescriptionAndLocation() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).build();

    String result = formatter.format(Collections.singletonList(event));


    String[] lines = result.split("\n");
    String eventRow = lines[1];
    assertTrue(eventRow.contains(",,"));
  }

  @Test
  public void testEscapeFieldWithComma() {
    Event event = new EventImpl.EventBuilder(
        "Meeting, Planning",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).build();

    String result = formatter.format(Collections.singletonList(event));

    assertTrue(result.contains("\"Meeting, Planning\""));
  }

  @Test
  public void testEscapeFieldWithQuotes() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).description("John said \"Hello\"").build();

    String result = formatter.format(Collections.singletonList(event));

    assertTrue(result.contains("\"John said \"\"Hello\"\"\""));
  }

  @Test
  public void testEscapeFieldWithNewline() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).description("Line 1\nLine 2").build();

    String result = formatter.format(Collections.singletonList(event));

    assertTrue(result.contains("\"Line 1\nLine 2\""));
  }

  @Test
  public void testEscapeFieldWithCarriageReturn() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).location("Room\r101").build();

    String result = formatter.format(Collections.singletonList(event));

    assertTrue(result.contains("\"Room\r101\""));
  }

  @Test
  public void testEscapeFieldNoSpecialChars() {
    Event event = new EventImpl.EventBuilder(
        "SimpleEvent",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).description("Simple description").build();

    String result = formatter.format(Collections.singletonList(event));

    assertTrue(result.contains("Simple description"));
    assertFalse(result.contains("\"Simple description\""));
  }

  @Test
  public void testEscapeFieldEmpty() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).description("").build();

    String result = formatter.format(Collections.singletonList(event));

    assertTrue(result.contains(",,"));
  }

  @Test
  public void testFormatMultipleEvents() {
    Event event1 = new EventImpl.EventBuilder(
        "Event1",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).build();

    Event event2 = new EventImpl.EventBuilder(
        "Event2",
        LocalDateTime.of(2025, 11, 2, 14, 0),
        LocalDateTime.of(2025, 11, 2, 15, 0)
    ).build();

    List<Event> events = Arrays.asList(event1, event2);
    String result = formatter.format(events);

    String[] lines = result.split("\n");
    assertEquals(3, lines.length);
    assertTrue(result.contains("Event1"));
    assertTrue(result.contains("Event2"));
  }

  @Test
  public void testFormatComplexEvent() {
    Event complexEvent = new EventImpl.EventBuilder(
        "Q4 Planning, Strategy",
        LocalDateTime.of(2025, 11, 15, 9, 30),
        LocalDateTime.of(2025, 11, 15, 10, 45)
    )
        .description("Discuss \"priorities\" and\nnext steps")
        .location("Conference Room A")
        .build();

    String result = formatter.format(Collections.singletonList(complexEvent));


    assertTrue(result.contains("\"Q4 Planning, Strategy\""));
    assertTrue(result.contains("\"Discuss \"\"priorities\"\" and\nnext steps\""));
    assertTrue(result.contains("09:30 AM"));
    assertTrue(result.contains("10:45 AM"));
  }

  @Test
  public void testHeaderFormat() {
    List<Event> events = new ArrayList<>();
    String result = formatter.format(events);

    assertTrue(result.startsWith(
        "Subject,Start Date,Start Time,End Date,End Time,"
            + "All Day Event,Description,Location,Private"));
  }

  @Test
  public void testDateFormatting() {
    Event event = new EventImpl.EventBuilder(
        "Test",
        LocalDateTime.of(2025, 1, 5, 10, 0),
        LocalDateTime.of(2025, 12, 31, 11, 0)
    ).build();

    String result = formatter.format(Collections.singletonList(event));

    assertTrue(result.contains("01/05/2025"));
    assertTrue(result.contains("12/31/2025"));
  }

  @Test
  public void testFormatTimeEarlyMorning() {
    Event earlyEvent = new EventImpl.EventBuilder(
        "Early",
        LocalDateTime.of(2025, 11, 1, 1, 15),
        LocalDateTime.of(2025, 11, 1, 2, 30)
    ).build();

    String result = formatter.format(Collections.singletonList(earlyEvent));

    assertTrue(result.contains("01:15 AM"));
    assertTrue(result.contains("02:30 AM"));
  }


  @Test
  public void testFormatTimeLateNight() {
    Event lateEvent = new EventImpl.EventBuilder(
        "Late",
        LocalDateTime.of(2025, 11, 1, 23, 45),
        LocalDateTime.of(2025, 11, 1, 23, 59)
    ).build();

    String result = formatter.format(Collections.singletonList(lateEvent));

    assertTrue(result.contains("11:45 PM"));
    assertTrue(result.contains("11:59 PM"));
  }


  @Test
  public void testEscapeFieldMultipleSpecialChars() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).description("Contains, comma and \"quotes\" and\nnewline").build();

    String result = formatter.format(Collections.singletonList(event));

    assertTrue(result.contains("\"Contains, comma and \"\"quotes\"\" and\nnewline\""));
  }


  @Test
  public void testFormatEventWithPrivateStatus() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).status(EventStatus.PRIVATE).build();

    String result = formatter.format(Collections.singletonList(event));
    assertTrue(result.contains("private"));
  }

  @Test
  public void testFormatEventWithPublicStatus() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).status(EventStatus.PUBLIC).build();

    String result = formatter.format(Collections.singletonList(event));

    assertTrue(result.contains("public"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testFormatEventRowWithNullEvent() {
    List<Event> events = new ArrayList<>();
    events.add(null);

    formatter.format(events);
  }
}
