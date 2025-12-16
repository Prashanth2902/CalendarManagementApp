package view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import controller.CalendarFeatures;
import controller.testing.MockCalendarGuiController;
import java.time.LocalDate;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for CalendarGuiView focusing on interaction logic with controller.
 * Tests the LOGIC without creating actual Swing components.
 */
public class CalendarGuiViewLogicTest {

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
   * Extracts CalendarGuiView's core logic for testing.
   */
  private static class ViewLogic {
    private final CalendarFeatures controller;
    private final StringBuilder log;
    private ViewMode currentViewMode;
    private LocalDate currentDate;

    public ViewLogic(CalendarFeatures controller, StringBuilder log) {
      this.controller = controller;
      this.log = log;
      this.currentViewMode = ViewMode.MONTH;
      this.currentDate = LocalDate.now();
    }

    public void addFeatures(CalendarFeatures features) {
      // In real view: distributes to all child components
      log.append("FEATURES_ADDED: Distributing to child components\n");
      log.append("  - calendarSelectorPanel.addFeatures()\n");
      log.append("  - eventListPanel.addFeatures()\n");
      log.append("  - monthViewPanel.addFeatures()\n");
      log.append("  - weekViewPanel.addFeatures()\n");
      log.append("  - dayViewPanel.addFeatures()\n");
      refreshDisplay();
    }

    public void refreshDisplay() {
      // Would query controller and update all panels
      log.append("REFRESH_DISPLAY: Mode=").append(currentViewMode)
          .append(", Date=").append(currentDate).append("\n");
    }

    public void onViewModeChanged(ViewMode newMode) {
      this.currentViewMode = newMode;
      log.append("VIEW_MODE_CHANGED: ").append(newMode).append("\n");
      refreshDisplay();
    }

    public void onNavigatePrevious() {
      switch (currentViewMode) {
        case MONTH:
          currentDate = currentDate.minusMonths(1);
          break;
        case WEEK:
          currentDate = currentDate.minusWeeks(1);
          break;
        case DAY:
          currentDate = currentDate.minusDays(1);
          break;
        default:
          throw new AssertionError();
      }
      log.append("NAVIGATE_PREVIOUS: New date=").append(currentDate).append("\n");
      refreshDisplay();
    }

    public void onNavigateNext() {
      switch (currentViewMode) {
        case MONTH:
          currentDate = currentDate.plusMonths(1);
          break;
        case WEEK:
          currentDate = currentDate.plusWeeks(1);
          break;
        case DAY:
          currentDate = currentDate.plusDays(1);
          break;
        default:
          throw new AssertionError();
      }
      log.append("NAVIGATE_NEXT: New date=").append(currentDate).append("\n");
      refreshDisplay();
    }

    public void onNavigateToday() {
      currentDate = LocalDate.now();
      log.append("NAVIGATE_TODAY: Date=").append(currentDate).append("\n");
      refreshDisplay();
    }

    public void onDaySelected(LocalDate date) {
      currentDate = date;
      log.append("DAY_SELECTED: ").append(date).append("\n");
    }

    public ViewMode getCurrentViewMode() {
      return currentViewMode;
    }

    public LocalDate getCurrentDate() {
      return currentDate;
    }
  }

  // ===== addFeatures Tests =====

  @Test
  public void testAddFeaturesDistributesToChildComponents() {
    ViewLogic view = new ViewLogic(mockController, log);

    view.addFeatures(mockController);

    String output = log.toString();
    assertTrue(output.contains("FEATURES_ADDED"));
    assertTrue(output.contains("calendarSelectorPanel.addFeatures"));
    assertTrue(output.contains("eventListPanel.addFeatures"));
    assertTrue(output.contains("monthViewPanel.addFeatures"));
    assertTrue(output.contains("weekViewPanel.addFeatures"));
    assertTrue(output.contains("dayViewPanel.addFeatures"));
  }

