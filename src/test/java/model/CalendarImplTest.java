package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for CalendarImpl class.
 */
public class CalendarImplTest {
  private Calendar calendar;
  private final LocalDateTime testStart = LocalDateTime.parse("2025-05-06T14:00:00");
  private final LocalDateTime testEnd = LocalDateTime.parse("2025-05-06T15:30:00");
  private final String testSubject = "Test Subject";

  /**
   * Sets up a calendar before each test.
   */
  @Before
  public void setUp() {
    calendar = new CalendarImpl();
  }

  @Test
  public void testCreateSingleCalendarEvent() {
    calendar.createEvent(testSubject, testStart, testEnd);

    Event actual = calendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    Event expected = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    assertEquals(expected, actual);
    assertEquals(1, calendar.getEventCount());
  }

  @Test
  public void testCreateDuplicateSingleCalendarEvent() {
    calendar.createEvent(testSubject, testStart, testEnd);

    assertThrows(IllegalArgumentException.class, () ->
        calendar.createEvent(testSubject, testStart, testEnd));
  }

  @Test
  public void testAllDaySingleCalendarEvent() {
    LocalDateTime allDayStart = LocalDateTime.parse("2025-05-06T08:00:00");
    LocalDateTime allDayEnd = LocalDateTime.parse("2025-05-06T17:00:00");
    calendar.createAllDayEvent(testSubject, allDayStart.toLocalDate());

    Event actual = calendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    Event expected = new EventImpl.EventBuilder(testSubject, allDayStart, allDayEnd).build();
    assertEquals(expected, actual);
    assertEquals(1, calendar.getEventCount());
  }

  @Test
  public void testCreateMultipleEvents() {
    String subject1 = "Meeting";
    String subject2 = "Lunch";
    LocalDateTime start1 = LocalDateTime.parse("2025-05-06T09:00:00");
    LocalDateTime end1 = LocalDateTime.parse("2025-05-06T10:00:00");
    LocalDateTime start2 = LocalDateTime.parse("2025-05-06T12:00:00");
    LocalDateTime end2 = LocalDateTime.parse("2025-05-06T13:00:00");

    calendar.createEvent(subject1, start1, end1);
    calendar.createEvent(subject2, start2, end2);

    Event event1 = new EventImpl.EventBuilder(subject1, start1, end1).build();
    assertEquals(event1, calendar.getEventsOnDate(start1.toLocalDate()).get(0));

    Event event2 = new EventImpl.EventBuilder(subject2, start2, end2).build();
    assertEquals(event2, calendar.getEventsOnDate(start2.toLocalDate()).get(1));
    assertEquals(2, calendar.getEventCount());
  }

  @Test
  public void testCreateEventSeriesRepeatTimesN() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.WEDNESDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-05T11:00:00");

    String subject = "Weekly Meeting";
    calendar.createEventSeriesRepeatTimesN(subject, seriesStart, seriesEnd,
        repeatDays, 4);

