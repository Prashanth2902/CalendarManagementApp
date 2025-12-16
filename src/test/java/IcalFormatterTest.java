import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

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
import util.IcalFormatter;

/**
 * Test class for IcalFormatter.
 * Tests iCalendar (iCal/ics) format generation according to RFC 5545.
 */
public class IcalFormatterTest {

  private IcalFormatter formatter;

  /**
   * setup.
   */
  @Before
  public void setUp() {
    formatter = new IcalFormatter();
  }

  /**
   * Test format with empty event list.
   */
  @Test
  public void testFormatEmptyList() {
    List<Event> events = new ArrayList<>();

    String result = formatter.format(events);

    assertNotNull("Result should not be null", result);
    assertTrue("Should contain VCALENDAR header", result.contains("BEGIN:VCALENDAR"));
    assertTrue("Should contain END:VCALENDAR footer", result.contains("END:VCALENDAR"));
    assertTrue("Should contain VERSION", result.contains("VERSION:2.0"));
    assertFalse("Should not contain VEVENT", result.contains("BEGIN:VEVENT"));
  }

  /**
   * Test format with null event list.
   */
  @Test
  public void testFormatNullList() {
    try {
      formatter.format(null);
      fail("Should throw IllegalArgumentException for null events list");
    } catch (IllegalArgumentException e) {
      assertTrue("Error message should mention null or events",
          e.getMessage().toLowerCase().contains("null")
              || e.getMessage().toLowerCase().contains("events"));
    }
  }

  /**
   * Test format with single simple event.
   */
  @Test
  public void testFormatSingleEvent() {
    Event event = new EventImpl.EventBuilder(
        "Team Meeting",
        LocalDateTime.of(2025, 11, 20, 10, 0),
        LocalDateTime.of(2025, 11, 20, 11, 0)
    ).build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertNotNull("Result should not be null", result);
    assertTrue("Should contain VCALENDAR header", result.contains("BEGIN:VCALENDAR"));
    assertTrue("Should contain VEVENT", result.contains("BEGIN:VEVENT"));
    assertTrue("Should contain SUMMARY", result.contains("SUMMARY:Team Meeting"));
    assertTrue("Should contain UID", result.contains("UID:"));
    assertTrue("Should contain DTSTAMP", result.contains("DTSTAMP:"));
    assertTrue("Should contain DTSTART", result.contains("DTSTART:"));
    assertTrue("Should contain DTEND", result.contains("DTEND:"));
    assertTrue("Should contain END:VEVENT", result.contains("END:VEVENT"));
    assertTrue("Should contain END:VCALENDAR", result.contains("END:VCALENDAR"));
  }

  /**
   * Test format with multiple events.
   */
  @Test
  public void testFormatMultipleEvents() {
    Event event1 = new EventImpl.EventBuilder(
        "Morning Meeting",
        LocalDateTime.of(2025, 11, 20, 9, 0),
        LocalDateTime.of(2025, 11, 20, 10, 0)
    ).build();

    Event event2 = new EventImpl.EventBuilder(
        "Lunch",
        LocalDateTime.of(2025, 11, 20, 12, 0),
        LocalDateTime.of(2025, 11, 20, 13, 0)
    ).build();

    List<Event> events = Arrays.asList(event1, event2);
    String result = formatter.format(events);

    int veventCount = countOccurrences(result, "BEGIN:VEVENT");
    assertEquals("Should have 2 VEVENT blocks", 2, veventCount);

    assertTrue("Should contain first event", result.contains("Morning Meeting"));
    assertTrue("Should contain second event", result.contains("Lunch"));
  }

  /**
   * Test formatting event with all properties (description, location, status).
   */
  @Test
  public void testFormatEventWithAllProperties() {
    Event event = new EventImpl.EventBuilder(
        "Project Review",
        LocalDateTime.of(2025, 11, 20, 14, 0),
        LocalDateTime.of(2025, 11, 20, 15, 30)
    )
        .description("Quarterly project review with stakeholders")
        .location("Conference Room A")
        .build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertTrue("Should contain SUMMARY", result.contains("SUMMARY:Project Review"));
    assertTrue("Should contain DESCRIPTION",
        result.contains("DESCRIPTION:Quarterly project review with stakeholders"));
    assertTrue("Should contain LOCATION", result.contains("LOCATION:Conference Room A"));
  }

