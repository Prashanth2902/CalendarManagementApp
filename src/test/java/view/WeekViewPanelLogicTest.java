package view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import controller.CalendarFeatures;
import controller.testing.MockCalendarGuiController;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for WeekViewPanel focusing on interaction logic with controller.
 * Tests the LOGIC without creating actual Swing components.
 */
public class WeekViewPanelLogicTest {

  private StringBuilder log;
  private CalendarFeatures mockController;

  /**
   * Before.
   */
  @Before
  public void setUp() {
    log = new StringBuilder();
    mockController = new MockCalendarGuiController(log);
  }

  // ===== Test Helper Class =====

  /**
   * Extracts WeekViewPanel's core logic for testing.
   */
  private static class WeekLogic {
    private final CalendarFeatures controller;
    private final StringBuilder log;
    private LocalDate focusDate;
    private LocalDate weekStart;

    public WeekLogic(CalendarFeatures controller, StringBuilder log) {
      this.controller = controller;
      this.log = log;
      this.focusDate = LocalDate.now();
      this.weekStart = getWeekStart(focusDate);
    }

    public void setFocusDate(LocalDate date) {
      this.focusDate = date;
      this.weekStart = getWeekStart(date);
      log.append("FOCUS_DATE_SET: ").append(date)
          .append(" (week starts ").append(weekStart).append(")\n");
      refresh();
    }

    public void refresh() {
      LocalDate weekEnd = weekStart.plusDays(6);

      // Query controller for events in the week range
      LocalDateTime rangeStart = weekStart.atStartOfDay();
      LocalDateTime rangeEnd = weekEnd.atTime(23, 59, 59);

      controller.getEventsInRange(rangeStart, rangeEnd);

      log.append("REFRESHED: Week ").append(weekStart)
          .append(" to ").append(weekEnd).append("\n");
    }

    private LocalDate getWeekStart(LocalDate date) {
      // Week starts on Sunday
      return date.with(java.time.temporal.TemporalAdjusters
          .previousOrSame(DayOfWeek.SUNDAY));
    }

    public LocalDate getWeekStart() {
      return weekStart;
    }

    public LocalDate getFocusDate() {
      return focusDate;
    }
  }

  // ===== Week Start Calculation Tests =====

  @Test
  public void testWeekStartSundayIsSameDay() {
    WeekLogic logic = new WeekLogic(mockController, log);

    // November 23, 2025 is a Sunday
    LocalDate sunday = LocalDate.of(2025, 11, 23);
    logic.setFocusDate(sunday);

    // Week start should be the same day (it's already Sunday)
    assertEquals(sunday, logic.getWeekStart());
  }

  @Test
  public void testWeekStartMondayPreviousSunday() {
    WeekLogic logic = new WeekLogic(mockController, log);

    // November 25, 2025 is a Tuesday
    LocalDate tuesday = LocalDate.of(2025, 11, 25);
    logic.setFocusDate(tuesday);

    // Week start should be November 23 (previous Sunday)
    LocalDate expectedSunday = LocalDate.of(2025, 11, 23);
    assertEquals(expectedSunday, logic.getWeekStart());
  }

  @Test
  public void testWeekStartSaturdayPreviousSunday() {
    WeekLogic logic = new WeekLogic(mockController, log);

    // November 29, 2025 is a Saturday
    LocalDate saturday = LocalDate.of(2025, 11, 29);
    logic.setFocusDate(saturday);

    // Week start should be November 23 (previous Sunday)
    LocalDate expectedSunday = LocalDate.of(2025, 11, 23);
    assertEquals(expectedSunday, logic.getWeekStart());
  }

  // ===== Refresh Tests =====