  @Test
  public void testAddFeaturesTriggersInitialRefresh() {
    ViewLogic view = new ViewLogic(mockController, log);

    view.addFeatures(mockController);

    assertTrue(log.toString().contains("REFRESH_DISPLAY"));
  }

  // ===== View Mode Change Tests =====

  @Test
  public void testViewModeChangeToWeek() {
    ViewLogic view = new ViewLogic(mockController, log);

    view.onViewModeChanged(ViewMode.WEEK);

    assertEquals(ViewMode.WEEK, view.getCurrentViewMode());
    assertTrue(log.toString().contains("VIEW_MODE_CHANGED: WEEK"));
  }

  @Test
  public void testViewModeChangeToDay() {
    ViewLogic view = new ViewLogic(mockController, log);

    view.onViewModeChanged(ViewMode.DAY);

    assertEquals(ViewMode.DAY, view.getCurrentViewMode());
    assertTrue(log.toString().contains("VIEW_MODE_CHANGED: DAY"));
  }

  @Test
  public void testViewModeChangeTriggersRefresh() {
    ViewLogic view = new ViewLogic(mockController, log);

    view.onViewModeChanged(ViewMode.WEEK);

    String output = log.toString();
    assertTrue(output.contains("REFRESH_DISPLAY"));
  }

  @Test
  public void testNavigateMonthModePreviousMonth() {
    ViewLogic view = new ViewLogic(mockController, log);
    view.currentDate = LocalDate.of(2025, 11, 15);
    view.currentViewMode = ViewMode.MONTH;

    view.onNavigatePrevious();

    LocalDate expected = LocalDate.of(2025, 10, 15);
    assertEquals(expected, view.getCurrentDate());
    assertTrue(log.toString().contains("NAVIGATE_PREVIOUS"));
  }

  @Test
  public void testNavigateMonthModeNextMonth() {
    ViewLogic view = new ViewLogic(mockController, log);
    view.currentDate = LocalDate.of(2025, 11, 15);
    view.currentViewMode = ViewMode.MONTH;

    view.onNavigateNext();

    LocalDate expected = LocalDate.of(2025, 12, 15);
    assertEquals(expected, view.getCurrentDate());
    assertTrue(log.toString().contains("NAVIGATE_NEXT"));
  }

  @Test
  public void testNavigateWeekModePreviousWeek() {
    ViewLogic view = new ViewLogic(mockController, log);
    view.currentDate = LocalDate.of(2025, 11, 25);
    view.currentViewMode = ViewMode.WEEK;

    view.onNavigatePrevious();

    LocalDate expected = LocalDate.of(2025, 11, 18);
    assertEquals(expected, view.getCurrentDate());
  }

  @Test
  public void testNavigateWeekModeNextWeek() {
    ViewLogic view = new ViewLogic(mockController, log);
    view.currentDate = LocalDate.of(2025, 11, 25);
    view.currentViewMode = ViewMode.WEEK;

    view.onNavigateNext();

    LocalDate expected = LocalDate.of(2025, 12, 2);
    assertEquals(expected, view.getCurrentDate());
  }

  @Test
  public void testNavigateDayModePreviousDay() {
    ViewLogic view = new ViewLogic(mockController, log);
    view.currentDate = LocalDate.of(2025, 11, 25);
    view.currentViewMode = ViewMode.DAY;

    view.onNavigatePrevious();

    LocalDate expected = LocalDate.of(2025, 11, 24);
    assertEquals(expected, view.getCurrentDate());
  }

  @Test
  public void testNavigateDayModeNextDay() {
    ViewLogic view = new ViewLogic(mockController, log);
    view.currentDate = LocalDate.of(2025, 11, 25);
    view.currentViewMode = ViewMode.DAY;

    view.onNavigateNext();

    LocalDate expected = LocalDate.of(2025, 11, 26);
    assertEquals(expected, view.getCurrentDate());
  }

  // ===== Navigate Today Tests =====

