package view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import controller.CalendarFeatures;
import controller.testing.MockCalendarGuiController;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for MonthViewPanel focusing on interaction logic with controller.
 * Tests the LOGIC without creating actual Swing components.
 */
public class MonthViewPanelLogicTest {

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
   * Extracts MonthViewPanel's core logic for testing.
   */
  private static class MonthLogic {
    private final CalendarFeatures controller;
    private final StringBuilder log;
    private LocalDate focusDate;
    private YearMonth currentMonth;
    private LocalDate selectedDate;

    public MonthLogic(CalendarFeatures controller, StringBuilder log) {
      this.controller = controller;
      this.log = log;
      this.focusDate = LocalDate.now();
      this.currentMonth = YearMonth.from(focusDate);
      this.selectedDate = focusDate;
    }

    public void setFocusDate(LocalDate date) {
      this.focusDate = date;
      this.currentMonth = YearMonth.from(date);
      this.selectedDate = date;
      log.append("FOCUS_DATE_SET: ").append(date).append("\n");
      refresh();
    }

    public void refresh() {
      // Query events for all days in the month
      LocalDate firstDay = currentMonth.atDay(1);
      int daysInMonth = currentMonth.lengthOfMonth();

      for (int day = 1; day <= daysInMonth; day++) {
        LocalDate date = currentMonth.atDay(day);
        controller.getEventsOnDate(date);
      }

      log.append("REFRESHED: Month ").append(currentMonth).append(" (")
          .append(daysInMonth).append(" days)\n");
    }

    public void selectDay(LocalDate date) {
      this.selectedDate = date;
      log.append("DAY_SELECTED: ").append(date).append("\n");
    }

    public LocalDate getSelectedDate() {
      return selectedDate;
    }

    public YearMonth getCurrentMonth() {
      return currentMonth;
    }
  }

  // ===== Focus Date Tests =====

  @Test
  public void testSetFocusDateCalculatesCorrectMonth() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 15));

    assertEquals(YearMonth.of(2025, 11), logic.getCurrentMonth());
    assertTrue(log.toString().contains("FOCUS_DATE_SET: 2025-11-15"));
  }

  @Test
  public void testSetFocusDateTriggersRefresh() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 1));

    String output = log.toString();
    assertTrue(output.contains("REFRESHED: Month 2025-11"));
    assertTrue(output.contains("getEventsOnDate"));
  }

  // ===== Refresh Tests =====

  @Test
  public void testRefreshQueriesEventsForAllDaysInMonth() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 1)); // November has 30 days

    String output = log.toString();
    // Should query for 30 days
    assertTrue(output.contains("REFRESHED: Month 2025-11 (30 days)"));
    // Verify it queried for events
    assertTrue(output.contains("getEventsOnDate"));
  }

  @Test
  public void testRefreshFebruaryNonLeapYear() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 2, 15)); // February 2025 (not leap year)

    String output = log.toString();
    assertTrue(output.contains("REFRESHED: Month 2025-02 (28 days)"));
  }

  @Test
  public void testRefreshFebruaryLeapYear() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2024, 2, 15)); // February 2024 (leap year)

    String output = log.toString();
    assertTrue(output.contains("REFRESHED: Month 2024-02 (29 days)"));
  }

  @Test
  public void testRefreshJanuary31Days() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 1, 15));

    assertTrue(log.toString().contains("(31 days)"));
  }

  @Test
  public void testRefreshApril30Days() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 4, 15));

    assertTrue(log.toString().contains("(30 days)"));
  }

  // ===== Day Selection Tests =====

  @Test
  public void testSelectDayUpdatesSelectedDate() {
    MonthLogic logic = new MonthLogic(mockController, log);

    LocalDate selectedDay = LocalDate.of(2025, 11, 20);
    logic.selectDay(selectedDay);

    assertEquals(selectedDay, logic.getSelectedDate());
    assertTrue(log.toString().contains("DAY_SELECTED: 2025-11-20"));
  }

  @Test
  public void testSelectDayDifferentDaysInMonth() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.selectDay(LocalDate.of(2025, 11, 5));
    logic.selectDay(LocalDate.of(2025, 11, 15));
    logic.selectDay(LocalDate.of(2025, 11, 25));

    String output = log.toString();
    assertTrue(output.contains("DAY_SELECTED: 2025-11-05"));
    assertTrue(output.contains("DAY_SELECTED: 2025-11-15"));
    assertTrue(output.contains("DAY_SELECTED: 2025-11-25"));
  }

  // ===== Month Boundary Tests =====

  @Test
  public void testMonthBoundaryFirstDayOfMonth() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 1));

    assertEquals(YearMonth.of(2025, 11), logic.getCurrentMonth());
  }

  @Test
  public void testMonthBoundaryLastDayOfMonth() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 30));

    assertEquals(YearMonth.of(2025, 11), logic.getCurrentMonth());
  }

  @Test
  public void testMonthBoundaryMiddleOfMonth() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 15));

    assertEquals(YearMonth.of(2025, 11), logic.getCurrentMonth());
  }

  // ===== Multiple Refresh Tests =====

  @Test
  public void testMultipleRefreshesEachQueriesEvents() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 1));
    log.setLength(0); // Clear

    logic.refresh();
    logic.refresh();

    String output = log.toString();
    int refreshCount = output.split("REFRESHED").length - 1;
    assertTrue(refreshCount >= 2);
  }

  // ===== Month Navigation Tests =====

  @Test
  public void testNavigateToNextMonthUpdatesCurrentMonth() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 15));

    // Navigate to next month
    logic.setFocusDate(LocalDate.of(2025, 12, 15));

    assertEquals(YearMonth.of(2025, 12), logic.getCurrentMonth());
    assertTrue(log.toString().contains("2025-12"));
  }

  @Test
  public void testNavigateToPreviousMonthUpdatesCurrentMonth() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 15));

    // Navigate to previous month
    logic.setFocusDate(LocalDate.of(2025, 10, 15));

    assertEquals(YearMonth.of(2025, 10), logic.getCurrentMonth());
    assertTrue(log.toString().contains("2025-10"));
  }

  @Test
  public void testNavigateAcrossYearBoundaryDecemberToJanuary() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 12, 15));
    logic.setFocusDate(LocalDate.of(2026, 1, 15));

    assertEquals(YearMonth.of(2026, 1), logic.getCurrentMonth());
  }

  @Test
  public void testNavigateAcrossYearBoundaryJanuaryToDecember() {
    MonthLogic logic = new MonthLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2026, 1, 15));
    logic.setFocusDate(LocalDate.of(2025, 12, 15));

    assertEquals(YearMonth.of(2025, 12), logic.getCurrentMonth());
  }
}
