package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for TimezoneCalendarImpl class.
 */
public class TimezoneCalendarImplTest {
  private TimezoneCalendar timezoneCalendar;
  private final String testName = "Work Calendar";
  private final ZoneId testZone = ZoneId.of("America/New_York");
  private final LocalDateTime testStart = LocalDateTime.parse("2025-05-06T14:00:00");
  private final LocalDateTime testEnd = LocalDateTime.parse("2025-05-06T15:30:00");
  private final String testSubject = "Test Meeting";

  /**
   * Sets up a TimezoneCalendar before each test.
   */
  @Before
  public void setUp() {
    timezoneCalendar = new TimezoneCalendarImpl(testName, testZone);
  }

  @Test
  public void testConstructorAndGetName() {
    assertEquals(testName, timezoneCalendar.getName());
  }

  @Test
  public void testConstructorAndGetZoneId() {
    assertEquals(testZone, timezoneCalendar.getZoneId());
  }

  @Test
  public void testConstructorInvalidName() {
    assertThrows(IllegalArgumentException.class, () ->
        new TimezoneCalendarImpl(null, testZone));
    assertThrows(IllegalArgumentException.class, () ->
        new TimezoneCalendarImpl("", testZone));
  }

  @Test
  public void testConstructorInvalidZoneId() {
    assertThrows(IllegalArgumentException.class, () ->
        new TimezoneCalendarImpl(testName, null));
  }

  @Test
  public void testSetName() {
    String newName = "Personal Calendar";
    timezoneCalendar.setName(newName);
    assertEquals(newName, timezoneCalendar.getName());
  }

  @Test
  public void testSetNameInvalid() {
    assertThrows(IllegalArgumentException.class, () ->
        timezoneCalendar.setName(null));
    assertThrows(IllegalArgumentException.class, () ->
        timezoneCalendar.setName(""));
  }

  @Test
  public void testSetZoneId() {
    ZoneId newZone = ZoneId.of("Europe/Paris");
    timezoneCalendar.setZoneId(newZone);
    assertEquals(newZone, timezoneCalendar.getZoneId());
  }

  @Test
  public void testSetZoneIdMultiple() {
    ZoneId newZone = ZoneId.of("Europe/Paris");
    timezoneCalendar.setZoneId(newZone);
    assertEquals(newZone, timezoneCalendar.getZoneId());
    timezoneCalendar.setZoneId(newZone);
    assertEquals(newZone, timezoneCalendar.getZoneId());
  }

  @Test
  public void testSetZoneIdInvalid() {
    assertThrows(IllegalArgumentException.class, () ->
        timezoneCalendar.setZoneId(null));
  }