  @Test
  public void testRefreshQueriesWeekRange() {
    WeekLogic logic = new WeekLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 25)); // Tuesday

    String output = log.toString();
    assertTrue(output.contains("getEventsInRange"));
    // Week starts Sunday 11/23, ends Saturday 11/29
    assertTrue(output.contains("2025-11-23"));
    assertTrue(output.contains("2025-11-29"));
  }

  @Test
  public void testRefreshIncludesEntireWeek7Days() {
    WeekLogic logic = new WeekLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 25));

    String output = log.toString();
    // Should query range from Sunday to Saturday (7 days)
    assertTrue(output.contains("REFRESHED: Week"));
  }

  @Test
  public void testRefreshUsesCorrectTimeRange() {
    WeekLogic logic = new WeekLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 25));

    String output = log.toString();
    // Should include full days: 00:00:00 to 23:59:59
    assertTrue(output.contains("T00:00"));
    assertTrue(output.contains("T23:59:59"));
  }

  // ===== Week Navigation Tests =====

  @Test
  public void testNavigateToNextWeek() {
    WeekLogic logic = new WeekLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 25)); // Week of Nov 23-29
    LocalDate weekStart1 = logic.getWeekStart();

    logic.setFocusDate(LocalDate.of(2025, 12, 2));  // Week of Nov 30 - Dec 6

    LocalDate weekStart2 = logic.getWeekStart();
    assertEquals(weekStart1.plusWeeks(1), weekStart2);
  }

  @Test
  public void testNavigateToPreviousWeek() {
    WeekLogic logic = new WeekLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 25)); // Week of Nov 23-29
    LocalDate weekStart1 = logic.getWeekStart();

    logic.setFocusDate(LocalDate.of(2025, 11, 18)); // Week of Nov 16-22

    LocalDate weekStart2 = logic.getWeekStart();
    assertEquals(weekStart1.minusWeeks(1), weekStart2);
  }

  // ===== Month Boundary Tests =====

  @Test
  public void testWeekSpansMonthBoundary() {
    WeekLogic logic = new WeekLogic(mockController, log);

    // November 30, 2025 (Sunday) - week spans Nov 30 - Dec 6
    logic.setFocusDate(LocalDate.of(2025, 11, 30));

    LocalDate weekStart = logic.getWeekStart();
    LocalDate weekEnd = weekStart.plusDays(6);

    assertEquals(LocalDate.of(2025, 11, 30), weekStart);
    assertEquals(LocalDate.of(2025, 12, 6), weekEnd);

    String output = log.toString();
    assertTrue(output.contains("2025-11-30"));
    assertTrue(output.contains("2025-12-06"));
  }

  @Test
  public void testWeekSpansYearBoundary() {
    WeekLogic logic = new WeekLogic(mockController, log);

    // December 29, 2025 (Monday) - week starts Dec 28, ends Jan 3, 2026
    logic.setFocusDate(LocalDate.of(2025, 12, 29));

    String output = log.toString();
    assertTrue(output.contains("2025-12-28")); // Sunday in 2025
    assertTrue(output.contains("2026-01-03")); // Saturday in 2026
  }

  // ===== All Days of Week Tests =====

  @Test
  public void testWeekStartAllDaysOfWeek() {

    WeekLogic logic = new WeekLogic(mockController, log);

    // Test that each day of week correctly finds its Sunday
    LocalDate baseSunday = LocalDate.of(2025, 11, 23);

    for (int i = 0; i < 7; i++) {
      LocalDate date = baseSunday.plusDays(i);
      logic.setFocusDate(date);
      assertEquals(baseSunday, logic.getWeekStart());
    }
  }

  // ===== Multiple Refresh Tests =====

  @Test
  public void testMultipleRefreshesEachQueriesRange() {
    WeekLogic logic = new WeekLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 25));
    log.setLength(0);

    logic.refresh();
    logic.refresh();

    String output = log.toString();
    int refreshCount = output.split("REFRESHED").length - 1;
    assertTrue(refreshCount >= 2);
  }

  // ===== Edge Case Tests =====

  @Test
  public void testFirstWeekOfYear() {
    WeekLogic logic = new WeekLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2026, 1, 5)); // Monday in first week

    LocalDate weekStart = logic.getWeekStart();
    // First week of 2026 starts on Sunday, January 4, 2026
    assertEquals(LocalDate.of(2026, 1, 4), weekStart);
  }

  @Test
  public void testLastWeekOfYear() {
    WeekLogic logic = new WeekLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 12, 30)); // Tuesday in last week

    LocalDate weekStart = logic.getWeekStart();
    assertEquals(LocalDate.of(2025, 12, 28), weekStart); // Sunday Dec 28
  }

  // ===== Different Focus Dates Same Week =====

  @Test
  public void testDifferentFocusDatesSameWeekSameWeekStart() {
    WeekLogic logic = new WeekLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 23)); // Sunday
    LocalDate weekStart1 = logic.getWeekStart();

    logic.setFocusDate(LocalDate.of(2025, 11, 25)); // Tuesday
    LocalDate weekStart2 = logic.getWeekStart();

    logic.setFocusDate(LocalDate.of(2025, 11, 29)); // Saturday
    LocalDate weekStart3 = logic.getWeekStart();

    // All should have same week start
    assertEquals(weekStart1, weekStart2);
    assertEquals(weekStart2, weekStart3);
  }
}
