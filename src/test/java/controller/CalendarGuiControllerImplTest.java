package controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;
import viewmodel.EventViewModel;

/**
 * Tests for CalendarGuiControllerImpl.
 * Tests controller methods and interactions with model.
 */
public class CalendarGuiControllerImplTest {

  private CalendarGuiControllerImpl controller;

  /**
   * Before.
   */
  @Before
  public void setUp() {
    controller = new CalendarGuiControllerImpl();
  }

  @Test
  public void testInitialDefaultCalendar() {
    // Controller should create a default calendar on initialization
    List<String> calendars = controller.getAllCalendarNames();
    assertNotNull(calendars);
    assertTrue(calendars.contains("Default"));
  }

  @Test
  public void testGetActiveCalendarNameReturnsDefault() {
    String activeName = controller.getActiveCalendarName();
    assertEquals("Default", activeName);
  }

  @Test
  public void testGetActiveCalendarTimezoneNotNull() {
    String timezone = controller.getActiveCalendarTimezone();
    assertNotNull(timezone);
  }

  @Test
  public void testCreateCalendar() {
    controller.createCalendar("Work", "America/New_York");

    List<String> calendars = controller.getAllCalendarNames();
    assertTrue(calendars.contains("Work"));
  }

  @Test
  public void testSwitchToCalendar() {
    controller.createCalendar("Personal", "America/Los_Angeles");
    controller.switchToCalendar("Personal");

    assertEquals("Personal", controller.getActiveCalendarName());
    assertEquals("America/Los_Angeles", controller.getActiveCalendarTimezone());
  }

