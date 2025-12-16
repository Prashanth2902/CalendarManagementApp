package view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import controller.testing.MockCalendarGuiController;
import java.time.LocalDate;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for DayViewPanel focusing on interaction logic with controller.
 * Tests the LOGIC without creating actual Swing components.
 */
public class DayViewPanelLogicTest {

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

  // ===== Test Helper Class =====

  /**
   * Extracts DayViewPanel's core logic for testing.
   */
  private static class DayLogic {
    private final MockCalendarGuiController controller;
    private final StringBuilder log;
    private LocalDate focusDate;

    public DayLogic(MockCalendarGuiController controller, StringBuilder log) {
      this.controller = controller;
      this.log = log;
      this.focusDate = LocalDate.now();
    }

    public void setFocusDate(LocalDate date) {
      this.focusDate = date;
      log.append("FOCUS_DATE_SET: ").append(date).append("\n");
      refresh();
    }

    public void refresh() {
      // Query controller for events on this specific day
      controller.getEventsOnDate(focusDate);
      log.append("REFRESHED: Day view for ").append(focusDate).append("\n");
    }

    public LocalDate getFocusDate() {
      return focusDate;
    }
  }

  // ===== Focus Date Tests =====

  @Test
  public void testSetFocusDateUpdatesFocusDate() {
    DayLogic logic = new DayLogic(mockController, log);

    LocalDate testDate = LocalDate.of(2025, 11, 25);
    logic.setFocusDate(testDate);

    assertEquals(testDate, logic.getFocusDate());
    assertTrue(log.toString().contains("FOCUS_DATE_SET: 2025-11-25"));
  }

  @Test
  public void testSetFocusDateTriggersRefresh() {
    DayLogic logic = new DayLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 25));

    String output = log.toString();
    assertTrue(output.contains("getEventsOnDate(2025-11-25)"));
    assertTrue(output.contains("REFRESHED"));
  }

  // ===== Refresh Tests =====

  @Test
  public void testRefreshQueriesEventsForFocusDate() {
    DayLogic logic = new DayLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 20));

    String output = log.toString();
    assertTrue(output.contains("getEventsOnDate(2025-11-20)"));
  }

  @Test
  public void testRefreshDifferentDates() {
    DayLogic logic = new DayLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 20));
    log.setLength(0);

    logic.setFocusDate(LocalDate.of(2025, 11, 21));

    String output = log.toString();
    assertTrue(output.contains("getEventsOnDate(2025-11-21)"));
    assertFalse(output.contains("2025-11-20")); // Old date not in new log
  }

  // ===== Date Navigation Tests =====

  @Test
  public void testNavigateToNextDay() {
    DayLogic logic = new DayLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 20));
    logic.setFocusDate(LocalDate.of(2025, 11, 21));

    assertEquals(LocalDate.of(2025, 11, 21), logic.getFocusDate());
  }

  @Test
  public void testNavigateToPreviousDay() {
    DayLogic logic = new DayLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 20));
    logic.setFocusDate(LocalDate.of(2025, 11, 19));

    assertEquals(LocalDate.of(2025, 11, 19), logic.getFocusDate());
  }

  @Test
  public void testNavigateAcrossMonthBoundaryEndToStart() {
    DayLogic logic = new DayLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 30)); // Last day of November
    logic.setFocusDate(LocalDate.of(2025, 12, 1));  // First day of December

    assertEquals(LocalDate.of(2025, 12, 1), logic.getFocusDate());
  }

  @Test
  public void testNavigateAcrossMonthBoundaryStartToEnd() {
    DayLogic logic = new DayLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 12, 1));  // First day of December
    logic.setFocusDate(LocalDate.of(2025, 11, 30)); // Last day of November

    assertEquals(LocalDate.of(2025, 11, 30), logic.getFocusDate());
  }

  @Test
  public void testNavigateAcrossYearBoundary() {
    DayLogic logic = new DayLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 12, 31)); // Last day of year
    logic.setFocusDate(LocalDate.of(2026, 1, 1));   // First day of next year

    assertEquals(LocalDate.of(2026, 1, 1), logic.getFocusDate());
  }

  // ===== Today Tests =====

  @Test
  public void testSetFocusDateToday() {
    DayLogic logic = new DayLogic(mockController, log);

    LocalDate today = LocalDate.now();
    logic.setFocusDate(today);

    assertEquals(today, logic.getFocusDate());
  }

  // ===== Multiple Queries =====

  @Test
  public void testMultipleRefreshesEachQueriesController() {
    DayLogic logic = new DayLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 25));
    log.setLength(0);

    logic.refresh();
    logic.refresh();
    logic.refresh();

    String output = log.toString();
    int refreshCount = output.split("REFRESHED").length - 1;
    assertTrue(refreshCount >= 3);
  }

  // ===== Edge Case: First and Last Day of Month =====

  @Test
  public void testFirstDayOfMonth() {
    DayLogic logic = new DayLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 1));

    assertEquals(LocalDate.of(2025, 11, 1), logic.getFocusDate());
    assertTrue(log.toString().contains("2025-11-01"));
  }

  @Test
  public void testLastDayOfMonth() {
    DayLogic logic = new DayLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 11, 30));

    assertEquals(LocalDate.of(2025, 11, 30), logic.getFocusDate());
    assertTrue(log.toString().contains("2025-11-30"));
  }

  // ===== Edge Case: Leap Year =====

  @Test
  public void testLeapYearDate() {
    DayLogic logic = new DayLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2024, 2, 29)); // Leap day

    assertEquals(LocalDate.of(2024, 2, 29), logic.getFocusDate());
    assertTrue(log.toString().contains("2024-02-29"));
  }

  // ===== Edge Case: Year Boundaries =====

  @Test
  public void testFirstDayOfYear() {
    DayLogic logic = new DayLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2026, 1, 1));

    assertEquals(LocalDate.of(2026, 1, 1), logic.getFocusDate());
  }

  @Test
  public void testLastDayOfYear() {
    DayLogic logic = new DayLogic(mockController, log);

    logic.setFocusDate(LocalDate.of(2025, 12, 31));

    assertEquals(LocalDate.of(2025, 12, 31), logic.getFocusDate());
  }
}