    Event eventMay5Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-05T10:00:00"),
            LocalDateTime.parse("2025-05-05T11:00:00")).build();
    Event eventMay5Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    assertEquals(eventMay5Expected, eventMay5Actual);

    Event eventMay7Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-07T10:00:00"),
            LocalDateTime.parse("2025-05-07T11:00:00")).build();
    Event eventMay7Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-07")).get(0);
    assertEquals(eventMay7Expected, eventMay7Actual);

    Event eventMay12Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-12T10:00:00"),
            LocalDateTime.parse("2025-05-12T11:00:00")).build();
    Event eventMay12Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-12")).get(0);
    assertEquals(eventMay12Expected, eventMay12Actual);

    Event eventMay14Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-14T10:00:00"),
            LocalDateTime.parse("2025-05-14T11:00:00")).build();
    Event eventMay14Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-14")).get(0);
    assertEquals(eventMay14Expected, eventMay14Actual);

    List<Event> afterRepeatN = calendar.getEventsOnDate(LocalDate.parse("2025-05-19"));
    assertEquals(0, afterRepeatN.size());
    assertEquals(4, calendar.getEventCount());
  }

  @Test
  public void testInvalidArgsCreateEventSeriesRepeatTimesN() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.WEDNESDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime seriesEnd1 = LocalDateTime.parse("2025-05-06T11:00:00");

    String subject = "Weekly Meeting";
    assertThrows(IllegalArgumentException.class,
        () -> calendar.createEventSeriesRepeatTimesN(subject, seriesStart, seriesEnd1,
            repeatDays, 4));

    LocalDateTime seriesEnd2 = LocalDateTime.parse("2025-05-05T11:00:00");
    repeatDays.clear();
    assertThrows(IllegalArgumentException.class,
        () -> calendar.createEventSeriesRepeatTimesN(subject, seriesStart, seriesEnd2,
            repeatDays, 4));

    assertThrows(IllegalArgumentException.class,
        () -> calendar.createEventSeriesRepeatTimesN(subject, seriesStart, null,
            repeatDays, 4));
    assertThrows(IllegalArgumentException.class,
        () -> calendar.createEventSeriesRepeatTimesN(subject, null, seriesEnd2,
            repeatDays, 4));
  }

  @Test
  public void testCreateAllDayEventSeriesRepeatTimesN() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.WEDNESDAY);

    LocalDate startDate = LocalDate.parse("2025-05-05");

    String subject = "Weekly Meeting";
    calendar.createAllDayEventSeriesRepeatTimesN(subject, startDate, repeatDays, 3);

    Event eventMay5Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-05T08:00:00"),
            LocalDateTime.parse("2025-05-05T17:00:00")).build();
    Event eventMay5Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    assertEquals(eventMay5Expected, eventMay5Actual);

    Event eventMay7Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-07T08:00:00"),
            LocalDateTime.parse("2025-05-07T17:00:00")).build();
    Event eventMay7Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-07")).get(0);
    assertEquals(eventMay7Expected, eventMay7Actual);

    Event eventMay12Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-12T08:00:00"),
            LocalDateTime.parse("2025-05-12T17:00:00")).build();
    Event eventMay12Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-12")).get(0);
    assertEquals(eventMay12Expected, eventMay12Actual);

    List<Event> afterRepeatAllDay = calendar.getEventsOnDate(LocalDate.parse("2025-05-14"));
    assertEquals(0, afterRepeatAllDay.size());
    assertEquals(3, calendar.getEventCount());
  }

  @Test
  public void testInvalidCreateAllDayEventSeriesRepeatTimesN() {
    Set<DayOfWeek> repeatDays = new HashSet<>();

    assertThrows(IllegalArgumentException.class, () ->
        calendar.createAllDayEventSeriesRepeatTimesN(testSubject, null, repeatDays, 3));
  }

  @Test
  public void testCreateEventSeriesUntilDate() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.FRIDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-05T14:00:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-05T15:00:00");
    LocalDate untilDate = LocalDate.parse("2025-05-19");

    String subject = "Recurring Task";
    calendar.createEventSeriesUntilDate(subject, seriesStart, seriesEnd,
        repeatDays, untilDate);

    Event eventMay5Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-05T14:00:00"),
            LocalDateTime.parse("2025-05-05T15:00:00")).build();
    Event eventMay5Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    assertEquals(eventMay5Expected, eventMay5Actual);

    Event eventMay9Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-09T14:00:00"),
            LocalDateTime.parse("2025-05-09T15:00:00")).build();
    Event eventMay9Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-09")).get(0);
    assertEquals(eventMay9Expected, eventMay9Actual);

    Event eventMay12Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-12T14:00:00"),
            LocalDateTime.parse("2025-05-12T15:00:00")).build();
    Event eventMay12Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-12")).get(0);
    assertEquals(eventMay12Expected, eventMay12Actual);

    Event eventMay16Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-16T14:00:00"),
            LocalDateTime.parse("2025-05-16T15:00:00")).build();
    Event eventMay16Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-16")).get(0);
    assertEquals(eventMay16Expected, eventMay16Actual);

    Event eventMay19Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-19T14:00:00"),
            LocalDateTime.parse("2025-05-19T15:00:00")).build();
    Event eventMay19Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-19")).get(0);
    assertEquals(eventMay19Expected, eventMay19Actual);

    List<Event> afterUntilDate = calendar.getEventsOnDate(LocalDate.parse("2025-05-23"));
    assertEquals(0, afterUntilDate.size());
    assertEquals(5, calendar.getEventCount());
  }

  @Test
  public void testInvalidCreateEventSeriesUntilDate() {
    Set<DayOfWeek> repeatDays = new HashSet<>();

    assertThrows(IllegalArgumentException.class, () ->
        calendar.createEventSeriesUntilDate(testSubject, testStart, testEnd,
            repeatDays, null));
  }

  @Test
  public void testCreateAllDayEventSeriesUntilDate() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.SATURDAY);

    LocalDate startDate = LocalDate.parse("2025-05-03");
    LocalDate untilDate = LocalDate.parse("2025-05-24");

    String subject = "Weekend Workshop";
    calendar.createAllDayEventSeriesUntilDate(subject, startDate, repeatDays, untilDate);

    Event eventMay3Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-03T08:00:00"),
            LocalDateTime.parse("2025-05-03T17:00:00")).build();
    Event eventMay3Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-03")).get(0);
    assertEquals(eventMay3Expected, eventMay3Actual);
    assertTrue(eventMay3Actual.isAllDay());

    Event eventMay10Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-10T08:00:00"),
            LocalDateTime.parse("2025-05-10T17:00:00")).build();
    Event eventMay10Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-10")).get(0);
    assertEquals(eventMay10Expected, eventMay10Actual);
    assertTrue(eventMay10Actual.isAllDay());

    Event eventMay17Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-17T08:00:00"),
            LocalDateTime.parse("2025-05-17T17:00:00")).build();
    Event eventMay17Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-17")).get(0);
    assertEquals(eventMay17Expected, eventMay17Actual);
    assertTrue(eventMay17Actual.isAllDay());

    Event eventMay24Expected =
        new EventImpl.EventBuilder(subject, LocalDateTime.parse("2025-05-24T08:00:00"),
            LocalDateTime.parse("2025-05-24T17:00:00")).build();
    Event eventMay24Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-24")).get(0);
    assertEquals(eventMay24Expected, eventMay24Actual);
    assertTrue(eventMay24Actual.isAllDay());

    List<Event> afterUntilDate = calendar.getEventsOnDate(LocalDate.parse("2025-05-31"));
    assertEquals(0, afterUntilDate.size());
    assertEquals(4, calendar.getEventCount());
  }

  @Test
  public void testGetEventsInvalidDate() {
    assertThrows(IllegalArgumentException.class, () -> calendar.getEventsOnDate(null));
  }

  @Test
  public void testGetEventsInRangeInvalidDate() {
    LocalDateTime rangeStart = LocalDateTime.parse("2025-05-07T08:00:00");
    LocalDateTime rangeEnd = LocalDateTime.parse("2025-05-06T16:00:00");

    assertThrows(IllegalArgumentException.class, () ->
        calendar.getEventsInRange(null, rangeEnd));
    assertThrows(IllegalArgumentException.class, () ->
        calendar.getEventsInRange(rangeStart, null));
    assertThrows(IllegalArgumentException.class,
        () -> calendar.getEventsInRange(rangeStart, rangeEnd));
  }

  @Test
  public void testGetEventsInRange() {
    LocalDateTime event1Start = LocalDateTime.parse("2025-05-05T09:00:00");
    LocalDateTime event1End = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime event2Start = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime event2End = LocalDateTime.parse("2025-05-06T15:00:00");
    LocalDateTime event3Start = LocalDateTime.parse("2025-05-07T11:00:00");
    LocalDateTime event3End = LocalDateTime.parse("2025-05-07T12:00:00");

    String subject1 = "Event 1";
    String subject2 = "Event 2";
    String subject3 = "Event 3";

    calendar.createEvent(subject1, event1Start, event1End);
    calendar.createEvent(subject2, event2Start, event2End);
    calendar.createEvent(subject3, event3Start, event3End);

    LocalDateTime rangeStart = LocalDateTime.parse("2025-05-05T08:00:00");
    LocalDateTime rangeEnd = LocalDateTime.parse("2025-05-06T16:00:00");

    List<Event> eventsInRange = calendar.getEventsInRange(rangeStart, rangeEnd);
    assertEquals(2, eventsInRange.size());

    Event expectedEvent1 = new EventImpl.EventBuilder(subject1, event1Start, event1End).build();
    Event expectedEvent2 = new EventImpl.EventBuilder(subject2, event2Start, event2End).build();

    assertEquals(expectedEvent1, eventsInRange.get(0));
    assertEquals(expectedEvent2, eventsInRange.get(1));
    assertEquals(3, calendar.getEventCount());
  }

  @Test
  public void testGetEventsInRangeOverlapping() {
    LocalDateTime eventStart = LocalDateTime.parse("2025-05-06T10:00:00");
    LocalDateTime eventEnd = LocalDateTime.parse("2025-05-06T14:00:00");
    String subject = "Long Meeting";

    calendar.createEvent(subject, eventStart, eventEnd);

    LocalDateTime rangeStart = LocalDateTime.parse("2025-05-06T12:00:00");
    LocalDateTime rangeEnd = LocalDateTime.parse("2025-05-06T16:00:00");

    List<Event> eventsInRange = calendar.getEventsInRange(rangeStart, rangeEnd);
    assertEquals(1, eventsInRange.size());

    Event expectedEvent = new EventImpl.EventBuilder(subject, eventStart, eventEnd).build();
    assertEquals(expectedEvent, eventsInRange.get(0));
    assertEquals(1, calendar.getEventCount());
  }

  @Test
  public void testIsBusyInvalidDate() {
    assertThrows(IllegalArgumentException.class, () -> calendar.isBusy(null));
  }

  @Test
  public void testIsBusy() {
    LocalDateTime busyStart = LocalDateTime.parse("2025-05-06T10:00:00");
    LocalDateTime busyEnd = LocalDateTime.parse("2025-05-06T11:30:00");
    String subject = "Important Meeting";

    calendar.createEvent(subject, busyStart, busyEnd);

    LocalDateTime duringEvent1 = LocalDateTime.parse("2025-05-06T10:30:00");
    LocalDateTime duringEvent2 = LocalDateTime.parse("2025-05-06T10:00:00");
    LocalDateTime duringEvent3 = LocalDateTime.parse("2025-05-06T11:00:00");

    assertTrue(calendar.isBusy(duringEvent1));
    assertTrue(calendar.isBusy(duringEvent2));
    assertTrue(calendar.isBusy(duringEvent3));

    LocalDateTime beforeEvent = LocalDateTime.parse("2025-05-06T09:30:00");
    LocalDateTime afterEvent = LocalDateTime.parse("2025-05-06T12:00:00");

    assertFalse(calendar.isBusy(beforeEvent));
    assertFalse(calendar.isBusy(afterEvent));
    assertEquals(1, calendar.getEventCount());
  }

  @Test
  public void testInvalidEditEvent() {
    assertThrows(IllegalArgumentException.class, () ->
        calendar.editEvent(testSubject, testStart, testEnd, null, testSubject));

    assertThrows(IllegalArgumentException.class, () ->
        calendar.editEvent(testSubject, testStart, testEnd, "subject", null));
  }

  @Test
  public void testEditSingleEvent() {
    calendar.createEvent(testSubject, testStart, testEnd);

    String newSubject = "Updated Subject";
    calendar.editEvent(testSubject, testStart, testEnd, "subject", newSubject);

    List<Event> events = calendar.getEventsOnDate(testStart.toLocalDate());
    assertEquals(1, events.size());

    Event expectedEvent = new EventImpl.EventBuilder(newSubject, testStart, testEnd).build();
    assertEquals(expectedEvent, events.get(0));
    assertEquals(1, calendar.getEventCount());
  }

  @Test
  public void testEditEventLocation() {
    calendar.createEvent(testSubject, testStart, testEnd);

    String newLocation = "Conference Room A";
    calendar.editEvent(testSubject, testStart, testEnd, "location", newLocation);

    Event actualEvent = calendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    Event expectedEvent = new EventImpl.EventBuilder(testSubject, testStart, testEnd)
        .location(newLocation).build();

    assertEquals(expectedEvent, actualEvent);
    assertEquals(newLocation, actualEvent.getLocation());
    assertEquals(1, calendar.getEventCount());
  }

  @Test
  public void testEditEventDescription() {
    calendar.createEvent(testSubject, testStart, testEnd);

    String newDescription = "This is an important meeting";
    calendar.editEvent(testSubject, testStart, testEnd, "description", newDescription);

    Event actualEvent = calendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    Event expectedEvent = new EventImpl.EventBuilder(testSubject, testStart, testEnd)
        .description(newDescription).build();

    assertEquals(expectedEvent, actualEvent);
    assertEquals(newDescription, actualEvent.getDescription());
    assertEquals(1, calendar.getEventCount());
  }

  @Test
  public void testEditEventStatus() {
    calendar.createEvent(testSubject, testStart, testEnd);

    calendar.editEvent(testSubject, testStart, testEnd, "status", "private");

    Event actualEvent = calendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    Event expectedEvent = new EventImpl.EventBuilder(testSubject, testStart, testEnd)
        .status(EventStatus.PRIVATE).build();

    assertEquals(expectedEvent, actualEvent);
    assertEquals(EventStatus.PRIVATE, actualEvent.getStatus());
    assertEquals(1, calendar.getEventCount());
  }

  @Test
  public void testEditEventStartTime() {
    calendar.createEvent(testSubject, testStart, testEnd);

    LocalDateTime newStart = LocalDateTime.parse("2025-05-06T13:00:00");
    calendar.editEvent(testSubject, testStart, testEnd, "start", newStart.toString());

    Event actualEvent = calendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    Event expectedEvent = new EventImpl.EventBuilder(testSubject, newStart, testEnd).build();

    assertEquals(expectedEvent, actualEvent);
    assertEquals(newStart, actualEvent.getStartDateTime());
    assertEquals(1, calendar.getEventCount());
  }

  @Test
  public void testEditEventEndTime() {
    calendar.createEvent(testSubject, testStart, testEnd);

    LocalDateTime newEnd = LocalDateTime.parse("2025-05-06T16:00:00");
    calendar.editEvent(testSubject, testStart, testEnd, "end", newEnd.toString());

    Event actualEvent = calendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    Event expectedEvent = new EventImpl.EventBuilder(testSubject, testStart, newEnd).build();

    assertEquals(expectedEvent, actualEvent);
    assertEquals(newEnd, actualEvent.getEndDateTime());
    assertEquals(1, calendar.getEventCount());
  }

  @Test
  public void testGetAllEvents() {
    String subject1 = "Test Meeting";
    String subject2 = "Conference";

    calendar.createEvent(subject1, testStart, testEnd);
    calendar.createAllDayEvent(subject2, LocalDate.parse("2025-05-07"));

    List<Event> allEvents = calendar.getAllEvents();

    assertNotNull(allEvents);
    assertEquals(2, allEvents.size());
    assertEquals(2, calendar.getEventCount());

    // Verify events are in the list
    Event expectedEvent1 = new EventImpl.EventBuilder(subject1, testStart, testEnd).build();
    Event expectedEvent2 = new EventImpl.EventBuilder(subject2,
        LocalDateTime.parse("2025-05-07T08:00:00"),
        LocalDateTime.parse("2025-05-07T17:00:00")).build();

    assertTrue(allEvents.contains(expectedEvent1));
    assertTrue(allEvents.contains(expectedEvent2));
  }

  @Test
  public void testGetEventCount() {
    assertEquals(0, calendar.getEventCount());

    String subject1 = "Event 1";
    LocalDateTime start1 = testStart;
    LocalDateTime end1 = testEnd;
    calendar.createEvent(subject1, start1, end1);
    assertEquals(1, calendar.getEventCount());

    String subject2 = "Event 2";
    LocalDateTime start2 = LocalDateTime.parse("2025-05-07T10:00:00");
    LocalDateTime end2 = LocalDateTime.parse("2025-05-07T11:00:00");
    calendar.createEvent(subject2, start2, end2);
    assertEquals(2, calendar.getEventCount());

    String subject3 = "Event 3";
    LocalDateTime start3 = LocalDateTime.parse("2025-05-08T15:00:00");
    LocalDateTime end3 = LocalDateTime.parse("2025-05-08T16:00:00");
    calendar.createEvent(subject3, start3, end3);
    assertEquals(3, calendar.getEventCount());
  }

  @Test
  public void testMultiDayEvent() {
    LocalDateTime multiDayStart = LocalDateTime.parse("2025-05-06T18:00:00");
    LocalDateTime multiDayEnd = LocalDateTime.parse("2025-05-08T10:00:00");
    String subject = "Multi-day Conference";

    calendar.createEvent(subject, multiDayStart, multiDayEnd);

    List<Event> day1Events = calendar.getEventsOnDate(LocalDate.parse("2025-05-06"));
    assertEquals(1, day1Events.size());
    Event expectedEvent = new EventImpl.EventBuilder(subject, multiDayStart, multiDayEnd).build();
    assertEquals(expectedEvent, day1Events.get(0));

    List<Event> day2Events = calendar.getEventsOnDate(LocalDate.parse("2025-05-07"));
    assertEquals(1, day2Events.size());
    assertEquals(expectedEvent, day2Events.get(0));

    List<Event> day3Events = calendar.getEventsOnDate(LocalDate.parse("2025-05-08"));
    assertEquals(1, day3Events.size());
    assertEquals(expectedEvent, day3Events.get(0));
  }

  @Test
  public void testEmptyCalendarQueries() {
    assertEquals(0, calendar.getEventCount());

    List<Event> eventsOnDate = calendar.getEventsOnDate(LocalDate.parse("2025-05-06"));
    assertEquals(0, eventsOnDate.size());

    LocalDateTime rangeStart = LocalDateTime.parse("2025-05-06T08:00:00");
    LocalDateTime rangeEnd = LocalDateTime.parse("2025-05-06T18:00:00");
    List<Event> eventsInRange = calendar.getEventsInRange(rangeStart, rangeEnd);
    assertEquals(0, eventsInRange.size());

    LocalDateTime checkTime = LocalDateTime.parse("2025-05-06T10:00:00");
    assertFalse(calendar.isBusy(checkTime));
  }

  @Test
  public void testEditEventWithConflict() {
    final LocalDateTime start1 = LocalDateTime.parse("2025-05-06T10:00:00");
    final LocalDateTime end1 = LocalDateTime.parse("2025-05-06T11:00:00");
    final LocalDateTime start2 = LocalDateTime.parse("2025-05-06T14:00:00");
    final LocalDateTime end2 = LocalDateTime.parse("2025-05-06T15:00:00");

    String subject1 = "Event 1";
    String subject2 = "Event 2";

    calendar.createEvent(subject1, start1, end1);
    calendar.createEvent(subject2, start1, end1);
    calendar.createEvent(subject2, start1, end2);

    assertThrows(IllegalArgumentException.class, () ->
        calendar.editEvent(subject2, start2, end2, "subject", subject1));

    assertThrows(IllegalArgumentException.class, () ->
        calendar.editEvent(subject2, start1, end2, "end", end1.toString()));
  }

  @Test
  public void testSeriesWithNoMatchingDays() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.SUNDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-05T11:00:00");
    LocalDate untilDate = LocalDate.parse("2025-05-11");

    calendar.createEventSeriesUntilDate("Sunday Only", seriesStart, seriesEnd,
        repeatDays, untilDate);

    assertEquals(1, calendar.getEventCount());

    Event expectedEvent = new EventImpl.EventBuilder("Sunday Only",
        LocalDateTime.parse("2025-05-11T10:00:00"),
        LocalDateTime.parse("2025-05-11T11:00:00")).build();
    Event actualEvent = calendar.getEventsOnDate(LocalDate.parse("2025-05-11")).get(0);
    assertEquals(expectedEvent, actualEvent);

    List<Event> mondayEvents = calendar.getEventsOnDate(LocalDate.parse("2025-05-05"));
    assertEquals(0, mondayEvents.size());
  }

  @Test
  public void testEditEventsForwardInvalid() {
    String originalSubject = "Series Event";
    String updatedSubject = "Updated Series";
    LocalDateTime secondEventStart = LocalDateTime.parse("2025-05-07T10:00:00");
    assertThrows(IllegalArgumentException.class,
        () -> calendar
            .editEventsForward(null, secondEventStart, "subject", updatedSubject));
    assertThrows(IllegalArgumentException.class,
        () -> calendar
            .editEventsForward(originalSubject, null, "subject", updatedSubject));
    assertThrows(IllegalArgumentException.class,
        () -> calendar
            .editEventsForward(originalSubject, secondEventStart, "subject", null));
  }

  @Test
  public void testEditEventsForward() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.WEDNESDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-05T11:00:00");
    String originalSubject = "Series Event";
    String updatedSubject = "Updated Series";

    calendar.createEventSeriesRepeatTimesN(originalSubject, seriesStart, seriesEnd,
        repeatDays, 6);

    LocalDateTime secondEventStart = LocalDateTime.parse("2025-05-07T10:00:00");
    calendar.editEventsForward(originalSubject, secondEventStart, "subject", updatedSubject);

    Event firstEventExpected = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-05T10:00:00"),
        LocalDateTime.parse("2025-05-05T11:00:00")).build();
    Event firstEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    assertEquals(firstEventExpected, firstEventActual);

    Event secondEventExpected = new EventImpl.EventBuilder(updatedSubject,
        LocalDateTime.parse("2025-05-07T10:00:00"),
        LocalDateTime.parse("2025-05-07T11:00:00")).build();
    Event secondEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-07")).get(0);
    assertEquals(secondEventExpected, secondEventActual);

    Event thirdEventExpected = new EventImpl.EventBuilder(updatedSubject,
        LocalDateTime.parse("2025-05-12T10:00:00"),
        LocalDateTime.parse("2025-05-12T11:00:00")).build();
    Event thirdEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-12")).get(0);
    assertEquals(thirdEventExpected, thirdEventActual);

    Event fourthEventExpected = new EventImpl.EventBuilder(updatedSubject,
        LocalDateTime.parse("2025-05-14T10:00:00"),
        LocalDateTime.parse("2025-05-14T11:00:00")).build();
    Event fourthEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-14")).get(0);
    assertEquals(fourthEventExpected, fourthEventActual);
  }

  @Test
  public void testEditEventsForwardWithDuplicateConflict() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.WEDNESDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-05T11:00:00");
    String originalSubject = "Team Meeting";

    calendar.createEventSeriesRepeatTimesN(originalSubject, seriesStart, seriesEnd,
        repeatDays, 4);

    String conflictSubject = "Board Meeting";
    LocalDateTime conflictStart = LocalDateTime.parse("2025-05-12T10:00:00");
    LocalDateTime conflictEnd = LocalDateTime.parse("2025-05-12T11:00:00");
    calendar.createEvent(conflictSubject, conflictStart, conflictEnd);

    LocalDateTime secondEventStart = LocalDateTime.parse("2025-05-07T10:00:00");

    assertThrows(IllegalArgumentException.class, () ->
        calendar.editEventsForward(originalSubject, secondEventStart, "subject",
            conflictSubject));

    Event secondEventUnchanged = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-07T10:00:00"),
        LocalDateTime.parse("2025-05-07T11:00:00")).build();
    assertEquals(secondEventUnchanged,
        calendar.getEventsOnDate(LocalDate.parse("2025-05-07")).get(0));
  }

  @Test
  public void testEditEventsForwardAmbiguousEvent() {
    String subject = "Ambiguous Meeting";

    LocalDateTime sharedStart = LocalDateTime.parse("2025-05-10T10:00:00");
    LocalDateTime end1 = LocalDateTime.parse("2025-05-10T11:00:00");
    LocalDateTime end2 = LocalDateTime.parse("2025-05-10T12:00:00");

    calendar.createEvent(subject, sharedStart, end1);
    calendar.createEvent(subject, sharedStart, end2);

    assertThrows(IllegalArgumentException.class, () ->
        calendar.editEventsForward(subject, sharedStart, "location", "Room 101"));

    LocalDateTime nonExistentStart = LocalDateTime.parse("2025-05-10T14:00:00");
    assertThrows(IllegalArgumentException.class, () ->
        calendar.editEventsForward(subject, nonExistentStart, "location", "Room 102"));
  }

  @Test
  public void testEditEntireSeries() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.TUESDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-06T15:00:00");
    String originalSubject = "Team Standup";
    String newLocation = "Zoom";

    calendar.createEventSeriesRepeatTimesN(originalSubject, seriesStart, seriesEnd,
        repeatDays, 4);

    calendar.editEntireSeries(originalSubject, seriesStart, "location", newLocation);

    Event event1Expected = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-06T14:00:00"),
        LocalDateTime.parse("2025-05-06T15:00:00"))
        .location(newLocation).build();
    Event event1Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0);
    assertEquals(event1Expected, event1Actual);
    assertEquals(newLocation, event1Actual.getLocation());

    Event event2Expected = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-13T14:00:00"),
        LocalDateTime.parse("2025-05-13T15:00:00"))
        .location(newLocation).build();
    Event event2Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-13")).get(0);
    assertEquals(event2Expected, event2Actual);
    assertEquals(newLocation, event2Actual.getLocation());

    Event event3Expected = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-20T14:00:00"),
        LocalDateTime.parse("2025-05-20T15:00:00"))
        .location(newLocation).build();
    Event event3Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-20")).get(0);
    assertEquals(event3Expected, event3Actual);
    assertEquals(newLocation, event3Actual.getLocation());

    Event event4Expected = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-27T14:00:00"),
        LocalDateTime.parse("2025-05-27T15:00:00"))
        .location(newLocation).build();
    Event event4Actual = calendar.getEventsOnDate(LocalDate.parse("2025-05-27")).get(0);
    assertEquals(event4Expected, event4Actual);
    assertEquals(newLocation, event4Actual.getLocation());
  }

  @Test
  public void testEditSingleEventInSeries() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.WEDNESDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-05T11:00:00");
    String originalSubject = "Weekly Sync";

    calendar.createEventSeriesRepeatTimesN(originalSubject, seriesStart, seriesEnd,
        repeatDays, 4);

    LocalDateTime secondEventStart = LocalDateTime.parse("2025-05-07T10:00:00");
    LocalDateTime secondEventEnd = LocalDateTime.parse("2025-05-07T11:00:00");
    String newLocation = "Room 201";

    calendar.editEvent(originalSubject,
        secondEventStart, secondEventEnd, "location", newLocation);

    Event firstEventExpected = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-05T10:00:00"),
        LocalDateTime.parse("2025-05-05T11:00:00")).build();
    Event firstEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    assertEquals(firstEventExpected, firstEventActual);
    assertNull(firstEventActual.getLocation());

    Event secondEventExpected = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-07T10:00:00"),
        LocalDateTime.parse("2025-05-07T11:00:00"))
        .location(newLocation).build();
    Event secondEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-07")).get(0);
    assertEquals(secondEventExpected, secondEventActual);
    assertEquals(newLocation, secondEventActual.getLocation());

    Event thirdEventExpected = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-12T10:00:00"),
        LocalDateTime.parse("2025-05-12T11:00:00")).build();
    Event thirdEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-12")).get(0);
    assertEquals(thirdEventExpected, thirdEventActual);
    assertNull(thirdEventActual.getLocation());
  }

  @Test
  public void testEditEventsForwardSingleEvent() {
    String subject = "Single Meeting";
    calendar.createEvent(subject, testStart, testEnd);

    String newDescription = "Updated description for single event";
    calendar.editEventsForward(subject, testStart, "description", newDescription);

    Event expectedEvent = new EventImpl.EventBuilder(subject, testStart, testEnd)
        .description(newDescription).build();
    Event actualEvent = calendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    assertEquals(expectedEvent, actualEvent);
    assertEquals(1, calendar.getEventCount());
    assertEquals(subject, actualEvent.getSubject());
  }

  @Test
  public void testEditEventsForwardWithSeriesSplit() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.TUESDAY);
    repeatDays.add(DayOfWeek.THURSDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-06T09:00:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-06T10:00:00");
    String originalSubject = "Morning Standup";

    calendar.createEventSeriesRepeatTimesN(originalSubject, seriesStart, seriesEnd,
        repeatDays, 6);

    LocalDateTime thirdEventStart = LocalDateTime.parse("2025-05-13T09:00:00");
    LocalDateTime newStartTime = LocalDateTime.parse("2025-05-13T09:30:00");

    calendar.editEventsForward(originalSubject,
        thirdEventStart, "start", newStartTime.toString());

    Event firstEventExpected = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-06T09:00:00"),
        LocalDateTime.parse("2025-05-06T10:00:00")).build();
    Event firstEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0);
    assertEquals(firstEventExpected, firstEventActual);

    Event secondEventExpected = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-08T09:00:00"),
        LocalDateTime.parse("2025-05-08T10:00:00")).build();
    Event secondEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-08")).get(0);
    assertEquals(secondEventExpected, secondEventActual);

    Event thirdEventExpected = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-13T09:30:00"),
        LocalDateTime.parse("2025-05-13T10:00:00")).build();
    Event thirdEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-13")).get(0);
    assertEquals(thirdEventExpected, thirdEventActual);

    Event fourthEventExpected = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-15T09:30:00"),
        LocalDateTime.parse("2025-05-15T10:00:00")).build();
    Event fourthEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-15")).get(0);
    assertEquals(fourthEventExpected, fourthEventActual);

    calendar.editEntireSeries(originalSubject,
        seriesStart, "description", "Original time group");

    Event firstWithDesc = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-06T09:00:00"),
        LocalDateTime.parse("2025-05-06T10:00:00"))
        .description("Original time group").build();
    assertEquals(firstWithDesc,
        calendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0));

    Event thirdUnchanged = new EventImpl.EventBuilder(originalSubject,
        LocalDateTime.parse("2025-05-13T09:30:00"),
        LocalDateTime.parse("2025-05-13T10:00:00")).build();
    assertEquals(thirdUnchanged,
        calendar.getEventsOnDate(LocalDate.parse("2025-05-13")).get(0));
  }

  @Test
  public void testEditEntireSeriesSingleEvent() {
    String subject = "Solo Presentation";
    LocalDateTime start = LocalDateTime.parse("2025-05-10T14:00:00");
    LocalDateTime end = LocalDateTime.parse("2025-05-10T15:00:00");

    calendar.createEvent(subject, start, end);

    String newStatus = "private";
    calendar.editEntireSeries(subject, start, "status", newStatus);

    Event expectedEvent = new EventImpl.EventBuilder(subject, start, end)
        .status(EventStatus.PRIVATE).build();
    Event actualEvent = calendar.getEventsOnDate(LocalDate.parse("2025-05-10")).get(0);
    assertEquals(expectedEvent, actualEvent);
    assertEquals(EventStatus.PRIVATE, actualEvent.getStatus());
    assertEquals(1, calendar.getEventCount());
  }

  @Test
  public void testEditDateTimePropertiesWithEventsForward() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.FRIDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-09T13:00:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-09T14:00:00");
    String subject = "Friday Review";

    calendar.createEventSeriesRepeatTimesN(subject, seriesStart, seriesEnd,
        repeatDays, 4);

    LocalDateTime secondEventStart = LocalDateTime.parse("2025-05-16T13:00:00");
    LocalDateTime newEndTime = LocalDateTime.parse("2025-05-16T14:30:00");

    calendar.editEventsForward(subject, secondEventStart, "end", newEndTime.toString());

    Event firstEventExpected = new EventImpl.EventBuilder(subject,
        LocalDateTime.parse("2025-05-09T13:00:00"),
        LocalDateTime.parse("2025-05-09T14:00:00")).build();
    Event firstEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-09")).get(0);
    assertEquals(firstEventExpected, firstEventActual);

    Event secondEventExpected = new EventImpl.EventBuilder(subject,
        LocalDateTime.parse("2025-05-16T13:00:00"),
        LocalDateTime.parse("2025-05-16T14:30:00")).build();
    Event secondEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-16")).get(0);
    assertEquals(secondEventExpected, secondEventActual);

    Event thirdEventExpected = new EventImpl.EventBuilder(subject,
        LocalDateTime.parse("2025-05-23T13:00:00"),
        LocalDateTime.parse("2025-05-23T14:30:00")).build();
    Event thirdEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-23")).get(0);
    assertEquals(thirdEventExpected, thirdEventActual);

    Event fourthEventExpected = new EventImpl.EventBuilder(subject,
        LocalDateTime.parse("2025-05-30T13:00:00"),
        LocalDateTime.parse("2025-05-30T14:30:00")).build();
    Event fourthEventActual = calendar.getEventsOnDate(LocalDate.parse("2025-05-30")).get(0);
    assertEquals(fourthEventExpected, fourthEventActual);

    assertEquals(4, calendar.getEventCount());
  }
}