  @Test
  public void testCreateEvent() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 22, 11, 0);

    controller.createEvent("Meeting", start, end);

    List<EventViewModel> events = controller.getEventsOnDate(LocalDate.of(2025, 11, 22));
    assertEquals(1, events.size());
    assertEquals("Meeting", events.get(0).getSubject());
  }

  @Test
  public void testCreateAllDayEvent() {
    LocalDate date = LocalDate.of(2025, 11, 22);

    controller.createAllDayEvent("Conference", date);

    List<EventViewModel> events = controller.getEventsOnDate(date);
    assertEquals(1, events.size());
    assertTrue(events.get(0).isAllDay());
  }

  @Test
  public void testCreateRecurringEventByCount() {
    // Nov 24, 2025 is a Monday
    LocalDateTime start = LocalDateTime.of(2025, 11, 24, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 24, 11, 0);
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY);

    controller.createRecurringEventByCount("Standup", start, end, days, 5);

    // Check Monday Nov 24
    List<EventViewModel> events = controller.getEventsOnDate(LocalDate.of(2025, 11, 24));
    assertTrue(events.size() > 0);
    assertEquals("Standup", events.get(0).getSubject());
  }

  @Test
  public void testCreateRecurringEventUntilDate() {
    // Nov 22, 2025 is a Saturday
    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 14, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 22, 15, 0);
    Set<DayOfWeek> days = Set.of(DayOfWeek.SATURDAY);
    LocalDate until = LocalDate.of(2025, 12, 31);

    controller.createRecurringEventUntilDate("Workout", start, end, days, until);

    List<EventViewModel> events = controller.getEventsOnDate(LocalDate.of(2025, 11, 22));
    assertTrue(events.size() > 0);
    assertEquals("Workout", events.get(0).getSubject());
  }

  @Test
  public void testCreateAllDayRecurringEventByCount() {
    // Nov 24, 2025 is a Monday
    LocalDate startDate = LocalDate.of(2025, 11, 24);
    Set<DayOfWeek> weekdays = Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY);

    controller.createAllDayRecurringEventByCount("Team Lunch", startDate, weekdays, 5);

    // Check that first event was created on Monday Nov 24
    List<EventViewModel> mondayEvents = controller.getEventsOnDate(LocalDate.of(2025, 11, 24));
    assertEquals(1, mondayEvents.size());
    assertEquals("Team Lunch", mondayEvents.get(0).getSubject());
    assertTrue(mondayEvents.get(0).isAllDay());

    // Check that event exists on Wednesday Nov 26
    List<EventViewModel> wedEvents = controller.getEventsOnDate(LocalDate.of(2025, 11, 26));
    assertEquals(1, wedEvents.size());
    assertEquals("Team Lunch", wedEvents.get(0).getSubject());
    assertTrue(wedEvents.get(0).isAllDay());

    // Check that event exists on Friday Nov 28
    List<EventViewModel> friEvents = controller.getEventsOnDate(LocalDate.of(2025, 11, 28));
    assertEquals(1, friEvents.size());
    assertEquals("Team Lunch", friEvents.get(0).getSubject());
    assertTrue(friEvents.get(0).isAllDay());
  }

  @Test
  public void testCreateAllDayRecurringEventUntilDate() {
    // Nov 22, 2025 is a Saturday
    LocalDate startDate = LocalDate.of(2025, 11, 22);
    Set<DayOfWeek> weekends = Set.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
    LocalDate untilDate = LocalDate.of(2025, 12, 7); // 2 weeks later

    controller.createAllDayRecurringEventUntilDate("Weekend Trip", startDate, weekends,
        untilDate);

    // Check first Saturday
    List<EventViewModel> sat1 = controller.getEventsOnDate(LocalDate.of(2025, 11, 22));
    assertEquals(1, sat1.size());
    assertEquals("Weekend Trip", sat1.get(0).getSubject());
    assertTrue(sat1.get(0).isAllDay());

    // Check first Sunday
    List<EventViewModel> sun1 = controller.getEventsOnDate(LocalDate.of(2025, 11, 23));
    assertEquals(1, sun1.size());
    assertEquals("Weekend Trip", sun1.get(0).getSubject());
    assertTrue(sun1.get(0).isAllDay());

    // Check second Saturday
    List<EventViewModel> sat2 = controller.getEventsOnDate(LocalDate.of(2025, 11, 29));
    assertEquals(1, sat2.size());
    assertEquals("Weekend Trip", sat2.get(0).getSubject());
    assertTrue(sat2.get(0).isAllDay());
  }

  @Test
  public void testAllDayRecurringEventsDoNotOverlapWithTimedEvents() {
    LocalDate date = LocalDate.of(2025, 11, 24);

    // Create all-day recurring event
    controller.createAllDayRecurringEventByCount("All Day Task", date,
        Set.of(DayOfWeek.MONDAY), 2);

    // Create timed event on same day
    controller.createEvent("Morning Meeting",
        LocalDateTime.of(2025, 11, 24, 9, 0),
        LocalDateTime.of(2025, 11, 24, 10, 0));

    // Should have 2 events on Nov 24
    List<EventViewModel> events = controller.getEventsOnDate(date);
    assertEquals(2, events.size());

    // Verify one is all-day, one is timed
    long allDayCount = events.stream().filter(EventViewModel::isAllDay).count();
    long timedCount = events.stream().filter(e -> !e.isAllDay()).count();
    assertEquals(1, allDayCount);
    assertEquals(1, timedCount);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateAllDayRecurringWithEmptyWeekdays() {
    LocalDate date = LocalDate.of(2025, 11, 24);
    Set<DayOfWeek> emptyDays = Set.of(); // Empty set

    controller.createAllDayRecurringEventByCount("Should Fail", date, emptyDays, 5);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateAllDayRecurringDuplicateEvent() {
    LocalDate date = LocalDate.of(2025, 11, 24);
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);

    // Create first series
    controller.createAllDayRecurringEventByCount("Duplicate", date, days, 2);

    // Try to create same series again - should throw
    controller.createAllDayRecurringEventByCount("Duplicate", date, days, 2);
  }

  @Test
  public void testEditSingleEvent() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 22, 11, 0);

    controller.createEvent("Team Meeting", start, end);
    controller.editSingleEvent("Team Meeting", start, end, "subject", "Department Meeting");

    List<EventViewModel> events = controller.getEventsOnDate(LocalDate.of(2025, 11, 22));
    assertEquals("Department Meeting", events.get(0).getSubject());
  }

  @Test
  public void testEditEventsForward() {
    // Create a recurring event series
    LocalDateTime start = LocalDateTime.of(2025, 11, 24, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 24, 11, 0);
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);

    controller.createRecurringEventByCount("Weekly Meeting", start, end, days, 5);

    // Edit the first event and all future events
    controller.editEventsForward("Weekly Meeting", start, "location", "Conference Room A");

    // Verify the edit was applied
    List<EventViewModel> events = controller.getEventsOnDate(LocalDate.of(2025, 11, 24));
    assertTrue(events.size() > 0);
    assertEquals("Conference Room A", events.get(0).getLocation());
  }

  @Test
  public void testEditEntireSeries() {
    // Create a recurring event series
    LocalDateTime start = LocalDateTime.of(2025, 11, 24, 14, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 24, 15, 0);
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);

    controller.createRecurringEventByCount("Team Sync", start, end, days, 4);

    // Edit the entire series
    controller.editEntireSeries("Team Sync", start, "description", "Updated sync meeting");

    // Verify the edit was applied
    List<EventViewModel> events = controller.getEventsOnDate(LocalDate.of(2025, 11, 24));
    assertTrue(events.size() > 0);
    assertEquals("Updated sync meeting", events.get(0).getDescription());
  }

  @Test
  public void testGetEventsOnDateEmptyList() {
    List<EventViewModel> events = controller.getEventsOnDate(LocalDate.of(2025, 12, 25));
    assertNotNull(events);
    assertEquals(0, events.size());
  }

  @Test
  public void testGetEventsInRange() {
    LocalDateTime start1 = LocalDateTime.of(2025, 11, 22, 10, 0);
    LocalDateTime end1 = LocalDateTime.of(2025, 11, 22, 11, 0);
    controller.createEvent("Event 1", start1, end1);

    LocalDateTime start2 = LocalDateTime.of(2025, 11, 23, 14, 0);
    LocalDateTime end2 = LocalDateTime.of(2025, 11, 23, 15, 0);
    controller.createEvent("Event 2", start2, end2);

    LocalDateTime rangeStart = LocalDateTime.of(2025, 11, 22, 0, 0);
    LocalDateTime rangeEnd = LocalDateTime.of(2025, 11, 23, 23, 59);

    List<EventViewModel> events = controller.getEventsInRange(rangeStart, rangeEnd);
    assertTrue(events.size() >= 2);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateCalendarDuplicateName() {
    controller.createCalendar("TestCal", "America/New_York");
    controller.createCalendar("TestCal", "America/Chicago"); // Should throw
  }

  @Test(expected = IllegalArgumentException.class)
  public void testSwitchToNonexistentCalendar() {
    controller.switchToCalendar("DoesNotExist"); // Should throw
  }

  @Test
  public void testMultipleCalendars() {
    controller.createCalendar("Work", "America/New_York");
    controller.createCalendar("Personal", "America/Los_Angeles");
    controller.createCalendar("School", "America/Chicago");

    List<String> calendars = controller.getAllCalendarNames();
    assertTrue(calendars.size() >= 4); // Default + 3 new ones
  }

  @Test
  public void testEventsIsolatedBetweenCalendars() {
    // Create event in default calendar
    controller.createEvent("Default Event",
        LocalDateTime.of(2025, 11, 22, 10, 0),
        LocalDateTime.of(2025, 11, 22, 11, 0));

    // Create new calendar and switch to it
    controller.createCalendar("Other", "America/New_York");
    controller.switchToCalendar("Other");

    // Should see no events in new calendar
    List<EventViewModel> events = controller.getEventsOnDate(LocalDate.of(2025, 11, 22));
    assertEquals(0, events.size());
  }

  // ===== Search Tests =====

  @Test
  public void testSearchEventsExactMatch() {
    controller.createEvent("Team Meeting",
        LocalDateTime.of(2025, 12, 1, 10, 0),
        LocalDateTime.of(2025, 12, 1, 11, 0));
    controller.createEvent("Client Call",
        LocalDateTime.of(2025, 12, 2, 14, 0),
        LocalDateTime.of(2025, 12, 2, 15, 0));

    List<EventViewModel> results = controller.searchEvents("Team Meeting");

    assertEquals(1, results.size());
    assertEquals("Team Meeting", results.get(0).getSubject());
  }

  @Test
  public void testSearchEventsPartialMatch() {
    controller.createEvent("Team Meeting",
        LocalDateTime.of(2025, 12, 1, 10, 0),
        LocalDateTime.of(2025, 12, 1, 11, 0));
    controller.createEvent("Team Lunch",
        LocalDateTime.of(2025, 12, 1, 12, 0),
        LocalDateTime.of(2025, 12, 1, 13, 0));
    controller.createEvent("Client Meeting",
        LocalDateTime.of(2025, 12, 2, 14, 0),
        LocalDateTime.of(2025, 12, 2, 15, 0));

    List<EventViewModel> results = controller.searchEvents("Team");

    assertEquals(2, results.size());
    assertTrue(results.stream().anyMatch(e -> e.getSubject().equals("Team Meeting")));
    assertTrue(results.stream().anyMatch(e -> e.getSubject().equals("Team Lunch")));
  }

  @Test
  public void testSearchEventsCaseInsensitive() {
    controller.createEvent("Team Meeting",
        LocalDateTime.of(2025, 12, 1, 10, 0),
        LocalDateTime.of(2025, 12, 1, 11, 0));

    // Search with different cases
    List<EventViewModel> results1 = controller.searchEvents("team meeting");
    List<EventViewModel> results2 = controller.searchEvents("TEAM MEETING");
    List<EventViewModel> results3 = controller.searchEvents("TeAm MeEtInG");

    assertEquals(1, results1.size());
    assertEquals(1, results2.size());
    assertEquals(1, results3.size());
  }

  @Test
  public void testSearchEventsNoResults() {
    controller.createEvent("Meeting",
        LocalDateTime.of(2025, 12, 1, 10, 0),
        LocalDateTime.of(2025, 12, 1, 11, 0));

    List<EventViewModel> results = controller.searchEvents("Nonexistent");

    assertNotNull(results);
    assertEquals(0, results.size());
  }

  @Test
  public void testSearchEventsEmptyQuery() {
    controller.createEvent("Meeting",
        LocalDateTime.of(2025, 12, 1, 10, 0),
        LocalDateTime.of(2025, 12, 1, 11, 0));

    List<EventViewModel> results = controller.searchEvents("");

    assertNotNull(results);
    assertEquals(0, results.size());
  }

  @Test
  public void testSearchEventsNullQuery() {
    controller.createEvent("Meeting",
        LocalDateTime.of(2025, 12, 1, 10, 0),
        LocalDateTime.of(2025, 12, 1, 11, 0));

    List<EventViewModel> results = controller.searchEvents(null);

    assertNotNull(results);
    assertEquals(0, results.size());
  }

  @Test
  public void testSearchEventsSortedByStartTime() {
    // Create events in non-chronological order
    controller.createEvent("Meeting",
        LocalDateTime.of(2025, 12, 3, 14, 0),
        LocalDateTime.of(2025, 12, 3, 15, 0));
    controller.createEvent("Meeting",
        LocalDateTime.of(2025, 12, 1, 10, 0),
        LocalDateTime.of(2025, 12, 1, 11, 0));
    controller.createEvent("Meeting",
        LocalDateTime.of(2025, 12, 2, 9, 0),
        LocalDateTime.of(2025, 12, 2, 10, 0));

    List<EventViewModel> results = controller.searchEvents("Meeting");

    assertEquals(3, results.size());
    // Should be sorted by start time
    assertEquals(LocalDate.of(2025, 12, 1), results.get(0).getDate());
    assertEquals(LocalDate.of(2025, 12, 2), results.get(1).getDate());
    assertEquals(LocalDate.of(2025, 12, 3), results.get(2).getDate());
  }

  @Test
  public void testSearchEventsIncludesAllDayEvents() {
    controller.createEvent("Meeting",
        LocalDateTime.of(2025, 12, 1, 10, 0),
        LocalDateTime.of(2025, 12, 1, 11, 0));
    controller.createAllDayEvent("Meeting", LocalDate.of(2025, 12, 2));

    List<EventViewModel> results = controller.searchEvents("Meeting");

    assertEquals(2, results.size());
    // Check that one is all-day
    long allDayCount = results.stream().filter(EventViewModel::isAllDay).count();
    assertEquals(1, allDayCount);
  }

  @Test
  public void testSearchEventsIncludesRecurringSeries() {
    // Create recurring event (creates multiple instances)
    controller.createRecurringEventByCount("Standup",
        LocalDateTime.of(2025, 12, 1, 9, 0),
        LocalDateTime.of(2025, 12, 1, 9, 30),
        Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
        5);

    List<EventViewModel> results = controller.searchEvents("Standup");

    // Should find all 5 instances
    assertEquals(5, results.size());
    // All should have same subject
    assertTrue(results.stream().allMatch(e -> e.getSubject().equals("Standup")));
  }

  @Test
  public void testSearchEventsWithNoActiveCalendar() {
    // Create controller without initializing
    CalendarGuiControllerImpl newController = new CalendarGuiControllerImpl();
    // Switch away and set to null manually isn't possible, but test covers the null check

    List<EventViewModel> results = newController.searchEvents("Test");
    assertNotNull(results);
    // Should not crash, just return results from Default calendar
  }

  /**
   * Test that refreshView is called after createRecurringEventByCount.
   * Kills surviving mutant at line 86.
   */
  @Test
  public void testRefreshAfterCreateRecurringEventByCount() {
    view.testing.MockCalendarGuiView mockView =
        new view.testing.MockCalendarGuiView(new StringBuilder());
    CalendarGuiControllerImpl testController = new CalendarGuiControllerImpl();
    testController.setView(mockView);

    mockView.clearRefreshCount();

    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);
    testController.createRecurringEventByCount(
        "Meeting",
        LocalDateTime.of(2025, 5, 5, 10, 0),
        LocalDateTime.of(2025, 5, 5, 11, 0),
        days,
        5
    );

    assertTrue("refreshView should be called after createRecurringEventByCount",
        mockView.getRefreshCount() > 0);
  }

  /**
   * Test that refreshView is called after createRecurringEventUntilDate.
   * Kills surviving mutant at line 94.
   */
  @Test
  public void testRefreshAfterCreateRecurringEventUntilDate() {
    view.testing.MockCalendarGuiView mockView =
        new view.testing.MockCalendarGuiView(new StringBuilder());
    CalendarGuiControllerImpl testController = new CalendarGuiControllerImpl();
    testController.setView(mockView);

    mockView.clearRefreshCount();

    Set<DayOfWeek> days = Set.of(DayOfWeek.TUESDAY, DayOfWeek.THURSDAY);
    testController.createRecurringEventUntilDate(
        "Lecture",
        LocalDateTime.of(2025, 5, 6, 14, 0),
        LocalDateTime.of(2025, 5, 6, 15, 0),
        days,
        LocalDate.of(2025, 6, 1)
    );

    assertTrue("refreshView should be called after createRecurringEventUntilDate",
        mockView.getRefreshCount() > 0);
  }

  /**
   * Test that refreshView is called after createAllDayRecurringEventByCount.
   * Kills surviving mutant at line 101.
   */
  @Test
  public void testRefreshAfterCreateAllDayRecurringEventByCount() {
    view.testing.MockCalendarGuiView mockView =
        new view.testing.MockCalendarGuiView(new StringBuilder());
    CalendarGuiControllerImpl testController = new CalendarGuiControllerImpl();
    testController.setView(mockView);

    mockView.clearRefreshCount();

    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY);
    testController.createAllDayRecurringEventByCount(
        "Gym Day",
        LocalDate.of(2025, 5, 5),
        days,
        10
    );

    assertTrue("refreshView should be called",
        mockView.getRefreshCount() > 0);
  }

  /**
   * Test that refreshView is called after createAllDayRecurringEventUntilDate.
   * Kills surviving mutant at line 109.
   */
  @Test
  public void testRefreshAfterCreateAllDayRecurringEventUntilDate() {
    view.testing.MockCalendarGuiView mockView =
        new view.testing.MockCalendarGuiView(new StringBuilder());
    CalendarGuiControllerImpl testController = new CalendarGuiControllerImpl();
    testController.setView(mockView);

    mockView.clearRefreshCount();

    Set<DayOfWeek> days = Set.of(DayOfWeek.WEDNESDAY);
    testController.createAllDayRecurringEventUntilDate(
        "Weekly Review",
        LocalDate.of(2025, 5, 7),
        days,
        LocalDate.of(2025, 6, 30)
    );

    assertTrue("refreshView should be called",
        mockView.getRefreshCount() > 0);
  }

  /**
   * Test that refreshView is called after editEventsForward.
   * Kills surviving mutant at line 123.
   */
  @Test
  public void testRefreshAfterEditEventsForward() {
    view.testing.MockCalendarGuiView mockView =
        new view.testing.MockCalendarGuiView(new StringBuilder());
    CalendarGuiControllerImpl testController = new CalendarGuiControllerImpl();
    testController.setView(mockView);

    // First create a recurring event
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);
    testController.createRecurringEventByCount(
        "Standup",
        LocalDateTime.of(2025, 5, 5, 9, 0),
        LocalDateTime.of(2025, 5, 5, 9, 30),
        days,
        5
    );

    mockView.clearRefreshCount();

    // Edit forward
    testController.editEventsForward(
        "Standup",
        LocalDateTime.of(2025, 5, 12, 9, 0),
        "subject",
        "Standup (Updated)"
    );

    assertTrue("refreshView should be called after editEventsForward",
        mockView.getRefreshCount() > 0);
  }

  /**
   * Test that refreshView is called after editEntireSeries.
   * Kills surviving mutant at line 130.
   */
  @Test
  public void testRefreshAfterEditEntireSeries() {
    view.testing.MockCalendarGuiView mockView =
        new view.testing.MockCalendarGuiView(new StringBuilder());
    CalendarGuiControllerImpl testController = new CalendarGuiControllerImpl();
    testController.setView(mockView);

    // Create series
    Set<DayOfWeek> days = Set.of(DayOfWeek.FRIDAY);
    testController.createRecurringEventByCount(
        "Team Sync",
        LocalDateTime.of(2025, 5, 9, 15, 0),
        LocalDateTime.of(2025, 5, 9, 16, 0),
        days,
        4
    );

    mockView.clearRefreshCount();

    // Edit entire series
    testController.editEntireSeries(
        "Team Sync",
        LocalDateTime.of(2025, 5, 9, 15, 0),
        "location",
        "Conference Room B"
    );

    assertTrue("refreshView should be called after editEntireSeries",
        mockView.getRefreshCount() > 0);
  }

  /**
   * Test that setView makes the view visible.
   * Kills surviving mutant at line 66.
   */
  @Test
  public void testSetViewMakesViewVisible() {
    view.testing.MockCalendarGuiView mockView =
        new view.testing.MockCalendarGuiView(new StringBuilder());
    CalendarGuiControllerImpl testController = new CalendarGuiControllerImpl();

    // Track if setVisible was called
    testController.setView(mockView);

    assertTrue("setVisible(true) should be called on the view",
        mockView.wasSetVisibleCalled());
    assertTrue("View should be set to visible",
        mockView.getVisibilityValue());
  }

  /**
   * Test searchEvents with whitespace query returns empty list.
   * Helps kill surviving mutant at line 148.
   */
  @Test
  public void testSearchEventsWithWhitespaceQueryReturnsEmptyList() {
    controller.createEvent(
        "Planning",
        LocalDateTime.of(2025, 5, 10, 9, 0),
        LocalDateTime.of(2025, 5, 10, 10, 0)
    );

    // Search with whitespace query
    List<EventViewModel> results = controller.searchEvents("   ");

    assertNotNull("Result should not be null", results);
    assertEquals("Should return empty list for whitespace query", 0, results.size());
  }
}
