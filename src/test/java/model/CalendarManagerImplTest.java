package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for CalendarManagerImpl class.
 */
public class CalendarManagerImplTest {
  private CalendarManager calendarManager;
  private final String testCalName = "Work Calendar";
  private final String testTimezone = "America/New_York";
  private final LocalDateTime testStart = LocalDateTime.parse("2025-05-06T14:00:00");
  private final LocalDateTime testEnd = LocalDateTime.parse("2025-05-06T15:30:00");
  private final String testSubject = "Test Meeting";

  /**
   * Sets up a calendar manager before each test.
   */
  @Before
  public void setUp() {
    calendarManager = new CalendarManagerImpl();
  }

  @Test
  public void testCreateCalendar() {
    calendarManager.createCalendar(testCalName, testTimezone);
    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);

    assertNotNull(calendar);
    assertEquals(testCalName, calendar.getName());
    assertEquals(ZoneId.of(testTimezone), calendar.getZoneId());
  }

  @Test
  public void testCreateCalendarInvalidName() {
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.createCalendar(null, testTimezone));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.createCalendar("", testTimezone));
  }

  @Test
  public void testCreateCalendarInvalidTimezone() {
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.createCalendar(testCalName, null));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.createCalendar(testCalName, ""));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.createCalendar(testCalName, "Invalid/Timezone"));
  }

  @Test
  public void testCreateCalendarDuplicateName() {
    calendarManager.createCalendar(testCalName, testTimezone);
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.createCalendar(testCalName, "America/Los_Angeles"));
  }

  @Test
  public void testCreateMultipleCalendars() {
    String cal1 = "Work Calendar";
    String cal2 = "Personal Calendar";
    String cal3 = "Family Calendar";

    calendarManager.createCalendar(cal1, "America/New_York");
    calendarManager.createCalendar(cal2, "America/Los_Angeles");
    calendarManager.createCalendar(cal3, "Europe/London");

    TimezoneCalendar work = calendarManager.useCalendar(cal1);
    assertEquals(cal1, work.getName());
    assertEquals(ZoneId.of("America/New_York"), work.getZoneId());

    TimezoneCalendar personal = calendarManager.useCalendar(cal2);
    assertEquals(cal2, personal.getName());
    assertEquals(ZoneId.of("America/Los_Angeles"), personal.getZoneId());

    TimezoneCalendar family = calendarManager.useCalendar(cal3);
    assertEquals(cal3, family.getName());
    assertEquals(ZoneId.of("Europe/London"), family.getZoneId());
  }

  @Test
  public void testCreateCalendarWithVariousTimezones() {
    calendarManager.createCalendar("NY Calendar", "America/New_York");
    calendarManager.createCalendar("Paris Calendar", "Europe/Paris");
    calendarManager.createCalendar("Tokyo Calendar", "Asia/Tokyo");
    calendarManager.createCalendar("Sydney Calendar", "Australia/Sydney");
    calendarManager.createCalendar("Kolkata Calendar", "Asia/Kolkata");

    TimezoneCalendar nyCal = calendarManager.useCalendar("NY Calendar");
    assertEquals(ZoneId.of("America/New_York"), nyCal.getZoneId());

    TimezoneCalendar parisCal = calendarManager.useCalendar("Paris Calendar");
    assertEquals(ZoneId.of("Europe/Paris"), parisCal.getZoneId());

    TimezoneCalendar tokyoCal = calendarManager.useCalendar("Tokyo Calendar");
    assertEquals(ZoneId.of("Asia/Tokyo"), tokyoCal.getZoneId());

    TimezoneCalendar sydneyCal = calendarManager.useCalendar("Sydney Calendar");
    assertEquals(ZoneId.of("Australia/Sydney"), sydneyCal.getZoneId());

    TimezoneCalendar kolkataCal = calendarManager.useCalendar("Kolkata Calendar");
    assertEquals(ZoneId.of("Asia/Kolkata"), kolkataCal.getZoneId());
  }

  @Test
  public void testEditCalendarName() {
    calendarManager.createCalendar(testCalName, testTimezone);

    String newName = "Updated Work Calendar";
    calendarManager.editCalendar(testCalName, "name", newName);

    TimezoneCalendar calendar = calendarManager.useCalendar(newName);
    assertEquals(newName, calendar.getName());
    assertEquals(ZoneId.of(testTimezone), calendar.getZoneId());
  }

  @Test
  public void testEditCalendarNameToExistingName() {
    String cal1 = "Calendar 1";
    String cal2 = "Calendar 2";
    calendarManager.createCalendar(cal1, testTimezone);
    calendarManager.createCalendar(cal2, "America/Los_Angeles");

    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.editCalendar(cal1, "name", cal2));
  }

  @Test
  public void testEditCalendarTimezone() {
    calendarManager.createCalendar(testCalName, testTimezone);

    String newTimezone = "America/Los_Angeles";
    calendarManager.editCalendar(testCalName, "timezone", newTimezone);

    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);
    assertEquals(testCalName, calendar.getName());
    assertEquals(ZoneId.of(newTimezone), calendar.getZoneId());
  }

  @Test
  public void testEditCalendarInvalidProperty() {
    calendarManager.createCalendar(testCalName, testTimezone);

    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.editCalendar(testCalName, "invalid", null));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.editCalendar(testCalName, "invalid", ""));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.editCalendar(testCalName, null, "value"));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.editCalendar(testCalName, "", "value"));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.editCalendar(null, null, "value"));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.editCalendar("", null, "value"));

  }

  @Test
  public void testEditCalendarInvalidValue() {
    calendarManager.createCalendar(testCalName, testTimezone);

    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.editCalendar(testCalName, "name", null));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.editCalendar(testCalName, "name", ""));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.editCalendar(testCalName, "timezone", "Invalid/Zone"));
  }

  @Test
  public void testEditNonExistentCalendar() {
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.editCalendar("Nonexistent", "name", "New Name"));
  }

  @Test
  public void testUseCalendar() {
    calendarManager.createCalendar(testCalName, testTimezone);
    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);

    assertNotNull(calendar);
    assertEquals(testCalName, calendar.getName());
    assertEquals(ZoneId.of(testTimezone), calendar.getZoneId());
  }

  @Test
  public void testUseNonExistentCalendar() {
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.useCalendar("Nonexistent Calendar"));
  }

  @Test
  public void testUseCalendarInvalid() {
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.useCalendar(null));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.useCalendar(""));
  }

  @Test
  public void testCopyEventSameCalendar() {
    calendarManager.createCalendar(testCalName, testTimezone);
    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);

    calendar.createEvent(testSubject, testStart, testEnd);

    LocalDateTime targetDateTime = LocalDateTime.parse("2025-05-10T14:00:00");
    calendarManager.copyEvent(testCalName, testSubject, testStart,
        testCalName, targetDateTime);

    Event expectedOriginal = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    Event actualOriginal = calendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    assertEquals(expectedOriginal, actualOriginal);

    LocalDateTime targetEnd = LocalDateTime.parse("2025-05-10T15:30:00");
    Event expectedCopied =
        new EventImpl.EventBuilder(testSubject, targetDateTime, targetEnd).build();
    Event actualCopied = calendar.getEventsOnDate(targetDateTime.toLocalDate()).get(0);
    assertEquals(expectedCopied, actualCopied);
  }

  @Test
  public void testCopyEventDifferentCalendar() {
    String sourceCal = "Source Calendar";
    String targetCal = "Target Calendar";

    calendarManager.createCalendar(sourceCal, testTimezone);
    calendarManager.createCalendar(targetCal, testTimezone);

    TimezoneCalendar source = calendarManager.useCalendar(sourceCal);
    source.createEvent(testSubject, testStart, testEnd);

    LocalDateTime targetDateTime = LocalDateTime.parse("2025-05-10T14:00:00");
    LocalDateTime targetEndDateTime = LocalDateTime.parse("2025-05-10T15:30:00");
    calendarManager.copyEvent(sourceCal, testSubject, testStart,
        targetCal, targetDateTime);

    Event expectedSource = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    Event actualSource = source.getEventsOnDate(testStart.toLocalDate()).get(0);
    assertEquals(expectedSource, actualSource);

    TimezoneCalendar target = calendarManager.useCalendar(targetCal);
    Event expectedTarget = new EventImpl.EventBuilder(testSubject, targetDateTime,
        targetEndDateTime).build();
    Event actualTarget = target.getEventsOnDate(targetDateTime.toLocalDate()).get(0);
    assertEquals(expectedTarget, actualTarget);
  }

  @Test
  public void testCopyEventWithTimezoneConversion() {
    String estCal = "EST Calendar";
    String pstCal = "PST Calendar";

    calendarManager.createCalendar(estCal, "America/New_York");
    calendarManager.createCalendar(pstCal, "America/Los_Angeles");

    TimezoneCalendar estCalendar = calendarManager.useCalendar(estCal);
    LocalDateTime estStart = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime estEnd = LocalDateTime.parse("2025-05-06T15:00:00");
    estCalendar.createEvent(testSubject, estStart, estEnd);

    LocalDateTime pstTargetStart = LocalDateTime.parse("2025-05-10T11:00:00");
    LocalDateTime pstTargetEnd = LocalDateTime.parse("2025-05-10T12:00:00");
    calendarManager.copyEvent(estCal, testSubject, estStart,
        pstCal, pstTargetStart);

    Event expectedEst = new EventImpl.EventBuilder(testSubject, estStart, estEnd).build();
    Event actualEst = estCalendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0);
    assertEquals(expectedEst, actualEst);

    TimezoneCalendar pstCalendar = calendarManager.useCalendar(pstCal);
    Event expectedPst =
        new EventImpl.EventBuilder(testSubject, pstTargetStart, pstTargetEnd).build();
    Event actualPst = pstCalendar.getEventsOnDate(LocalDate.parse("2025-05-10")).get(0);
    assertEquals(expectedPst, actualPst);
  }

  @Test
  public void testCopyEventWithProperties() {
    calendarManager.createCalendar(testCalName, testTimezone);
    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);

    Event eventWithProps = new EventImpl.EventBuilder(testSubject, testStart, testEnd)
        .description("Important meeting")
        .location("Conference Room A")
        .status(EventStatus.PRIVATE)
        .build();
    calendar.addEvent(eventWithProps);

    LocalDateTime targetDateTime = LocalDateTime.parse("2025-05-10T14:00:00");
    LocalDateTime targetEndDateTime = LocalDateTime.parse("2025-05-10T15:30:00");
    calendarManager.copyEvent(testCalName, testSubject, testStart,
        testCalName, targetDateTime);

    Event expectedOriginal = new EventImpl.EventBuilder(testSubject, testStart, testEnd)
        .description("Important meeting")
        .location("Conference Room A")
        .status(EventStatus.PRIVATE)
        .build();
    Event actualOriginal = calendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    assertEquals(expectedOriginal, actualOriginal);

    Event expectedCopied =
        new EventImpl.EventBuilder(testSubject, targetDateTime, targetEndDateTime)
            .description("Important meeting")
            .location("Conference Room A")
            .status(EventStatus.PRIVATE)
            .build();
    Event actualCopied = calendar.getEventsOnDate(targetDateTime.toLocalDate()).get(0);
    assertEquals(expectedCopied, actualCopied);
  }

  @Test
  public void testCopyEventInvalid() {
    calendarManager.createCalendar(testCalName, testTimezone);
    LocalDateTime targetDateTime = LocalDateTime.parse("2025-05-10T14:00:00");

    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEvent(null, testSubject, testStart,
            testCalName, targetDateTime));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEvent(testCalName, null, testStart,
            testCalName, targetDateTime));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEvent(testCalName, testSubject, null,
            testCalName, targetDateTime));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEvent(testCalName, testSubject, testStart,
            null, targetDateTime));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEvent(testCalName, testSubject, testStart,
            testCalName, null));
  }

  @Test
  public void testCopyEventNonExistentCalendar() {
    calendarManager.createCalendar(testCalName, testTimezone);
    LocalDateTime targetDateTime = LocalDateTime.parse("2025-05-10T14:00:00");

    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEvent("Nonexistent", testSubject, testStart,
            testCalName, targetDateTime));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEvent(testCalName, testSubject, testStart,
            "Nonexistent", targetDateTime));
  }

  @Test
  public void testCopyEventNonExistentEvent() {
    calendarManager.createCalendar(testCalName, testTimezone);
    LocalDateTime targetDateTime = LocalDateTime.parse("2025-05-10T14:00:00");

    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEvent(testCalName, "Nonexistent Event", testStart,
            testCalName, targetDateTime));
  }

  @Test
  public void testCopyEventsOnDate() {
    calendarManager.createCalendar(testCalName, testTimezone);
    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);

    LocalDate sourceDate = LocalDate.parse("2025-05-06");
    LocalDateTime meeting1Start = LocalDateTime.parse("2025-05-06T09:00:00");
    LocalDateTime meeting1End = LocalDateTime.parse("2025-05-06T10:00:00");
    LocalDateTime meeting2Start = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime meeting2End = LocalDateTime.parse("2025-05-06T15:00:00");

    calendar.createEvent("Meeting 1", meeting1Start, meeting1End);
    calendar.createEvent("Meeting 2", meeting2Start, meeting2End);

    LocalDate targetDate = LocalDate.parse("2025-05-20");
    int copiedCount = calendarManager.copyEventsOnDate(testCalName, sourceDate,
        testCalName, targetDate);

    assertEquals(2, copiedCount);

    Event expectedSourceMeeting1 = new EventImpl.EventBuilder("Meeting 1", meeting1Start,
        meeting1End).build();
    Event actualSourceMeeting1 = calendar.getEventsOnDate(sourceDate).get(0);
    assertEquals(expectedSourceMeeting1, actualSourceMeeting1);

    Event expectedSourceMeeting2 = new EventImpl.EventBuilder("Meeting 2", meeting2Start,
        meeting2End).build();
    Event actualSourceMeeting2 = calendar.getEventsOnDate(sourceDate).get(1);
    assertEquals(expectedSourceMeeting2, actualSourceMeeting2);

    Event expectedTargetMeeting1 = new EventImpl.EventBuilder("Meeting 1",
        LocalDateTime.parse("2025-05-20T09:00:00"),
        LocalDateTime.parse("2025-05-20T10:00:00")).build();
    Event actualTargetMeeting1 = calendar.getEventsOnDate(targetDate).get(0);
    assertEquals(expectedTargetMeeting1, actualTargetMeeting1);

    Event expectedTargetMeeting2 = new EventImpl.EventBuilder("Meeting 2",
        LocalDateTime.parse("2025-05-20T14:00:00"),
        LocalDateTime.parse("2025-05-20T15:00:00")).build();
    Event actualTargetMeeting2 = calendar.getEventsOnDate(targetDate).get(1);
    assertEquals(expectedTargetMeeting2, actualTargetMeeting2);
  }

  @Test
  public void testCopyEventsOnDateDifferentCalendars() {
    String sourceCal = "Source Calendar";
    String targetCal = "Target Calendar";

    calendarManager.createCalendar(sourceCal, testTimezone);
    calendarManager.createCalendar(targetCal, testTimezone);

    TimezoneCalendar source = calendarManager.useCalendar(sourceCal);
    LocalDate sourceDate = LocalDate.parse("2025-05-06");
    LocalDateTime event1Start = LocalDateTime.parse("2025-05-06T10:00:00");
    LocalDateTime event1End = LocalDateTime.parse("2025-05-06T11:00:00");
    LocalDateTime event2Start = LocalDateTime.parse("2025-05-06T15:00:00");
    LocalDateTime event2End = LocalDateTime.parse("2025-05-06T16:00:00");

    source.createEvent("Event 1", event1Start, event1End);
    source.createEvent("Event 2", event2Start, event2End);

    LocalDate targetDate = LocalDate.parse("2025-06-01");
    int copiedCount = calendarManager.copyEventsOnDate(sourceCal, sourceDate,
        targetCal, targetDate);

    assertEquals(2, copiedCount);

    Event expectedSourceEvent1 =
        new EventImpl.EventBuilder("Event 1", event1Start, event1End).build();
    Event actualSourceEvent1 = source.getEventsOnDate(sourceDate).get(0);
    assertEquals(expectedSourceEvent1, actualSourceEvent1);

    Event expectedSourceEvent2 =
        new EventImpl.EventBuilder("Event 2", event2Start, event2End).build();
    Event actualSourceEvent2 = source.getEventsOnDate(sourceDate).get(1);
    assertEquals(expectedSourceEvent2, actualSourceEvent2);

    TimezoneCalendar target = calendarManager.useCalendar(targetCal);
    Event expectedTargetEvent1 = new EventImpl.EventBuilder("Event 1",
        LocalDateTime.parse("2025-06-01T10:00:00"),
        LocalDateTime.parse("2025-06-01T11:00:00")).build();
    Event actualTargetEvent1 = target.getEventsOnDate(targetDate).get(0);
    assertEquals(expectedTargetEvent1, actualTargetEvent1);

    Event expectedTargetEvent2 = new EventImpl.EventBuilder("Event 2",
        LocalDateTime.parse("2025-06-01T15:00:00"),
        LocalDateTime.parse("2025-06-01T16:00:00")).build();
    Event actualTargetEvent2 = target.getEventsOnDate(targetDate).get(1);
    assertEquals(expectedTargetEvent2, actualTargetEvent2);
  }

  @Test
  public void testCopyEventsOnDateWithTimezoneConversion() {
    String estCal = "EST Calendar";
    String pstCal = "PST Calendar";

    calendarManager.createCalendar(estCal, "America/New_York");
    calendarManager.createCalendar(pstCal, "America/Los_Angeles");

    TimezoneCalendar estCalendar = calendarManager.useCalendar(estCal);
    LocalDate sourceDate = LocalDate.parse("2025-05-06");
    LocalDateTime morning = LocalDateTime.parse("2025-05-06T09:00:00");
    LocalDateTime morningEnd = LocalDateTime.parse("2025-05-06T10:00:00");
    LocalDateTime afternoon = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime afternoonEnd = LocalDateTime.parse("2025-05-06T15:00:00");

    estCalendar.createEvent("Morning Meeting", morning, morningEnd);
    estCalendar.createEvent("Afternoon Meeting", afternoon, afternoonEnd);

    LocalDate targetDate = LocalDate.parse("2025-06-01");
    int copiedCount = calendarManager.copyEventsOnDate(estCal, sourceDate,
        pstCal, targetDate);

    assertEquals(2, copiedCount);

    Event expectedEstMorning = new EventImpl.EventBuilder("Morning Meeting", morning,
        morningEnd).build();
    Event actualEstMorning = estCalendar.getEventsOnDate(sourceDate).get(0);
    assertEquals(expectedEstMorning, actualEstMorning);

    Event expectedEstAfternoon = new EventImpl.EventBuilder("Afternoon Meeting", afternoon,
        afternoonEnd).build();
    Event actualEstAfternoon = estCalendar.getEventsOnDate(sourceDate).get(1);
    assertEquals(expectedEstAfternoon, actualEstAfternoon);

    TimezoneCalendar pstCalendar = calendarManager.useCalendar(pstCal);
    Event expectedPstMorning = new EventImpl.EventBuilder("Morning Meeting",
        LocalDateTime.parse("2025-06-01T06:00:00"),
        LocalDateTime.parse("2025-06-01T07:00:00")).build();
    Event actualPstMorning = pstCalendar.getEventsOnDate(targetDate).get(0);
    assertEquals(expectedPstMorning, actualPstMorning);

    Event expectedPstAfternoon = new EventImpl.EventBuilder("Afternoon Meeting",
        LocalDateTime.parse("2025-06-01T11:00:00"),
        LocalDateTime.parse("2025-06-01T12:00:00")).build();
    Event actualPstAfternoon = pstCalendar.getEventsOnDate(targetDate).get(1);
    assertEquals(expectedPstAfternoon, actualPstAfternoon);
  }

  @Test
  public void testCopyEventsOnDateNoEvents() {
    calendarManager.createCalendar(testCalName, testTimezone);

    LocalDate sourceDate = LocalDate.parse("2025-05-06");
    LocalDate targetDate = LocalDate.parse("2025-05-20");

    int copiedCount = calendarManager.copyEventsOnDate(testCalName, sourceDate,
        testCalName, targetDate);

    assertEquals(0, copiedCount);
  }

  @Test
  public void testCopyEventsOnDateSkipsDuplicateInTarget() {
    String sourceCal = "Source Calendar";
    String targetCal = "Target Calendar";

    calendarManager.createCalendar(sourceCal, testTimezone);
    calendarManager.createCalendar(targetCal, testTimezone);

    TimezoneCalendar source = calendarManager.useCalendar(sourceCal);
    LocalDateTime event1Start = LocalDateTime.parse("2025-05-06T09:00:00");
    LocalDateTime event1End = LocalDateTime.parse("2025-05-06T10:00:00");
    LocalDateTime event2Start = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime event2End = LocalDateTime.parse("2025-05-06T15:00:00");
    LocalDateTime event3Start = LocalDateTime.parse("2025-05-06T16:00:00");
    LocalDateTime event3End = LocalDateTime.parse("2025-05-06T17:00:00");

    source.createEvent("Morning Standup", event1Start, event1End);
    source.createEvent("Team Review", event2Start, event2End);
    source.createEvent("Evening Sync", event3Start, event3End);

    TimezoneCalendar target = calendarManager.useCalendar(targetCal);
    LocalDate targetDate = LocalDate.parse("2025-06-10");
    LocalDateTime targetEvent2Start = LocalDateTime.parse("2025-06-10T14:00:00");
    LocalDateTime targetEvent2End = LocalDateTime.parse("2025-06-10T15:00:00");
    target.createEvent("Team Review", targetEvent2Start, targetEvent2End);

    LocalDate sourceDate = LocalDate.parse("2025-05-06");
    int copiedCount = calendarManager.copyEventsOnDate(sourceCal, sourceDate,
        targetCal, targetDate);

    assertEquals(2, copiedCount);

    Event expectedSourceEvent1 = new EventImpl.EventBuilder("Morning Standup", event1Start,
        event1End).build();
    Event actualSourceEvent1 = source.getEventsOnDate(sourceDate).get(0);
    assertEquals(expectedSourceEvent1, actualSourceEvent1);

    Event expectedSourceEvent2 = new EventImpl.EventBuilder("Team Review", event2Start,
        event2End).build();
    Event actualSourceEvent2 = source.getEventsOnDate(sourceDate).get(1);
    assertEquals(expectedSourceEvent2, actualSourceEvent2);

    Event expectedSourceEvent3 = new EventImpl.EventBuilder("Evening Sync", event3Start,
        event3End).build();
    Event actualSourceEvent3 = source.getEventsOnDate(sourceDate).get(2);
    assertEquals(expectedSourceEvent3, actualSourceEvent3);

    List<Event> targetEvents = target.getEventsOnDate(targetDate);
    assertEquals(3, targetEvents.size());

    Event expectedTargetEvent1 = new EventImpl.EventBuilder("Morning Standup",
        LocalDateTime.parse("2025-06-10T09:00:00"),
        LocalDateTime.parse("2025-06-10T10:00:00")).build();
    Event actualTargetEvent1 = targetEvents.get(0);
    assertEquals(expectedTargetEvent1, actualTargetEvent1);

    Event expectedTargetEvent2 = new EventImpl.EventBuilder("Team Review",
        targetEvent2Start, targetEvent2End).build();
    Event actualTargetEvent2 = targetEvents.get(1);
    assertEquals(expectedTargetEvent2, actualTargetEvent2);

    Event expectedTargetEvent3 = new EventImpl.EventBuilder("Evening Sync",
        LocalDateTime.parse("2025-06-10T16:00:00"),
        LocalDateTime.parse("2025-06-10T17:00:00")).build();
    Event actualTargetEvent3 = targetEvents.get(2);
    assertEquals(expectedTargetEvent3, actualTargetEvent3);
  }

  @Test
  public void testCopyEventsOnDateInvalid() {
    calendarManager.createCalendar(testCalName, testTimezone);
    LocalDate date = LocalDate.parse("2025-05-06");

    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEventsOnDate(null, date, testCalName, date));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEventsOnDate(testCalName, null, testCalName, date));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEventsOnDate(testCalName, date, null, date));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEventsOnDate(testCalName, date, testCalName, null));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEventsOnDate("hey", date, testCalName, date));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEventsOnDate(testCalName, date, "hey", date));
  }

  @Test
  public void testCopyEventsBetweenDates() {
    calendarManager.createCalendar(testCalName, testTimezone);
    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);

    LocalDateTime event1Start = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime event1End = LocalDateTime.parse("2025-05-05T11:00:00");
    LocalDateTime event2Start = LocalDateTime.parse("2025-05-07T14:00:00");
    LocalDateTime event2End = LocalDateTime.parse("2025-05-07T15:00:00");
    LocalDateTime event3Start = LocalDateTime.parse("2025-05-10T09:00:00");
    LocalDateTime event3End = LocalDateTime.parse("2025-05-10T10:00:00");

    calendar.createEvent("Event 1", event1Start, event1End);
    calendar.createEvent("Event 2", event2Start, event2End);
    calendar.createEvent("Event 3", event3Start, event3End);

    LocalDate sourceStart = LocalDate.parse("2025-05-05");
    LocalDate sourceEnd = LocalDate.parse("2025-05-09");
    LocalDate targetStart = LocalDate.parse("2025-06-01");

    int copiedCount = calendarManager.copyEventsBetweenDates(testCalName,
        sourceStart, sourceEnd, testCalName, targetStart);

    assertEquals(2, copiedCount);

    Event expectedOriginalEvent1 = new EventImpl.EventBuilder("Event 1", event1Start,
        event1End).build();
    Event actualOriginalEvent1 = calendar.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    assertEquals(expectedOriginalEvent1, actualOriginalEvent1);

    Event expectedOriginalEvent2 = new EventImpl.EventBuilder("Event 2", event2Start,
        event2End).build();
    Event actualOriginalEvent2 = calendar.getEventsOnDate(LocalDate.parse("2025-05-07")).get(0);
    assertEquals(expectedOriginalEvent2, actualOriginalEvent2);

    Event expectedCopiedEvent1 = new EventImpl.EventBuilder("Event 1",
        LocalDateTime.parse("2025-06-01T10:00:00"),
        LocalDateTime.parse("2025-06-01T11:00:00")).build();
    Event actualCopiedEvent1 = calendar.getEventsOnDate(LocalDate.parse("2025-06-01")).get(0);
    assertEquals(expectedCopiedEvent1, actualCopiedEvent1);

    Event expectedCopiedEvent2 = new EventImpl.EventBuilder("Event 2",
        LocalDateTime.parse("2025-06-03T14:00:00"),
        LocalDateTime.parse("2025-06-03T15:00:00")).build();
    Event actualCopiedEvent2 = calendar.getEventsOnDate(LocalDate.parse("2025-06-03")).get(0);
    assertEquals(expectedCopiedEvent2, actualCopiedEvent2);
  }

  @Test
  public void testCopyEventsBetweenDatesDifferentCalendars() {
    String sourceCal = "Source Calendar";
    String targetCal = "Target Calendar";

    calendarManager.createCalendar(sourceCal, testTimezone);
    calendarManager.createCalendar(targetCal, testTimezone);

    TimezoneCalendar source = calendarManager.useCalendar(sourceCal);
    LocalDateTime week1Start = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime week1End = LocalDateTime.parse("2025-05-05T11:00:00");
    LocalDateTime week2Start = LocalDateTime.parse("2025-05-12T10:00:00");
    LocalDateTime week2End = LocalDateTime.parse("2025-05-12T11:00:00");
    LocalDateTime week3Start = LocalDateTime.parse("2025-05-19T10:00:00");
    LocalDateTime week3End = LocalDateTime.parse("2025-05-19T11:00:00");

    source.createEvent("Week 1", week1Start, week1End);
    source.createEvent("Week 2", week2Start, week2End);
    source.createEvent("Week 3", week3Start, week3End);

    LocalDate sourceStart = LocalDate.parse("2025-05-01");
    LocalDate sourceEnd = LocalDate.parse("2025-05-15");
    LocalDate targetStart = LocalDate.parse("2025-06-01");

    int copiedCount = calendarManager.copyEventsBetweenDates(sourceCal,
        sourceStart, sourceEnd, targetCal, targetStart);

    assertEquals(2, copiedCount);

    Event expectedSourceWeek1 = new EventImpl.EventBuilder("Week 1", week1Start, week1End).build();
    Event actualSourceWeek1 = source.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    assertEquals(expectedSourceWeek1, actualSourceWeek1);

    Event expectedSourceWeek2 = new EventImpl.EventBuilder("Week 2", week2Start, week2End).build();
    Event actualSourceWeek2 = source.getEventsOnDate(LocalDate.parse("2025-05-12")).get(0);
    assertEquals(expectedSourceWeek2, actualSourceWeek2);

    TimezoneCalendar target = calendarManager.useCalendar(targetCal);
    Event expectedTargetWeek1 = new EventImpl.EventBuilder("Week 1",
        LocalDateTime.parse("2025-06-05T10:00:00"),
        LocalDateTime.parse("2025-06-05T11:00:00")).build();
    Event actualTargetWeek1 = target.getEventsOnDate(LocalDate.parse("2025-06-05")).get(0);
    assertEquals(expectedTargetWeek1, actualTargetWeek1);

    Event expectedTargetWeek2 = new EventImpl.EventBuilder("Week 2",
        LocalDateTime.parse("2025-06-12T10:00:00"),
        LocalDateTime.parse("2025-06-12T11:00:00")).build();
    Event actualTargetWeek2 = target.getEventsOnDate(LocalDate.parse("2025-06-12")).get(0);
    assertEquals(expectedTargetWeek2, actualTargetWeek2);
  }

  @Test
  public void testCopyEventsBetweenDatesWithSeries() {
    calendarManager.createCalendar(testCalName, testTimezone);
    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);

    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.WEDNESDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-05T11:00:00");
    calendar.createEventSeriesRepeatTimesN("Weekly Meeting", seriesStart,
        seriesEnd, repeatDays, 6);

    LocalDate sourceStart = LocalDate.parse("2025-05-05");
    LocalDate sourceEnd = LocalDate.parse("2025-05-14");
    LocalDate targetStart = LocalDate.parse("2025-06-02");

    int copiedCount = calendarManager.copyEventsBetweenDates(testCalName,
        sourceStart, sourceEnd, testCalName, targetStart);

    assertEquals(4, copiedCount);

    Event expectedOriginalMay5 = new EventImpl.EventBuilder("Weekly Meeting",
        LocalDateTime.parse("2025-05-05T10:00:00"),
        LocalDateTime.parse("2025-05-05T11:00:00")).build();
    Event actualOriginalMay5 = calendar.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    assertEquals(expectedOriginalMay5, actualOriginalMay5);

    Event expectedCopiedJune2 = new EventImpl.EventBuilder("Weekly Meeting",
        LocalDateTime.parse("2025-06-02T10:00:00"),
        LocalDateTime.parse("2025-06-02T11:00:00")).build();
    Event actualCopiedJune2 = calendar.getEventsOnDate(LocalDate.parse("2025-06-02")).get(0);
    assertEquals(expectedCopiedJune2, actualCopiedJune2);

    Event expectedCopiedJune4 = new EventImpl.EventBuilder("Weekly Meeting",
        LocalDateTime.parse("2025-06-04T10:00:00"),
        LocalDateTime.parse("2025-06-04T11:00:00")).build();
    Event actualCopiedJune4 = calendar.getEventsOnDate(LocalDate.parse("2025-06-04")).get(0);
    assertEquals(expectedCopiedJune4, actualCopiedJune4);
  }

  @Test
  public void testCopyEventsBetweenDatesNoEvents() {
    calendarManager.createCalendar(testCalName, testTimezone);

    LocalDate sourceStart = LocalDate.parse("2025-05-01");
    LocalDate sourceEnd = LocalDate.parse("2025-05-31");
    LocalDate targetStart = LocalDate.parse("2025-06-01");

    int copiedCount = calendarManager.copyEventsBetweenDates(testCalName,
        sourceStart, sourceEnd, testCalName, targetStart);

    assertEquals(0, copiedCount);
  }

  @Test
  public void testCopyEventsBetweenDatesSkipsDuplicateInTarget() {
    String sourceCal = "Source Calendar";
    String targetCal = "Target Calendar";

    calendarManager.createCalendar(sourceCal, testTimezone);
    calendarManager.createCalendar(targetCal, testTimezone);

    TimezoneCalendar source = calendarManager.useCalendar(sourceCal);
    LocalDateTime event1Start = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime event1End = LocalDateTime.parse("2025-05-05T11:00:00");
    LocalDateTime event2Start = LocalDateTime.parse("2025-05-10T14:00:00");
    LocalDateTime event2End = LocalDateTime.parse("2025-05-10T15:00:00");
    LocalDateTime event3Start = LocalDateTime.parse("2025-05-15T09:00:00");
    LocalDateTime event3End = LocalDateTime.parse("2025-05-15T10:00:00");

    source.createEvent("Week 1 Meeting", event1Start, event1End);
    source.createEvent("Week 2 Review", event2Start, event2End);
    source.createEvent("Week 3 Planning", event3Start, event3End);

    TimezoneCalendar target = calendarManager.useCalendar(targetCal);
    LocalDateTime targetExistingStart = LocalDateTime.parse("2025-06-10T14:00:00");
    LocalDateTime targetExistingEnd = LocalDateTime.parse("2025-06-10T15:00:00");
    target.createEvent("Week 2 Review", targetExistingStart, targetExistingEnd);

    LocalDate sourceStart = LocalDate.parse("2025-05-01");
    LocalDate sourceEnd = LocalDate.parse("2025-05-18");
    LocalDate targetStart = LocalDate.parse("2025-06-01");

    int copiedCount = calendarManager.copyEventsBetweenDates(sourceCal, sourceStart,
        sourceEnd, targetCal, targetStart);

    assertEquals(2, copiedCount);

    Event expectedSourceEvent1 = new EventImpl.EventBuilder("Week 1 Meeting", event1Start,
        event1End).build();
    Event actualSourceEvent1 = source.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    assertEquals(expectedSourceEvent1, actualSourceEvent1);

    Event expectedSourceEvent2 = new EventImpl.EventBuilder("Week 2 Review", event2Start,
        event2End).build();
    Event actualSourceEvent2 = source.getEventsOnDate(LocalDate.parse("2025-05-10")).get(0);
    assertEquals(expectedSourceEvent2, actualSourceEvent2);

    Event expectedSourceEvent3 = new EventImpl.EventBuilder("Week 3 Planning", event3Start,
        event3End).build();
    Event actualSourceEvent3 = source.getEventsOnDate(LocalDate.parse("2025-05-15")).get(0);
    assertEquals(expectedSourceEvent3, actualSourceEvent3);

    Event expectedTargetExisting = new EventImpl.EventBuilder("Week 2 Review",
        targetExistingStart, targetExistingEnd).build();
    Event actualTargetExisting = target.getEventsOnDate(LocalDate.parse("2025-06-10")).get(0);
    assertEquals(expectedTargetExisting, actualTargetExisting);

    Event expectedTargetCopied1 = new EventImpl.EventBuilder("Week 1 Meeting",
        LocalDateTime.parse("2025-06-05T10:00:00"),
        LocalDateTime.parse("2025-06-05T11:00:00")).build();
    Event actualTargetCopied1 = target.getEventsOnDate(LocalDate.parse("2025-06-05")).get(0);
    assertEquals(expectedTargetCopied1, actualTargetCopied1);

    Event expectedTargetCopied3 = new EventImpl.EventBuilder("Week 3 Planning",
        LocalDateTime.parse("2025-06-15T09:00:00"),
        LocalDateTime.parse("2025-06-15T10:00:00")).build();
    Event actualTargetCopied3 = target.getEventsOnDate(LocalDate.parse("2025-06-15")).get(0);
    assertEquals(expectedTargetCopied3, actualTargetCopied3);
  }

  @Test
  public void testCopyEventsBetweenDatesSkipsEntireSeriesIfOneEventExists() {
    String sourceCal = "Source Calendar";
    String targetCal = "Target Calendar";

    calendarManager.createCalendar(sourceCal, testTimezone);
    calendarManager.createCalendar(targetCal, testTimezone);

    TimezoneCalendar source = calendarManager.useCalendar(sourceCal);

    LocalDateTime singleEventStart = LocalDateTime.parse("2025-05-03T09:00:00");
    LocalDateTime singleEventEnd = LocalDateTime.parse("2025-05-03T10:00:00");
    source.createEvent("Kickoff Meeting", singleEventStart, singleEventEnd);

    Set<DayOfWeek> series1Days = new HashSet<>();
    series1Days.add(DayOfWeek.MONDAY);
    series1Days.add(DayOfWeek.WEDNESDAY);
    LocalDateTime series1Start = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime series1End = LocalDateTime.parse("2025-05-05T11:00:00");
    source.createEventSeriesRepeatTimesN("Daily Standup", series1Start, series1End,
        series1Days, 4);

    Set<DayOfWeek> series2Days = new HashSet<>();
    series2Days.add(DayOfWeek.FRIDAY);
    LocalDateTime series2Start = LocalDateTime.parse("2025-05-09T14:00:00");
    LocalDateTime series2End = LocalDateTime.parse("2025-05-09T15:00:00");
    source.createEventSeriesRepeatTimesN("Weekly Review", series2Start, series2End,
        series2Days, 3);

    TimezoneCalendar target = calendarManager.useCalendar(targetCal);
    LocalDateTime targetExistingStart = LocalDateTime.parse("2025-06-12T10:00:00");
    LocalDateTime targetExistingEnd = LocalDateTime.parse("2025-06-12T11:00:00");
    target.createEvent("Daily Standup", targetExistingStart, targetExistingEnd);

    LocalDate sourceStart = LocalDate.parse("2025-05-01");
    LocalDate sourceEnd = LocalDate.parse("2025-05-25");
    LocalDate targetStart = LocalDate.parse("2025-06-01");

    int copiedCount = calendarManager.copyEventsBetweenDates(sourceCal, sourceStart,
        sourceEnd, targetCal, targetStart);

    assertEquals(4, copiedCount);

    Event expectedSourceSingle = new EventImpl.EventBuilder("Kickoff Meeting",
        singleEventStart, singleEventEnd).build();
    Event actualSourceSingle = source.getEventsOnDate(LocalDate.parse("2025-05-03")).get(0);
    assertEquals(expectedSourceSingle, actualSourceSingle);

    Event expectedSourceSeries1Event1 = new EventImpl.EventBuilder("Daily Standup",
        LocalDateTime.parse("2025-05-05T10:00:00"),
        LocalDateTime.parse("2025-05-05T11:00:00")).build();
    Event actualSourceSeries1Event1 = source.getEventsOnDate(LocalDate.parse("2025-05-05"))
        .get(0);
    assertEquals(expectedSourceSeries1Event1, actualSourceSeries1Event1);

    Event expectedSourceSeries2Event1 = new EventImpl.EventBuilder("Weekly Review",
        LocalDateTime.parse("2025-05-09T14:00:00"),
        LocalDateTime.parse("2025-05-09T15:00:00")).build();
    Event actualSourceSeries2Event1 = source.getEventsOnDate(LocalDate.parse("2025-05-09"))
        .get(0);
    assertEquals(expectedSourceSeries2Event1, actualSourceSeries2Event1);

    Event expectedTargetExisting = new EventImpl.EventBuilder("Daily Standup",
        targetExistingStart, targetExistingEnd).build();
    Event actualTargetExisting = target.getEventsOnDate(LocalDate.parse("2025-06-12")).get(0);
    assertEquals(expectedTargetExisting, actualTargetExisting);

    Event expectedTargetSingle = new EventImpl.EventBuilder("Kickoff Meeting",
        LocalDateTime.parse("2025-06-03T09:00:00"),
        LocalDateTime.parse("2025-06-03T10:00:00")).build();
    Event actualTargetSingle = target.getEventsOnDate(LocalDate.parse("2025-06-03")).get(0);
    assertEquals(expectedTargetSingle, actualTargetSingle);

    Event expectedTargetSeries2Event1 = new EventImpl.EventBuilder("Weekly Review",
        LocalDateTime.parse("2025-06-09T14:00:00"),
        LocalDateTime.parse("2025-06-09T15:00:00")).build();
    Event actualTargetSeries2Event1 = target.getEventsOnDate(LocalDate.parse("2025-06-09"))
        .get(0);
    assertEquals(expectedTargetSeries2Event1, actualTargetSeries2Event1);

    Event expectedTargetSeries2Event2 = new EventImpl.EventBuilder("Weekly Review",
        LocalDateTime.parse("2025-06-16T14:00:00"),
        LocalDateTime.parse("2025-06-16T15:00:00")).build();
    Event actualTargetSeries2Event2 = target.getEventsOnDate(LocalDate.parse("2025-06-16"))
        .get(0);
    assertEquals(expectedTargetSeries2Event2, actualTargetSeries2Event2);

    Event expectedTargetSeries2Event3 = new EventImpl.EventBuilder("Weekly Review",
        LocalDateTime.parse("2025-06-23T14:00:00"),
        LocalDateTime.parse("2025-06-23T15:00:00")).build();
    Event actualTargetSeries2Event3 = target.getEventsOnDate(LocalDate.parse("2025-06-23"))
        .get(0);
    assertEquals(expectedTargetSeries2Event3, actualTargetSeries2Event3);

    List<Event> june9Events = target.getEventsOnDate(LocalDate.parse("2025-06-09"));
    assertEquals(1, june9Events.size());

    List<Event> june12Events = target.getEventsOnDate(LocalDate.parse("2025-06-12"));
    assertEquals(1, june12Events.size());
  }

  @Test
  public void testCopyEventsBetweenDatesInvalid() {
    calendarManager.createCalendar(testCalName, testTimezone);
    LocalDate start = LocalDate.parse("2025-05-01");
    LocalDate end = LocalDate.parse("2025-05-31");

    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEventsBetweenDates(null, start, end, testCalName, start));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEventsBetweenDates(testCalName, null, end, testCalName, start));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEventsBetweenDates(testCalName, start, null, testCalName, start));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEventsBetweenDates(testCalName, start, end, null, start));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEventsBetweenDates(testCalName, start, end, testCalName, null));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEventsBetweenDates("hey", start, end, testCalName, start));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEventsBetweenDates(testCalName, start, end, "hey", start));
  }

  @Test
  public void testCopyEventsBetweenDatesInvalidRange() {
    calendarManager.createCalendar(testCalName, testTimezone);

    LocalDate start = LocalDate.parse("2025-05-31");
    LocalDate end = LocalDate.parse("2025-05-01");
    LocalDate target = LocalDate.parse("2025-06-01");

    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEventsBetweenDates(testCalName, start, end, testCalName, target));
  }

  @Test
  public void testCalendarIndependence() {
    String cal1 = "Calendar 1";
    String cal2 = "Calendar 2";

    calendarManager.createCalendar(cal1, testTimezone);
    calendarManager.createCalendar(cal2, testTimezone);

    TimezoneCalendar calendar1 = calendarManager.useCalendar(cal1);
    TimezoneCalendar calendar2 = calendarManager.useCalendar(cal2);

    calendar1.createEvent(testSubject, testStart, testEnd);

    Event expectedCal1Event = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    Event actualCal1Event = calendar1.getEventsOnDate(testStart.toLocalDate()).get(0);
    assertEquals(expectedCal1Event, actualCal1Event);

    List<Event> cal2Events = calendar2.getEventsOnDate(testStart.toLocalDate());
    assertEquals(0, cal2Events.size());
  }

  @Test
  public void testEditCalendarPreservesEvents() {
    calendarManager.createCalendar(testCalName, testTimezone);
    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);

    calendar.createEvent(testSubject, testStart, testEnd);

    Event expectedBeforeRename =
        new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    Event actualBeforeRename = calendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    assertEquals(expectedBeforeRename, actualBeforeRename);

    String newName = "Renamed Calendar";
    calendarManager.editCalendar(testCalName, "name", newName);

    TimezoneCalendar renamedCalendar = calendarManager.useCalendar(newName);
    Event expectedAfterRename = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    Event actualAfterRename = renamedCalendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    assertEquals(expectedAfterRename, actualAfterRename);
  }

  @Test
  public void testEditTimezonePreservesEventsWithConversion() {
    calendarManager.createCalendar(testCalName, testTimezone);
    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);

    LocalDateTime nyStart = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime nyEnd = LocalDateTime.parse("2025-05-06T15:00:00");
    calendar.createEvent(testSubject, nyStart, nyEnd);

    Event expectedNy = new EventImpl.EventBuilder(testSubject, nyStart, nyEnd).build();
    Event actualNy = calendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0);
    assertEquals(expectedNy, actualNy);

    calendarManager.editCalendar(testCalName, "timezone", "America/Los_Angeles");

    TimezoneCalendar updatedCalendar = calendarManager.useCalendar(testCalName);
    Event expectedPst = new EventImpl.EventBuilder(testSubject,
        LocalDateTime.parse("2025-05-06T11:00:00"),
        LocalDateTime.parse("2025-05-06T12:00:00")).build();
    Event actualPst = updatedCalendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0);
    assertEquals(expectedPst, actualPst);
  }

  @Test
  public void testCopyEventToSameDateTime() {
    calendarManager.createCalendar(testCalName, testTimezone);
    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);

    calendar.createEvent(testSubject, testStart, testEnd);

    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.copyEvent(testCalName, testSubject, testStart,
            testCalName, testStart));
  }

  @Test
  public void testCopyMultipleEventsToSameCalendar() {
    calendarManager.createCalendar(testCalName, testTimezone);
    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);

    LocalDate sourceDate = LocalDate.parse("2025-05-06");
    LocalDateTime morningStart = LocalDateTime.parse("2025-05-06T09:00:00");
    LocalDateTime morningEnd = LocalDateTime.parse("2025-05-06T10:00:00");
    LocalDateTime afternoonStart = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime afternoonEnd = LocalDateTime.parse("2025-05-06T15:00:00");

    calendar.createAllDayEvent("All Day Event", sourceDate);
    calendar.createEvent("Morning Event", morningStart, morningEnd);
    calendar.createEvent("Afternoon Event", afternoonStart, afternoonEnd);

    LocalDate targetDate = LocalDate.parse("2025-06-15");
    int copiedCount = calendarManager.copyEventsOnDate(testCalName, sourceDate,
        testCalName, targetDate);

    assertEquals(3, copiedCount);

    LocalDateTime allDayStart = LocalDateTime.parse("2025-05-06T08:00:00");
    LocalDateTime allDayEnd = LocalDateTime.parse("2025-05-06T17:00:00");
    Event expectedSourceAllDay = new EventImpl.EventBuilder("All Day Event", allDayStart,
        allDayEnd).build();
    Event actualSourceAllDay = calendar.getEventsOnDate(sourceDate).get(0);
    assertEquals(expectedSourceAllDay, actualSourceAllDay);

    Event expectedTargetAllDay = new EventImpl.EventBuilder("All Day Event",
        LocalDateTime.parse("2025-06-15T08:00:00"),
        LocalDateTime.parse("2025-06-15T17:00:00")).build();
    Event actualTargetAllDay = calendar.getEventsOnDate(targetDate).get(0);
    assertEquals(expectedTargetAllDay, actualTargetAllDay);

    Event expectedTargetMorning = new EventImpl.EventBuilder("Morning Event",
        LocalDateTime.parse("2025-06-15T09:00:00"),
        LocalDateTime.parse("2025-06-15T10:00:00")).build();
    Event actualTargetMorning = calendar.getEventsOnDate(targetDate).get(1);
    assertEquals(expectedTargetMorning, actualTargetMorning);

    Event expectedTargetAfternoon = new EventImpl.EventBuilder("Afternoon Event",
        LocalDateTime.parse("2025-06-15T14:00:00"),
        LocalDateTime.parse("2025-06-15T15:00:00")).build();
    Event actualTargetAfternoon = calendar.getEventsOnDate(targetDate).get(2);
    assertEquals(expectedTargetAfternoon, actualTargetAfternoon);
  }

  @Test
  public void testCopyEventsAcrossMultipleTimezones() {
    calendarManager.createCalendar("NY", "America/New_York");
    calendarManager.createCalendar("London", "Europe/London");
    calendarManager.createCalendar("Tokyo", "Asia/Tokyo");

    TimezoneCalendar nyCal = calendarManager.useCalendar("NY");
    LocalDateTime nyStart = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime nyEnd = LocalDateTime.parse("2025-05-06T15:00:00");
    nyCal.createEvent("Global Meeting", nyStart, nyEnd);

    Event expectedNy = new EventImpl.EventBuilder("Global Meeting", nyStart, nyEnd).build();
    Event actualNy = nyCal.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0);
    assertEquals(expectedNy, actualNy);

    LocalDateTime londonTargetStart = LocalDateTime.parse("2025-05-06T19:00:00");
    LocalDateTime londonTargetEnd = LocalDateTime.parse("2025-05-06T20:00:00");
    calendarManager.copyEvent("NY", "Global Meeting", nyStart,
        "London", londonTargetStart);

    TimezoneCalendar londonCal = calendarManager.useCalendar("London");
    Event expectedLondon = new EventImpl.EventBuilder("Global Meeting", londonTargetStart,
        londonTargetEnd).build();
    Event actualLondon = londonCal.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0);
    assertEquals(expectedLondon, actualLondon);

    LocalDateTime tokyoTargetStart = LocalDateTime.parse("2025-05-07T04:00:00");
    LocalDateTime tokyoTargetEnd = LocalDateTime.parse("2025-05-07T05:00:00");
    calendarManager.copyEvent("London", "Global Meeting", londonTargetStart,
        "Tokyo", tokyoTargetStart);

    TimezoneCalendar tokyoCal = calendarManager.useCalendar("Tokyo");
    Event expectedTokyo = new EventImpl.EventBuilder("Global Meeting", tokyoTargetStart,
        tokyoTargetEnd).build();
    Event actualTokyo = tokyoCal.getEventsOnDate(LocalDate.parse("2025-05-07")).get(0);
    assertEquals(expectedTokyo, actualTokyo);
  }

  @Test
  public void testCopyPartialEventSeriesBetweenDates() {
    calendarManager.createCalendar(testCalName, testTimezone);

    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.WEDNESDAY);
    repeatDays.add(DayOfWeek.FRIDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-05T11:00:00");
    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);
    calendar.createEventSeriesRepeatTimesN("Recurring Meeting", seriesStart,
        seriesEnd, repeatDays, 9);

    LocalDate sourceStart = LocalDate.parse("2025-05-12");
    LocalDate sourceEnd = LocalDate.parse("2025-05-21");
    LocalDate targetStart = LocalDate.parse("2025-06-02");

    int copiedCount = calendarManager.copyEventsBetweenDates(testCalName,
        sourceStart, sourceEnd, testCalName, targetStart);

    Event expectedOriginalMay5 = new EventImpl.EventBuilder("Recurring Meeting",
        LocalDateTime.parse("2025-05-05T10:00:00"),
        LocalDateTime.parse("2025-05-05T11:00:00")).build();
    Event actualOriginalMay5 = calendar.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    assertEquals(expectedOriginalMay5, actualOriginalMay5);

    Event expectedCopiedJune2 = new EventImpl.EventBuilder("Recurring Meeting",
        LocalDateTime.parse("2025-06-02T10:00:00"),
        LocalDateTime.parse("2025-06-02T11:00:00")).build();
    Event actualCopiedJune2 = calendar.getEventsOnDate(LocalDate.parse("2025-06-02")).get(0);
    assertEquals(expectedCopiedJune2, actualCopiedJune2);
  }

  @Test
  public void testUseCalendarAfterEdit() {
    calendarManager.createCalendar("Original Name", testTimezone);
    String newName = "New Name";
    calendarManager.editCalendar("Original Name", "name", newName);

    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.useCalendar("Original Name"));

    TimezoneCalendar calendar = calendarManager.useCalendar(newName);
    assertNotNull(calendar);
    assertEquals(newName, calendar.getName());
  }

  @Test
  public void testCopyEventsBetweenDatesInclusiveEndpoints() {
    calendarManager.createCalendar(testCalName, testTimezone);
    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);

    LocalDateTime startBoundaryStart = LocalDateTime.parse("2025-05-01T10:00:00");
    LocalDateTime startBoundaryEnd = LocalDateTime.parse("2025-05-01T11:00:00");
    LocalDateTime endBoundaryStart = LocalDateTime.parse("2025-05-31T10:00:00");
    LocalDateTime endBoundaryEnd = LocalDateTime.parse("2025-05-31T11:00:00");

    calendar.createEvent("Start Boundary", startBoundaryStart, startBoundaryEnd);
    calendar.createEvent("End Boundary", endBoundaryStart, endBoundaryEnd);

    LocalDate sourceStart = LocalDate.parse("2025-05-01");
    LocalDate sourceEnd = LocalDate.parse("2025-05-31");
    LocalDate targetStart = LocalDate.parse("2025-06-01");

    int copiedCount = calendarManager.copyEventsBetweenDates(testCalName,
        sourceStart, sourceEnd, testCalName, targetStart);

    assertEquals(2, copiedCount);

    Event expectedCopiedStartBoundary = new EventImpl.EventBuilder("Start Boundary",
        LocalDateTime.parse("2025-06-01T10:00:00"),
        LocalDateTime.parse("2025-06-01T11:00:00")).build();
    Event actualCopiedStartBoundary = calendar.getEventsOnDate(LocalDate.parse("2025-06-01"))
        .get(0);
    assertEquals(expectedCopiedStartBoundary, actualCopiedStartBoundary);

    Event expectedCopiedEndBoundary = new EventImpl.EventBuilder("End Boundary",
        LocalDateTime.parse("2025-07-01T10:00:00"),
        LocalDateTime.parse("2025-07-01T11:00:00")).build();
    Event actualCopiedEndBoundary = calendar.getEventsOnDate(LocalDate.parse("2025-07-01"))
        .get(0);
    assertEquals(expectedCopiedEndBoundary, actualCopiedEndBoundary);
  }

  @Test
  public void testGetAllSortedEvents() {
    calendarManager.createCalendar(testCalName, testTimezone);
    TimezoneCalendar calendar = calendarManager.useCalendar(testCalName);

    LocalDateTime startBoundaryStart = LocalDateTime.parse("2025-05-01T10:00:00");
    LocalDateTime startBoundaryEnd = LocalDateTime.parse("2025-05-01T11:00:00");
    LocalDateTime endBoundaryStart = LocalDateTime.parse("2025-05-31T10:00:00");
    LocalDateTime endBoundaryEnd = LocalDateTime.parse("2025-05-31T11:00:00");

    calendar.createEvent("Start Boundary", startBoundaryStart, startBoundaryEnd);
    calendar.createEvent("End Boundary", endBoundaryStart, endBoundaryEnd);

    Event expectedStartBoundary = new EventImpl.EventBuilder("Start Boundary",
        LocalDateTime.parse("2025-05-01T10:00:00"),
        LocalDateTime.parse("2025-05-01T11:00:00")).build();

    Event expectedEndBoundary = new EventImpl.EventBuilder("End Boundary",
        LocalDateTime.parse("2025-05-31T10:00:00"),
        LocalDateTime.parse("2025-05-31T11:00:00")).build();

    List<Event> sortedEvents = new ArrayList<>(calendarManager.getAllSortedEvents(testCalName));
    assertEquals(expectedStartBoundary, sortedEvents.get(0));
    assertEquals(expectedEndBoundary, sortedEvents.get(1));
  }

  @Test
  public void testGetAllSortedEventsInvalid() {
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.getAllSortedEvents(null));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.getAllSortedEvents(""));
    assertThrows(IllegalArgumentException.class, () ->
        calendarManager.getAllSortedEvents("hey"));
  }
}