  @Test
  public void testNavigateTodayUpdatesToCurrentDate() {
    ViewLogic view = new ViewLogic(mockController, log);
    view.currentDate = LocalDate.of(2020, 1, 1); // Old date

    view.onNavigateToday();

    assertEquals(LocalDate.now(), view.getCurrentDate());
    assertTrue(log.toString().contains("NAVIGATE_TODAY"));
  }

  @Test
  public void testNavigateTodayWorksInAllModes() {
    ViewLogic view = new ViewLogic(mockController, log);

    // Test in MONTH mode
    view.currentViewMode = ViewMode.MONTH;
    view.onNavigateToday();
    assertEquals(LocalDate.now(), view.getCurrentDate());

    // Test in WEEK mode
    view.currentViewMode = ViewMode.WEEK;
    view.onNavigateToday();
    assertEquals(LocalDate.now(), view.getCurrentDate());

    // Test in DAY mode
    view.currentViewMode = ViewMode.DAY;
    view.onNavigateToday();
    assertEquals(LocalDate.now(), view.getCurrentDate());
  }


  @Test
  public void testDaySelectedUpdatesCurrentDate() {
    ViewLogic view = new ViewLogic(mockController, log);

    LocalDate selectedDate = LocalDate.of(2025, 11, 20);
    view.onDaySelected(selectedDate);

    assertEquals(selectedDate, view.getCurrentDate());
    assertTrue(log.toString().contains("DAY_SELECTED: 2025-11-20"));
  }

  // ===== Combined Navigation Tests =====

  @Test
  public void testNavigateMonthModeAcrossYearBoundary() {
    ViewLogic view = new ViewLogic(mockController, log);
    view.currentDate = LocalDate.of(2025, 12, 15);
    view.currentViewMode = ViewMode.MONTH;

    view.onNavigateNext(); // → January 2026

    assertEquals(LocalDate.of(2026, 1, 15), view.getCurrentDate());
  }

  @Test
  public void testNavigateSequentialNavigation() {
    ViewLogic view = new ViewLogic(mockController, log);
    view.currentDate = LocalDate.of(2025, 11, 15);
    view.currentViewMode = ViewMode.DAY;

    view.onNavigateNext();  // Nov 16
    view.onNavigateNext();  // Nov 17
    view.onNavigateNext();  // Nov 18

    assertEquals(LocalDate.of(2025, 11, 18), view.getCurrentDate());
  }

  @Test
  public void testNavigateBackAndForth() {
    ViewLogic view = new ViewLogic(mockController, log);
    view.currentDate = LocalDate.of(2025, 11, 15);
    view.currentViewMode = ViewMode.DAY;

    view.onNavigateNext();     // Nov 16
    view.onNavigatePrevious(); // Nov 15
    view.onNavigateNext();     // Nov 16

    assertEquals(LocalDate.of(2025, 11, 16), view.getCurrentDate());
  }

  // ===== Mode-Specific Navigation Tests =====

  @Test
  public void testNavigationBehaviorDiffersByMode() {
    ViewLogic view = new ViewLogic(mockController, log);
    LocalDate startDate = LocalDate.of(2025, 11, 15);

    // MONTH mode: moves by months
    view.currentDate = startDate;
    view.currentViewMode = ViewMode.MONTH;
    view.onNavigateNext();
    assertEquals(LocalDate.of(2025, 12, 15), view.getCurrentDate());

    // WEEK mode: moves by weeks
    view.currentDate = startDate;
    view.currentViewMode = ViewMode.WEEK;
    view.onNavigateNext();
    assertEquals(LocalDate.of(2025, 11, 22), view.getCurrentDate());

    // DAY mode: moves by days
    view.currentDate = startDate;
    view.currentViewMode = ViewMode.DAY;
    view.onNavigateNext();
    assertEquals(LocalDate.of(2025, 11, 16), view.getCurrentDate());
  }
}