  @Test
  public void testSetZoneIdConvertsEventTimes() {
    LocalDateTime estStart = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime estEnd = LocalDateTime.parse("2025-05-06T15:00:00");
    timezoneCalendar.createEvent(testSubject, estStart, estEnd);

    ZoneId pstZone = ZoneId.of("America/Los_Angeles");
    timezoneCalendar.setZoneId(pstZone);

    LocalDateTime expectedPstStart = LocalDateTime.parse("2025-05-06T11:00:00");
    LocalDateTime expectedPstEnd = LocalDateTime.parse("2025-05-06T12:00:00");
    Event expectedEvent = new EventImpl.EventBuilder(testSubject, expectedPstStart, expectedPstEnd)
        .build();

    Event actualEvent = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0);
    assertEquals(expectedEvent, actualEvent);
  }

  @Test
  public void testSetZoneIdConvertsMultipleEvents() {
    LocalDateTime start1 = LocalDateTime.parse("2025-05-06T09:00:00");
    LocalDateTime end1 = LocalDateTime.parse("2025-05-06T10:00:00");
    LocalDateTime start2 = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime end2 = LocalDateTime.parse("2025-05-06T15:00:00");

    timezoneCalendar.createEvent("Morning Meeting", start1, end1);
    timezoneCalendar.createEvent("Afternoon Meeting", start2, end2);

    ZoneId londonZone = ZoneId.of("Europe/London");
    timezoneCalendar.setZoneId(londonZone);

    Event expectedMorning = new EventImpl.EventBuilder("Morning Meeting",
        LocalDateTime.parse("2025-05-06T14:00:00"),
        LocalDateTime.parse("2025-05-06T15:00:00")).build();
    Event actualMorning = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0);
    assertEquals(expectedMorning, actualMorning);

    Event expectedAfternoon = new EventImpl.EventBuilder("Afternoon Meeting",
        LocalDateTime.parse("2025-05-06T19:00:00"),
        LocalDateTime.parse("2025-05-06T20:00:00")).build();
    Event actualAfternoon = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(1);
    assertEquals(expectedAfternoon, actualAfternoon);
  }

  @Test
  public void testSetZoneIdConvertsToAsiaTimezone() {
    LocalDateTime nyStart = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime nyEnd = LocalDateTime.parse("2025-05-06T15:00:00");
    timezoneCalendar.createEvent(testSubject, nyStart, nyEnd);

    ZoneId tokyoZone = ZoneId.of("Asia/Tokyo");
    timezoneCalendar.setZoneId(tokyoZone);

    Event expectedEvent = new EventImpl.EventBuilder(testSubject,
        LocalDateTime.parse("2025-05-07T03:00:00"),
        LocalDateTime.parse("2025-05-07T04:00:00")).build();
    Event actualEvent = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-07")).get(0);
    assertEquals(expectedEvent, actualEvent);
  }

  @Test
  public void testSetZoneIdRejectsSeriesWithEventSpanningMultipleDaysAfterConversion() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.WEDNESDAY);
    repeatDays.add(DayOfWeek.FRIDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-05T00:01:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-05T23:59:00");
    timezoneCalendar.createEventSeriesRepeatTimesN("Long Day Event", seriesStart,
        seriesEnd, repeatDays, 3);

    ZoneId tokyoZone = ZoneId.of("Asia/Tokyo");
    assertThrows(IllegalArgumentException.class, () ->
        timezoneCalendar.setZoneId(tokyoZone));

    Event expectedMay5Event = new EventImpl.EventBuilder("Long Day Event",
        LocalDateTime.parse("2025-05-05T00:01:00"),
        LocalDateTime.parse("2025-05-05T23:59:00")).build();
    Event actualMay5Event = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-05"))
        .get(0);
    assertEquals(expectedMay5Event, actualMay5Event);

    Event expectedMay7Event = new EventImpl.EventBuilder("Long Day Event",
        LocalDateTime.parse("2025-05-07T00:01:00"),
        LocalDateTime.parse("2025-05-07T23:59:00")).build();
    Event actualMay7Event = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-07"))
        .get(0);
    assertEquals(expectedMay7Event, actualMay7Event);

    Event expectedMay9Event = new EventImpl.EventBuilder("Long Day Event",
        LocalDateTime.parse("2025-05-09T00:01:00"),
        LocalDateTime.parse("2025-05-09T23:59:00")).build();
    Event actualMay9Event = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-09"))
        .get(0);
    assertEquals(expectedMay9Event, actualMay9Event);

    ZoneId originalZone = timezoneCalendar.getZoneId();
    assertEquals(testZone, originalZone);
  }

  @Test
  public void testSetZoneIdConvertsEventSeriesCorrectly() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.TUESDAY);
    repeatDays.add(DayOfWeek.THURSDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-06T10:00:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-06T11:00:00");
    timezoneCalendar.createEventSeriesRepeatTimesN("Team Standup", seriesStart,
        seriesEnd, repeatDays, 4);

    Event expectedNyMay6 = new EventImpl.EventBuilder("Team Standup",
        LocalDateTime.parse("2025-05-06T10:00:00"),
        LocalDateTime.parse("2025-05-06T11:00:00")).build();
    Event actualNyMay6 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0);
    assertEquals(expectedNyMay6, actualNyMay6);

    Event expectedNyMay8 = new EventImpl.EventBuilder("Team Standup",
        LocalDateTime.parse("2025-05-08T10:00:00"),
        LocalDateTime.parse("2025-05-08T11:00:00")).build();
    Event actualNyMay8 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-08")).get(0);
    assertEquals(expectedNyMay8, actualNyMay8);

    Event expectedNyMay13 = new EventImpl.EventBuilder("Team Standup",
        LocalDateTime.parse("2025-05-13T10:00:00"),
        LocalDateTime.parse("2025-05-13T11:00:00")).build();
    Event actualNyMay13 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-13"))
        .get(0);
    assertEquals(expectedNyMay13, actualNyMay13);

    Event expectedNyMay15 = new EventImpl.EventBuilder("Team Standup",
        LocalDateTime.parse("2025-05-15T10:00:00"),
        LocalDateTime.parse("2025-05-15T11:00:00")).build();
    Event actualNyMay15 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-15"))
        .get(0);
    assertEquals(expectedNyMay15, actualNyMay15);

    ZoneId londonZone = ZoneId.of("Europe/London");
    timezoneCalendar.setZoneId(londonZone);

    Event expectedLondonMay6 = new EventImpl.EventBuilder("Team Standup",
        LocalDateTime.parse("2025-05-06T15:00:00"),
        LocalDateTime.parse("2025-05-06T16:00:00")).build();
    Event actualLondonMay6 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-06"))
        .get(0);
    assertEquals(expectedLondonMay6, actualLondonMay6);

    Event expectedLondonMay8 = new EventImpl.EventBuilder("Team Standup",
        LocalDateTime.parse("2025-05-08T15:00:00"),
        LocalDateTime.parse("2025-05-08T16:00:00")).build();
    Event actualLondonMay8 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-08"))
        .get(0);
    assertEquals(expectedLondonMay8, actualLondonMay8);

    Event expectedLondonMay13 = new EventImpl.EventBuilder("Team Standup",
        LocalDateTime.parse("2025-05-13T15:00:00"),
        LocalDateTime.parse("2025-05-13T16:00:00")).build();
    Event actualLondonMay13 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-13"))
        .get(0);
    assertEquals(expectedLondonMay13, actualLondonMay13);

    Event expectedLondonMay15 = new EventImpl.EventBuilder("Team Standup",
        LocalDateTime.parse("2025-05-15T15:00:00"),
        LocalDateTime.parse("2025-05-15T16:00:00")).build();
    Event actualLondonMay15 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-15"))
        .get(0);
    assertEquals(expectedLondonMay15, actualLondonMay15);
  }

  @Test
  public void testAddEvent() {
    Event event = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    timezoneCalendar.addEvent(event);

    Event expectedEvent = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    Event actualEvent = timezoneCalendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    assertEquals(expectedEvent, actualEvent);
  }

  @Test
  public void testAddEventWithDescription() {
    Event event = new EventImpl.EventBuilder(testSubject, testStart, testEnd)
        .description("Important meeting").build();
    timezoneCalendar.addEvent(event);

    Event expectedEvent = new EventImpl.EventBuilder(testSubject, testStart, testEnd)
        .description("Important meeting").build();
    Event actualEvent = timezoneCalendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    assertEquals(expectedEvent, actualEvent);
  }

  @Test
  public void testAddEventWithLocation() {
    Event event = new EventImpl.EventBuilder(testSubject, testStart, testEnd)
        .location("Conference Room A").build();
    timezoneCalendar.addEvent(event);

    Event expectedEvent = new EventImpl.EventBuilder(testSubject, testStart, testEnd)
        .location("Conference Room A").build();
    Event actualEvent = timezoneCalendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    assertEquals(expectedEvent, actualEvent);
  }

  @Test
  public void testAddEventWithStatus() {
    Event event = new EventImpl.EventBuilder(testSubject, testStart, testEnd)
        .status(EventStatus.PRIVATE).build();
    timezoneCalendar.addEvent(event);

    Event expectedEvent = new EventImpl.EventBuilder(testSubject, testStart, testEnd)
        .status(EventStatus.PRIVATE).build();
    Event actualEvent = timezoneCalendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    assertEquals(expectedEvent, actualEvent);
  }

  @Test
  public void testAddEventWithAllProperties() {
    Event event = new EventImpl.EventBuilder(testSubject, testStart, testEnd)
        .description("Team sync meeting")
        .location("Room 301")
        .status(EventStatus.PUBLIC)
        .build();
    timezoneCalendar.addEvent(event);

    Event expectedEvent = new EventImpl.EventBuilder(testSubject, testStart, testEnd)
        .description("Team sync meeting")
        .location("Room 301")
        .status(EventStatus.PUBLIC)
        .build();
    Event actualEvent = timezoneCalendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    assertEquals(expectedEvent, actualEvent);
  }

  @Test
  public void testAddEventInvalid() {
    assertThrows(IllegalArgumentException.class, () ->
        timezoneCalendar.addEvent(null));
  }

  @Test
  public void testAddEventDuplicate() {
    Event event = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    timezoneCalendar.addEvent(event);

    Event duplicate = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    assertThrows(IllegalArgumentException.class, () ->
        timezoneCalendar.addEvent(duplicate));
  }

  @Test
  public void testAddMultipleEvents() {
    Event event1 = new EventImpl.EventBuilder("Meeting 1",
        LocalDateTime.parse("2025-05-06T09:00:00"),
        LocalDateTime.parse("2025-05-06T10:00:00")).build();
    Event event2 = new EventImpl.EventBuilder("Meeting 2",
        LocalDateTime.parse("2025-05-06T14:00:00"),
        LocalDateTime.parse("2025-05-06T15:00:00")).build();

    timezoneCalendar.addEvent(event1);
    timezoneCalendar.addEvent(event2);

    Event expectedEvent1 = new EventImpl.EventBuilder("Meeting 1",
        LocalDateTime.parse("2025-05-06T09:00:00"),
        LocalDateTime.parse("2025-05-06T10:00:00")).build();
    Event actualEvent1 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0);
    assertEquals(expectedEvent1, actualEvent1);

    Event expectedEvent2 = new EventImpl.EventBuilder("Meeting 2",
        LocalDateTime.parse("2025-05-06T14:00:00"),
        LocalDateTime.parse("2025-05-06T15:00:00")).build();
    Event actualEvent2 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(1);
    assertEquals(expectedEvent2, actualEvent2);
  }

  @Test
  public void testComputeEvents() {
    timezoneCalendar.createEvent(testSubject, testStart, testEnd);

    List<Event> foundEvents = timezoneCalendar.computeEvents(testSubject, testStart);
    Event expectedEvent = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    Event actualEvent = foundEvents.get(0);
    assertEquals(expectedEvent, actualEvent);
  }

  @Test
  public void testComputeEventsInvalid() {
    assertThrows(IllegalArgumentException.class, () ->
        timezoneCalendar.computeEvents(null, testStart));
    assertThrows(IllegalArgumentException.class, () ->
        timezoneCalendar.computeEvents(testSubject, null));
  }

  @Test
  public void testComputeEventsNoMatch() {
    timezoneCalendar.createEvent(testSubject, testStart, testEnd);

    List<Event> notFoundBySubject = timezoneCalendar.computeEvents("Different Subject", testStart);
    assertEquals(0, notFoundBySubject.size());

    LocalDateTime differentTime = LocalDateTime.parse("2025-05-06T16:00:00");
    List<Event> notFoundByTime = timezoneCalendar.computeEvents(testSubject, differentTime);
    assertEquals(0, notFoundByTime.size());
  }

  @Test
  public void testComputeEventsMultipleMatches() {
    LocalDateTime sharedStart = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime end1 = LocalDateTime.parse("2025-05-06T15:00:00");
    LocalDateTime end2 = LocalDateTime.parse("2025-05-06T16:00:00");

    timezoneCalendar.createEvent(testSubject, sharedStart, end1);
    timezoneCalendar.createEvent(testSubject, sharedStart, end2);

    List<Event> foundEvents = timezoneCalendar.computeEvents(testSubject, sharedStart);
    assertEquals(2, foundEvents.size());

    Event expectedEvent1 = new EventImpl.EventBuilder(testSubject, sharedStart, end1).build();
    Event actualEvent1 = foundEvents.get(0);
    assertEquals(expectedEvent1, actualEvent1);

    Event expectedEvent2 = new EventImpl.EventBuilder(testSubject, sharedStart, end2).build();
    Event actualEvent2 = foundEvents.get(1);
    assertEquals(expectedEvent2, actualEvent2);
  }

  @Test
  public void testComputeEventsWithDifferentSubjects() {
    LocalDateTime start1 = LocalDateTime.parse("2025-05-06T10:00:00");
    LocalDateTime end1 = LocalDateTime.parse("2025-05-06T11:00:00");
    LocalDateTime start2 = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime end2 = LocalDateTime.parse("2025-05-06T15:00:00");

    timezoneCalendar.createEvent("Meeting A", start1, end1);
    timezoneCalendar.createEvent("Meeting B", start2, end2);

    List<Event> foundMeetingA = timezoneCalendar.computeEvents("Meeting A", start1);
    Event expectedMeetingA = new EventImpl.EventBuilder("Meeting A", start1, end1).build();
    Event actualMeetingA = foundMeetingA.get(0);
    assertEquals(expectedMeetingA, actualMeetingA);

    List<Event> foundMeetingB = timezoneCalendar.computeEvents("Meeting B", start2);
    Event expectedMeetingB = new EventImpl.EventBuilder("Meeting B", start2, end2).build();
    Event actualMeetingB = foundMeetingB.get(0);
    assertEquals(expectedMeetingB, actualMeetingB);
  }

  @Test
  public void testComputeEventsAfterTimezoneChange() {
    LocalDateTime nyStart = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime nyEnd = LocalDateTime.parse("2025-05-06T15:00:00");
    timezoneCalendar.createEvent(testSubject, nyStart, nyEnd);

    timezoneCalendar.setZoneId(ZoneId.of("America/Los_Angeles"));

    LocalDateTime pstStart = LocalDateTime.parse("2025-05-06T11:00:00");
    List<Event> foundEvents = timezoneCalendar.computeEvents(testSubject, pstStart);

    Event expectedEvent = new EventImpl.EventBuilder(testSubject,
        LocalDateTime.parse("2025-05-06T11:00:00"),
        LocalDateTime.parse("2025-05-06T12:00:00")).build();
    Event actualEvent = foundEvents.get(0);
    assertEquals(expectedEvent, actualEvent);

    List<Event> notFound = timezoneCalendar.computeEvents(testSubject, nyStart);
    assertEquals(0, notFound.size());
  }

  @Test
  public void testGetSeriesIdForEventInSeries() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.WEDNESDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-05T11:00:00");
    timezoneCalendar.createEventSeriesRepeatTimesN(testSubject, seriesStart,
        seriesEnd, repeatDays, 3);

    Event event1 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    Event event2 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-07")).get(0);
    Event event3 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-12")).get(0);

    String seriesId1 = timezoneCalendar.getSeriesId(event1.getEventId());
    String seriesId2 = timezoneCalendar.getSeriesId(event2.getEventId());
    String seriesId3 = timezoneCalendar.getSeriesId(event3.getEventId());

    assertNotNull(seriesId1);
    assertEquals(seriesId1, seriesId2);
    assertEquals(seriesId2, seriesId3);
  }

  @Test
  public void testGetSeriesIdForSingleEvent() {
    timezoneCalendar.createEvent(testSubject, testStart, testEnd);

    Event event = timezoneCalendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    String seriesId = timezoneCalendar.getSeriesId(event.getEventId());

    assertNull(seriesId);
  }

  @Test
  public void testGetSeriesIdForDifferentSeries() {
    Set<DayOfWeek> repeatDays1 = new HashSet<>();
    repeatDays1.add(DayOfWeek.MONDAY);
    LocalDateTime series1Start = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime series1End = LocalDateTime.parse("2025-05-05T11:00:00");
    timezoneCalendar.createEventSeriesRepeatTimesN("Series 1", series1Start,
        series1End, repeatDays1, 2);

    Set<DayOfWeek> repeatDays2 = new HashSet<>();
    repeatDays2.add(DayOfWeek.WEDNESDAY);
    LocalDateTime series2Start = LocalDateTime.parse("2025-05-07T14:00:00");
    LocalDateTime series2End = LocalDateTime.parse("2025-05-07T15:00:00");
    timezoneCalendar.createEventSeriesRepeatTimesN("Series 2", series2Start,
        series2End, repeatDays2, 2);

    Event series1Event = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    Event series2Event = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-07")).get(0);

    String seriesId1 = timezoneCalendar.getSeriesId(series1Event.getEventId());
    String seriesId2 = timezoneCalendar.getSeriesId(series2Event.getEventId());

    assertNotNull(seriesId1);
    assertNotNull(seriesId2);
    assertFalse(seriesId1.equals(seriesId2));
  }

  @Test
  public void testAddEventSeries() {
    Event event1 = new EventImpl.EventBuilder(testSubject,
        LocalDateTime.parse("2025-05-05T10:00:00"),
        LocalDateTime.parse("2025-05-05T11:00:00")).build();
    Event event2 = new EventImpl.EventBuilder(testSubject,
        LocalDateTime.parse("2025-05-07T10:00:00"),
        LocalDateTime.parse("2025-05-07T11:00:00")).build();
    Event event3 = new EventImpl.EventBuilder(testSubject,
        LocalDateTime.parse("2025-05-09T10:00:00"),
        LocalDateTime.parse("2025-05-09T11:00:00")).build();

    List<Event> series = List.of(event1, event2, event3);
    timezoneCalendar.addEventSeries(series);

    Event expectedEvent1 = new EventImpl.EventBuilder(testSubject,
        LocalDateTime.parse("2025-05-05T10:00:00"),
        LocalDateTime.parse("2025-05-05T11:00:00")).build();
    Event actualEvent1 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    assertEquals(expectedEvent1, actualEvent1);

    Event expectedEvent2 = new EventImpl.EventBuilder(testSubject,
        LocalDateTime.parse("2025-05-07T10:00:00"),
        LocalDateTime.parse("2025-05-07T11:00:00")).build();
    Event actualEvent2 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-07")).get(0);
    assertEquals(expectedEvent2, actualEvent2);

    Event expectedEvent3 = new EventImpl.EventBuilder(testSubject,
        LocalDateTime.parse("2025-05-09T10:00:00"),
        LocalDateTime.parse("2025-05-09T11:00:00")).build();
    Event actualEvent3 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-09")).get(0);
    assertEquals(expectedEvent3, actualEvent3);
  }

  @Test
  public void testAddEventSeriesCreatesSeriesRelationship() {
    Event event1 = new EventImpl.EventBuilder("Weekly Standup",
        LocalDateTime.parse("2025-05-06T09:00:00"),
        LocalDateTime.parse("2025-05-06T09:30:00")).build();
    Event event2 = new EventImpl.EventBuilder("Weekly Standup",
        LocalDateTime.parse("2025-05-13T09:00:00"),
        LocalDateTime.parse("2025-05-13T09:30:00")).build();

    List<Event> series = List.of(event1, event2);
    timezoneCalendar.addEventSeries(series);

    Event actualEvent1 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0);
    Event actualEvent2 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-13")).get(0);

    String seriesId1 = timezoneCalendar.getSeriesId(actualEvent1.getEventId());
    String seriesId2 = timezoneCalendar.getSeriesId(actualEvent2.getEventId());

    assertEquals(seriesId1, seriesId2);
  }

  @Test
  public void testAddEventSeriesWithProperties() {
    Event event1 = new EventImpl.EventBuilder("Team Review",
        LocalDateTime.parse("2025-05-05T14:00:00"),
        LocalDateTime.parse("2025-05-05T15:00:00"))
        .location("Conference Room B")
        .description("Weekly team review")
        .status(EventStatus.PRIVATE)
        .build();
    Event event2 = new EventImpl.EventBuilder("Team Review",
        LocalDateTime.parse("2025-05-12T14:00:00"),
        LocalDateTime.parse("2025-05-12T15:00:00"))
        .location("Conference Room B")
        .description("Weekly team review")
        .status(EventStatus.PRIVATE)
        .build();

    List<Event> series = List.of(event1, event2);
    timezoneCalendar.addEventSeries(series);

    Event expectedEvent1 = new EventImpl.EventBuilder("Team Review",
        LocalDateTime.parse("2025-05-05T14:00:00"),
        LocalDateTime.parse("2025-05-05T15:00:00"))
        .location("Conference Room B")
        .description("Weekly team review")
        .status(EventStatus.PRIVATE)
        .build();
    Event actualEvent1 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    assertEquals(expectedEvent1, actualEvent1);

    Event expectedEvent2 = new EventImpl.EventBuilder("Team Review",
        LocalDateTime.parse("2025-05-12T14:00:00"),
        LocalDateTime.parse("2025-05-12T15:00:00"))
        .location("Conference Room B")
        .description("Weekly team review")
        .status(EventStatus.PRIVATE)
        .build();
    Event actualEvent2 = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-12")).get(0);
    assertEquals(expectedEvent2, actualEvent2);
  }

  @Test
  public void testAddEventSeriesDuplicate() {
    timezoneCalendar.createEvent(testSubject, testStart, testEnd);

    Event duplicate = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    Event another = new EventImpl.EventBuilder("Another Meeting",
        LocalDateTime.parse("2025-05-07T10:00:00"),
        LocalDateTime.parse("2025-05-07T11:00:00")).build();

    List<Event> series = List.of(duplicate, another);
    assertThrows(IllegalArgumentException.class, () ->
        timezoneCalendar.addEventSeries(series));
  }

  @Test
  public void testAddEventSeriesEmpty() {
    List<Event> emptySeries = List.of();
    timezoneCalendar.addEventSeries(emptySeries);

    List<Event> events = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-06"));
    assertEquals(0, events.size());
  }

  @Test
  public void testSetNameDoesNotAffectEvents() {
    timezoneCalendar.createEvent(testSubject, testStart, testEnd);

    Event expectedBeforeRename =
        new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    Event actualBeforeRename = timezoneCalendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    assertEquals(expectedBeforeRename, actualBeforeRename);

    timezoneCalendar.setName("Renamed Calendar");

    Event expectedAfterRename = new EventImpl.EventBuilder(testSubject, testStart, testEnd).build();
    Event actualAfterRename = timezoneCalendar.getEventsOnDate(testStart.toLocalDate()).get(0);
    assertEquals(expectedAfterRename, actualAfterRename);
  }

  @Test
  public void testSetZoneIdPreservesEventCount() {
    timezoneCalendar.createEvent("Event 1",
        LocalDateTime.parse("2025-05-06T09:00:00"),
        LocalDateTime.parse("2025-05-06T10:00:00"));
    timezoneCalendar.createEvent("Event 2",
        LocalDateTime.parse("2025-05-06T14:00:00"),
        LocalDateTime.parse("2025-05-06T15:00:00"));

    int countBeforeConversion = timezoneCalendar.getEventCount();
    timezoneCalendar.setZoneId(ZoneId.of("Europe/Paris"));
    int countAfterConversion = timezoneCalendar.getEventCount();

    assertEquals(countBeforeConversion, countAfterConversion);
  }

  @Test
  public void testMultipleTimezoneConversions() {
    LocalDateTime nyStart = LocalDateTime.parse("2025-05-06T14:00:00");
    LocalDateTime nyEnd = LocalDateTime.parse("2025-05-06T15:00:00");
    timezoneCalendar.createEvent(testSubject, nyStart, nyEnd);

    timezoneCalendar.setZoneId(ZoneId.of("Europe/London"));
    Event expectedLondon = new EventImpl.EventBuilder(testSubject,
        LocalDateTime.parse("2025-05-06T19:00:00"),
        LocalDateTime.parse("2025-05-06T20:00:00")).build();
    Event actualLondon = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0);
    assertEquals(expectedLondon, actualLondon);

    timezoneCalendar.setZoneId(ZoneId.of("Asia/Tokyo"));
    Event expectedTokyo = new EventImpl.EventBuilder(testSubject,
        LocalDateTime.parse("2025-05-07T03:00:00"),
        LocalDateTime.parse("2025-05-07T04:00:00")).build();
    Event actualTokyo = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-07")).get(0);
    assertEquals(expectedTokyo, actualTokyo);

    timezoneCalendar.setZoneId(ZoneId.of("America/New_York"));
    Event expectedBackToNy = new EventImpl.EventBuilder(testSubject, nyStart, nyEnd).build();
    Event actualBackToNy = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-06")).get(0);
    assertEquals(expectedBackToNy, actualBackToNy);
  }

  @Test
  public void testComputeEventsInSeriesWithMultipleOccurrences() {
    Set<DayOfWeek> repeatDays = new HashSet<>();
    repeatDays.add(DayOfWeek.MONDAY);
    repeatDays.add(DayOfWeek.WEDNESDAY);
    repeatDays.add(DayOfWeek.FRIDAY);

    LocalDateTime seriesStart = LocalDateTime.parse("2025-05-05T10:00:00");
    LocalDateTime seriesEnd = LocalDateTime.parse("2025-05-05T11:00:00");
    timezoneCalendar.createEventSeriesRepeatTimesN("Recurring Task", seriesStart,
        seriesEnd, repeatDays, 6);

    LocalDateTime occurrence1Start = LocalDateTime.parse("2025-05-05T10:00:00");
    List<Event> found1 = timezoneCalendar.computeEvents("Recurring Task", occurrence1Start);
    Event expected1 = new EventImpl.EventBuilder("Recurring Task",
        LocalDateTime.parse("2025-05-05T10:00:00"),
        LocalDateTime.parse("2025-05-05T11:00:00")).build();
    assertEquals(expected1, found1.get(0));

    LocalDateTime occurrence2Start = LocalDateTime.parse("2025-05-07T10:00:00");
    List<Event> found2 = timezoneCalendar.computeEvents("Recurring Task", occurrence2Start);
    Event expected2 = new EventImpl.EventBuilder("Recurring Task",
        LocalDateTime.parse("2025-05-07T10:00:00"),
        LocalDateTime.parse("2025-05-07T11:00:00")).build();
    assertEquals(expected2, found2.get(0));

    LocalDateTime occurrence3Start = LocalDateTime.parse("2025-05-09T10:00:00");
    List<Event> found3 = timezoneCalendar.computeEvents("Recurring Task", occurrence3Start);
    Event expected3 = new EventImpl.EventBuilder("Recurring Task",
        LocalDateTime.parse("2025-05-09T10:00:00"),
        LocalDateTime.parse("2025-05-09T11:00:00")).build();
    assertEquals(expected3, found3.get(0));
  }

  @Test
  public void testAddEventOnDifferentDays() {
    Event monday = new EventImpl.EventBuilder("Monday Meeting",
        LocalDateTime.parse("2025-05-05T10:00:00"),
        LocalDateTime.parse("2025-05-05T11:00:00")).build();
    Event wednesday = new EventImpl.EventBuilder("Wednesday Meeting",
        LocalDateTime.parse("2025-05-07T14:00:00"),
        LocalDateTime.parse("2025-05-07T15:00:00")).build();
    Event friday = new EventImpl.EventBuilder("Friday Meeting",
        LocalDateTime.parse("2025-05-09T09:00:00"),
        LocalDateTime.parse("2025-05-09T10:00:00")).build();

    timezoneCalendar.addEvent(monday);
    timezoneCalendar.addEvent(wednesday);
    timezoneCalendar.addEvent(friday);

    Event expectedMonday = new EventImpl.EventBuilder("Monday Meeting",
        LocalDateTime.parse("2025-05-05T10:00:00"),
        LocalDateTime.parse("2025-05-05T11:00:00")).build();
    Event actualMonday = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-05")).get(0);
    assertEquals(expectedMonday, actualMonday);

    Event expectedWednesday = new EventImpl.EventBuilder("Wednesday Meeting",
        LocalDateTime.parse("2025-05-07T14:00:00"),
        LocalDateTime.parse("2025-05-07T15:00:00")).build();
    Event actualWednesday = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-07")).get(0);
    assertEquals(expectedWednesday, actualWednesday);

    Event expectedFriday = new EventImpl.EventBuilder("Friday Meeting",
        LocalDateTime.parse("2025-05-09T09:00:00"),
        LocalDateTime.parse("2025-05-09T10:00:00")).build();
    Event actualFriday = timezoneCalendar.getEventsOnDate(LocalDate.parse("2025-05-09")).get(0);
    assertEquals(expectedFriday, actualFriday);
  }
}