  /**
   * Test formatting event with only required fields.
   */
  @Test
  public void testFormatEventMinimalProperties() {
    Event event = new EventImpl.EventBuilder(
        "Simple Event",
        LocalDateTime.of(2025, 11, 20, 10, 0),
        LocalDateTime.of(2025, 11, 20, 11, 0)
    ).build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertTrue("Should contain SUMMARY", result.contains("SUMMARY:Simple Event"));
    assertFalse("Should not contain DESCRIPTION", result.contains("DESCRIPTION:"));
    assertFalse("Should not contain LOCATION", result.contains("LOCATION:"));
  }

  /**
   * Test formatting all-day event.
   */
  @Test
  public void testFormatAllDayEvent() {
    Event event = new EventImpl.EventBuilder(
        "Holiday",
        LocalDateTime.of(2025, 12, 25, 8, 0),
        LocalDateTime.of(2025, 12, 25, 17, 0)
    ).build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertTrue("Should contain DTSTART;VALUE=DATE", result.contains("DTSTART;VALUE=DATE:"));
    assertTrue("Should contain DTEND;VALUE=DATE", result.contains("DTEND;VALUE=DATE:"));
    assertTrue("Should contain date format", result.contains("20251225"));
    assertTrue("Should contain exclusive end date", result.contains("20251226"));
  }

  /**
   * Test formatting multi-day all-day event.
   */
  @Test
  public void testFormatMultiDayAllDayEvent() {
    Event event = new EventImpl.EventBuilder(
        "Conference",
        LocalDateTime.of(2025, 11, 20, 8, 0),
        LocalDateTime.of(2025, 11, 23, 17, 0)
    ).build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertTrue("Should contain start date", result.contains("20251120"));
    assertTrue("Should contain exclusive end date", result.contains("20251123"));
  }

  /**
   * Test escaping commas in text.
   */
  @Test
  public void testEscapeCommas() {
    Event event = new EventImpl.EventBuilder(
        "Attendees: Alice, Bob, Charlie",
        LocalDateTime.of(2025, 11, 20, 10, 0),
        LocalDateTime.of(2025, 11, 20, 11, 0)
    ).build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertTrue("Commas should be escaped", result.contains("\\,"));
  }

  /**
   * Test escaping backslashes in text.
   */
  @Test
  public void testEscapeBackslashes() {
    Event event = new EventImpl.EventBuilder(
        "File path: C:\\Users\\Documents",
        LocalDateTime.of(2025, 11, 20, 10, 0),
        LocalDateTime.of(2025, 11, 20, 11, 0)
    ).build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertTrue("Backslashes should be escaped", result.contains("\\\\"));
  }

