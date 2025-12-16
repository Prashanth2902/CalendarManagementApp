package controller.testing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import model.testing.FakeAppendable;
import org.junit.Before;
import org.junit.Test;
import viewmodel.EventViewModel;

/**
 * Tests for MockCalendarGuiController to ensure all mock methods work correctly.
 * This ensures the mock properly logs all method calls and returns expected values.
 * Also tests exception handling in catch blocks using FakeAppendable.
 */
public class MockCalendarGuiControllerTest {

  private StringBuilder log;
  private MockCalendarGuiController mockController;

  /**
   * Before.
   */
  @Before
  public void setUp() {
    log = new StringBuilder();
    mockController = new MockCalendarGuiController(log);
  }

  // ===== Tests for Normal Logging Behavior =====

  @Test
  public void testCreateEventLogsCorrectly() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 22, 11, 0);

    mockController.createEvent("Meeting", start, end);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("createEvent"));
    assertTrue(logOutput.contains("Meeting"));
    assertTrue(logOutput.contains("2025-11-22T10:00"));
    assertTrue(logOutput.contains("2025-11-22T11:00"));
  }

  @Test
  public void testCreateAllDayEventLogsCorrectly() {
    LocalDate date = LocalDate.of(2025, 11, 22);

    mockController.createAllDayEvent("Conference", date);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("createAllDayEvent"));
    assertTrue(logOutput.contains("Conference"));
    assertTrue(logOutput.contains("2025-11-22"));
  }

  @Test
  public void testCreateRecurringEventByCountLogsCorrectly() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 24, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 24, 11, 0);
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);

    mockController.createRecurringEventByCount("Standup", start, end, days, 5);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("createRecurringEventByCount"));
    assertTrue(logOutput.contains("Standup"));
    assertTrue(logOutput.contains("count=5"));
  }

  @Test
  public void testCreateRecurringEventUntilDateLogsCorrectly() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 14, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 22, 15, 0);
    Set<DayOfWeek> days = Set.of(DayOfWeek.FRIDAY);
    LocalDate until = LocalDate.of(2025, 12, 31);

    mockController.createRecurringEventUntilDate("Workout", start, end, days, until);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("createRecurringEventUntilDate"));
    assertTrue(logOutput.contains("Workout"));
    assertTrue(logOutput.contains("until=2025-12-31"));
  }

  @Test
  public void testCreateAllDayRecurringEventByCountLogsCorrectly() {
    LocalDate date = LocalDate.of(2025, 11, 24);
    Set<DayOfWeek> weekdays = Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY);

    mockController.createAllDayRecurringEventByCount("Team Lunch", date, weekdays, 5);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("createAllDayRecurringEventByCount"));
    assertTrue(logOutput.contains("Team Lunch"));
    assertTrue(logOutput.contains("2025-11-24"));
    // Check for each day individually since Set order is not guaranteed
    assertTrue(logOutput.contains("MONDAY"));
    assertTrue(logOutput.contains("WEDNESDAY"));
    assertTrue(logOutput.contains("FRIDAY"));
    assertTrue(logOutput.contains("count=5"));
  }

  @Test
  public void testCreateAllDayRecurringEventUntilDateLogsCorrectly() {
    LocalDate startDate = LocalDate.of(2025, 11, 22);
    Set<DayOfWeek> weekends = Set.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
    LocalDate untilDate = LocalDate.of(2025, 12, 31);

    mockController.createAllDayRecurringEventUntilDate("Weekend Trip", startDate, weekends,
        untilDate);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("createAllDayRecurringEventUntilDate"));
    assertTrue(logOutput.contains("Weekend Trip"));
    assertTrue(logOutput.contains("2025-11-22"));
    assertTrue(logOutput.contains("SATURDAY"));
    assertTrue(logOutput.contains("SUNDAY"));
    assertTrue(logOutput.contains("until=2025-12-31"));
  }

  @Test
  public void testEditSingleEventLogsCorrectly() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 22, 11, 0);

    mockController.editSingleEvent("Meeting", start, end, "subject", "Updated Meeting");

    String logOutput = log.toString();
    assertTrue(logOutput.contains("editSingleEvent"));
    assertTrue(logOutput.contains("Meeting"));
    assertTrue(logOutput.contains("subject=Updated Meeting"));
  }

  @Test
  public void testEditEventsForwardLogsCorrectly() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 10, 0);

    mockController.editEventsForward("Recurring Event", start, "location", "Room 101");

    String logOutput = log.toString();
    assertTrue(logOutput.contains("editEventsForward"));
    assertTrue(logOutput.contains("Recurring Event"));
    assertTrue(logOutput.contains("location=Room 101"));
  }

  @Test
  public void testEditEntireSeriesLogsCorrectly() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 10, 0);

    mockController.editEntireSeries("Series Event", start, "description", "New description");

    String logOutput = log.toString();
    assertTrue(logOutput.contains("editEntireSeries"));
    assertTrue(logOutput.contains("Series Event"));
    assertTrue(logOutput.contains("description=New description"));
  }

  @Test
  public void testGetEventsOnDateLogsCorrectly() {
    LocalDate date = LocalDate.of(2025, 11, 22);

    List<EventViewModel> result = mockController.getEventsOnDate(date);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("getEventsOnDate"));
    assertTrue(logOutput.contains("2025-11-22"));
    assertNotNull(result);
    assertEquals(0, result.size());
  }

  @Test
  public void testGetEventsInRangeLogsCorrectly() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 0, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 23, 23, 59);

    final List<EventViewModel> result = mockController.getEventsInRange(start, end);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("getEventsInRange"));
    assertTrue(logOutput.contains("2025-11-22T00:00"));
    assertTrue(logOutput.contains("2025-11-23T23:59"));
    assertNotNull(result);
    assertEquals(0, result.size());
  }

  @Test
  public void testCreateCalendarLogsCorrectly() {
    mockController.createCalendar("Work", "America/New_York");

    String logOutput = log.toString();
    assertTrue(logOutput.contains("createCalendar"));
    assertTrue(logOutput.contains("Work"));
    assertTrue(logOutput.contains("America/New_York"));
  }

  @Test
  public void testSwitchToCalendarLogsCorrectly() {
    mockController.switchToCalendar("Personal");

    String logOutput = log.toString();
    assertTrue(logOutput.contains("switchToCalendar"));
    assertTrue(logOutput.contains("Personal"));
  }

  @Test
  public void testGetAllCalendarNamesLogsCorrectly() {
    List<String> result = mockController.getAllCalendarNames();

    String logOutput = log.toString();
    assertTrue(logOutput.contains("getAllCalendarNames"));
    assertNotNull(result);
    assertEquals(0, result.size());
  }

  @Test
  public void testGetActiveCalendarNameLogsCorrectly() {
    String result = mockController.getActiveCalendarName();

    String logOutput = log.toString();
    assertTrue(logOutput.contains("getActiveCalendarName"));
    assertNotNull(result);
    assertEquals("", result);
  }

  @Test
  public void testGetActiveCalendarTimezoneLogsCorrectly() {
    String result = mockController.getActiveCalendarTimezone();

    String logOutput = log.toString();
    assertTrue(logOutput.contains("getActiveCalendarTimezone"));
    assertNotNull(result);
    assertEquals("", result);
  }

  @Test
  public void testMultipleMethodCallsAppendToLog() {
    mockController.createCalendar("Cal1", "UTC");
    mockController.createCalendar("Cal2", "EST");
    mockController.switchToCalendar("Cal1");

    String logOutput = log.toString();
    assertTrue(logOutput.contains("createCalendar(Cal1"));
    assertTrue(logOutput.contains("createCalendar(Cal2"));
    assertTrue(logOutput.contains("switchToCalendar"));
  }

  // ===== Tests for Exception Handling (Catch Blocks) Using FakeAppendable =====

  @Test(expected = IllegalStateException.class)
  public void testCreateEventCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 22, 11, 0);

    fakeController.createEvent("Meeting", start, end);
    // Should throw IllegalStateException due to IOException
  }

  @Test(expected = IllegalStateException.class)
  public void testCreateAllDayEventCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    fakeController.createAllDayEvent("Conference", LocalDate.of(2025, 11, 22));
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testCreateRecurringEventByCountCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    LocalDateTime start = LocalDateTime.of(2025, 11, 24, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 24, 11, 0);
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY);

    fakeController.createRecurringEventByCount("Standup", start, end, days, 5);
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testCreateRecurringEventUntilDateCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 14, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 22, 15, 0);
    Set<DayOfWeek> days = Set.of(DayOfWeek.FRIDAY);
    LocalDate until = LocalDate.of(2025, 12, 31);

    fakeController.createRecurringEventUntilDate("Workout", start, end, days, until);
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testCreateAllDayRecurringEventByCountCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    LocalDate date = LocalDate.of(2025, 11, 24);
    Set<DayOfWeek> weekdays = Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);

    fakeController.createAllDayRecurringEventByCount("Lunch", date, weekdays, 5);
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testCreateAllDayRecurringEventUntilDateCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    LocalDate startDate = LocalDate.of(2025, 11, 22);
    Set<DayOfWeek> weekends = Set.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
    LocalDate untilDate = LocalDate.of(2025, 12, 31);

    fakeController.createAllDayRecurringEventUntilDate("Trip", startDate, weekends, untilDate);
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testEditSingleEventCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 22, 11, 0);

    fakeController.editSingleEvent("Meeting", start, end, "subject", "Updated");
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testEditEventsForwardCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 10, 0);

    fakeController.editEventsForward("Event", start, "location", "Room");
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testEditEntireSeriesCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 10, 0);

    fakeController.editEntireSeries("Event", start, "status", "BUSY");
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testGetEventsOnDateCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    fakeController.getEventsOnDate(LocalDate.of(2025, 11, 22));
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testGetEventsInRangeCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 0, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 23, 23, 59);

    fakeController.getEventsInRange(start, end);
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testCreateCalendarCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    fakeController.createCalendar("Work", "America/New_York");
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testSwitchToCalendarCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    fakeController.switchToCalendar("Personal");
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testGetAllCalendarNamesCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    fakeController.getAllCalendarNames();
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testGetActiveCalendarNameCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    fakeController.getActiveCalendarName();
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testGetActiveCalendarTimezoneCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    fakeController.getActiveCalendarTimezone();
    // Should throw IllegalStateException
  }

  // ===== Additional Integration Tests =====

  @Test
  public void testCreateRecurringEventByCountWithMultipleDays() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 24, 9, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 24, 10, 0);
    Set<DayOfWeek> days = Set.of(
        DayOfWeek.MONDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.FRIDAY
    );

    mockController.createRecurringEventByCount("Daily Standup", start, end, days, 10);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("Daily Standup"));
    assertTrue(logOutput.contains("count=10"));
  }

  @Test
  public void testCreateRecurringEventUntilDateWithSingleDay() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 14, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 22, 15, 0);
    Set<DayOfWeek> days = Set.of(DayOfWeek.SATURDAY);
    LocalDate until = LocalDate.of(2026, 1, 1);

    mockController.createRecurringEventUntilDate("Weekend Task", start, end, days, until);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("Weekend Task"));
    assertTrue(logOutput.contains("until=2026-01-01"));
  }

  @Test
  public void testEditWithDifferentProperties() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 22, 11, 0);

    mockController.editSingleEvent("Event", start, end, "subject", "New Subject");
    mockController.editSingleEvent("Event", start, end, "location", "New Location");
    mockController.editSingleEvent("Event", start, end, "status", "TENTATIVE");

    String logOutput = log.toString();
    assertTrue(logOutput.contains("subject=New Subject"));
    assertTrue(logOutput.contains("location=New Location"));
    assertTrue(logOutput.contains("status=TENTATIVE"));
  }

  @Test
  public void testGetEventsOnDateMultipleCalls() {
    mockController.getEventsOnDate(LocalDate.of(2025, 11, 22));
    mockController.getEventsOnDate(LocalDate.of(2025, 11, 23));
    mockController.getEventsOnDate(LocalDate.of(2025, 11, 24));

    String logOutput = log.toString();
    int count = logOutput.split("getEventsOnDate").length - 1;
    assertEquals(3, count);
  }

  @Test
  public void testGetEventsInRangeMultipleCalls() {
    mockController.getEventsInRange(
        LocalDateTime.of(2025, 11, 1, 0, 0),
        LocalDateTime.of(2025, 11, 30, 23, 59)
    );

    mockController.getEventsInRange(
        LocalDateTime.of(2025, 12, 1, 0, 0),
        LocalDateTime.of(2025, 12, 31, 23, 59)
    );

    String logOutput = log.toString();
    int count = logOutput.split("getEventsInRange").length - 1;
    assertEquals(2, count);
  }

  // ===== Search Tests =====

  @Test
  public void testSearchEventsLogsCorrectly() {
    mockController.searchEvents("Team Meeting");

    String logOutput = log.toString();
    assertTrue(logOutput.contains("searchEvents"));
    assertTrue(logOutput.contains("Team Meeting"));
  }

  @Test
  public void testSearchEventsWithPartialQuery() {
    mockController.searchEvents("Team");

    String logOutput = log.toString();
    assertTrue(logOutput.contains("searchEvents(Team)"));
  }

  @Test
  public void testSearchEventsReturnsEmptyList() {
    List<EventViewModel> results = mockController.searchEvents("Query");

    assertNotNull(results);
    assertEquals(0, results.size());
  }

  @Test(expected = IllegalStateException.class)
  public void testSearchEventsCatchBlock() {
    MockCalendarGuiController fakeController = new MockCalendarGuiController(new FakeAppendable());

    fakeController.searchEvents("Test");
    // Should throw IllegalStateException
  }
}