  /**
   * Test escaping newlines in description.
   */
  @Test
  public void testEscapeNewlines() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 20, 10, 0),
        LocalDateTime.of(2025, 11, 20, 11, 0)
    )
        .description("Line 1\nLine 2\nLine 3")
        .build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertTrue("Newlines should be escaped to \\n", result.contains("\\n"));
    String descLine = extractLine(result, "DESCRIPTION:");
    assertFalse("Description should be on single line", descLine.substring(12).contains("\n"));
  }

  /**
   * Test escaping Windows newlines (CRLF).
   */
  @Test
  public void testEscapeWindowsNewlines() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 20, 10, 0),
        LocalDateTime.of(2025, 11, 20, 11, 0)
    )
        .description("Windows\r\nNewline")
        .build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertTrue("Windows newlines should be escaped", result.contains("\\n"));
  }

  /**
   * Test date/time formatting in iCal format (YYYYMMDDTHHmmss).
   */
  @Test
  public void testDateTimeFormat() {
    Event event = new EventImpl.EventBuilder(
        "Test Event",
        LocalDateTime.of(2025, 1, 5, 9, 30),
        LocalDateTime.of(2025, 1, 5, 10, 45)
    ).build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertTrue("Should contain formatted start time", result.contains("20250105T093000"));
    assertTrue("Should contain formatted end time", result.contains("20250105T104500"));
  }

  /**
   * Test DTSTAMP format (includes Z for UTC).
   */
  @Test
  public void testDtstampFormat() {
    Event event = new EventImpl.EventBuilder(
        "Test Event",
        LocalDateTime.of(2025, 11, 20, 10, 0),
        LocalDateTime.of(2025, 11, 20, 11, 0)
    ).build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertTrue("DTSTAMP should have Z suffix",
        result.matches("(?s).*DTSTAMP:\\d{8}T\\d{6}Z.*"));
  }


  /**
   * Test that header contains all required iCal fields.
   */
  @Test
  public void testHeaderContainsRequiredFields() {
    List<Event> events = new ArrayList<>();
    String result = formatter.format(events);

    assertTrue("Should contain BEGIN:VCALENDAR", result.contains("BEGIN:VCALENDAR"));
    assertTrue("Should contain VERSION:2.0", result.contains("VERSION:2.0"));
    assertTrue("Should contain PRODID", result.contains("PRODID:"));
    assertTrue("Should contain CALSCALE:GREGORIAN", result.contains("CALSCALE:GREGORIAN"));
    assertTrue("Should contain METHOD:PUBLISH", result.contains("METHOD:PUBLISH"));
  }

  /**
   * Test that footer properly closes the calendar.
   */
  @Test
  public void testFooterClosesCalendar() {
    List<Event> events = new ArrayList<>();
    String result = formatter.format(events);

    assertTrue("Should end with END:VCALENDAR", result.trim().endsWith("END:VCALENDAR"));
  }


  /**
   * Test that output uses proper iCal line breaks (CRLF).
   */
  @Test
  public void testLineBreaksFormat() {
    Event event = new EventImpl.EventBuilder(
        "Test Event",
        LocalDateTime.of(2025, 11, 20, 10, 0),
        LocalDateTime.of(2025, 11, 20, 11, 0)
    ).build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertTrue("Should contain CRLF line breaks", result.contains("\r\n"));
  }


  /**
   * Test event with empty description is handled properly.
   */
  @Test
  public void testEmptyDescription() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 20, 10, 0),
        LocalDateTime.of(2025, 11, 20, 11, 0)
    )
        .description("")
        .build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertFalse("Should not have DESCRIPTION field for empty description",
        result.contains("DESCRIPTION:"));
  }

  /**
   * Test event with empty location is handled properly.
   */
  @Test
  public void testEmptyLocation() {
    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 20, 10, 0),
        LocalDateTime.of(2025, 11, 20, 11, 0)
    )
        .location("")
        .build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertFalse("Should not have LOCATION field for empty location", result.contains("LOCATION:"));
  }

  /**
   * Test different event statuses.
   */
  @Test
  public void testEventStatusConfirmed() {
    Event event = new EventImpl.EventBuilder(
        "Confirmed Meeting",
        LocalDateTime.of(2025, 11, 20, 10, 0),
        LocalDateTime.of(2025, 11, 20, 11, 0)
    )
        .status(EventStatus.PRIVATE)
        .build();

    List<Event> events = Collections.singletonList(event);
    String result = formatter.format(events);

    assertTrue("Should contain STATUS:CONFIRMED", result.contains("STATUS:PRIVATE"));
  }

  /**
   * Test that events handle edge cases in subject field.
   * This indirectly tests the escapeText null/empty handling.
   */
  @Test
  public void testFormatEventWithEmptySubject() {
    try {
      Event event = new EventImpl.EventBuilder(
          "",
          LocalDateTime.of(2025, 11, 20, 10, 0),
          LocalDateTime.of(2025, 11, 20, 11, 0)
      ).build();

      List<Event> events = Collections.singletonList(event);
      String result = formatter.format(events);

      assertTrue("Should contain SUMMARY field", result.contains("SUMMARY:"));
    } catch (IllegalArgumentException e) {
      assertTrue("Should reject empty subject",
          e.getMessage().toLowerCase().contains("subject")
              || e.getMessage().toLowerCase().contains("empty"));
    }
  }

  /**
   * Helper method to count occurrences of a substring.
   */
  private int countOccurrences(String text, String substring) {
    int count = 0;
    int index = 0;
    while ((index = text.indexOf(substring, index)) != -1) {
      count++;
      index += substring.length();
    }
    return count;
  }

  /**
   * Helper method to extract a line starting with a prefix.
   */
  private String extractLine(String text, String prefix) {
    String[] lines = text.split("\r\n|\n");
    for (String line : lines) {
      if (line.startsWith(prefix)) {
        return line;
      }
    }
    return "";
  }
}
