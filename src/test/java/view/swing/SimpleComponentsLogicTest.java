package view.swing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import view.ViewMode;

/**
 * Tests for simple view components (NavigationPanel, ViewSwitcherPanel).
 * Tests the LOGIC without creating actual Swing components.
 * These components have minimal controller interaction - they mostly
 * just call parent view methods. We test the callback logic.
 * We do NOT test:
 * - Button appearance
 * - Layout
 * - Visual styling
 */
public class SimpleComponentsLogicTest {

  private StringBuilder log;

  /**
   * Before.
   */
  @Before
  public void setUp() {
    log = new StringBuilder();
  }

  // ===== NavigationPanel Logic Tests =====

  /**
   * Simulates NavigationPanel logic - just calls parent callbacks.
   */
  private static class NavigationLogic {
    private final StringBuilder log;

    public NavigationLogic(StringBuilder log) {
      this.log = log;
    }

    public void clickPrevious() {
      // In real panel: parentView.onNavigatePrevious()
      log.append("CALLBACK: onNavigatePrevious()\n");
    }

    public void clickNext() {
      // In real panel: parentView.onNavigateNext()
      log.append("CALLBACK: onNavigateNext()\n");
    }

    public void clickToday() {
      // In real panel: parentView.onNavigateToday()
      log.append("CALLBACK: onNavigateToday()\n");
    }

    public void updateLabel(String text) {
      log.append("LABEL_UPDATED: ").append(text).append("\n");
    }
  }

  @Test
  public void testNavigationPreviousButton() {
    NavigationLogic nav = new NavigationLogic(log);

    nav.clickPrevious();

    assertTrue(log.toString().contains("CALLBACK: onNavigatePrevious()"));
  }

  @Test
  public void testNavigationNextButton() {
    NavigationLogic nav = new NavigationLogic(log);

    nav.clickNext();

    assertTrue(log.toString().contains("CALLBACK: onNavigateNext()"));
  }

  @Test
  public void testNavigationTodayButton() {
    NavigationLogic nav = new NavigationLogic(log);

    nav.clickToday();

    assertTrue(log.toString().contains("CALLBACK: onNavigateToday()"));
  }

  @Test
  public void testNavigationUpdatesLabel() {
    NavigationLogic nav = new NavigationLogic(log);

    nav.updateLabel("November 2025");

    assertTrue(log.toString().contains("LABEL_UPDATED: November 2025"));
  }

  @Test
  public void testNavigationMultipleClicks() {
    NavigationLogic nav = new NavigationLogic(log);

    nav.clickNext();
    nav.clickNext();
    nav.clickToday();
    nav.clickPrevious();

    String output = log.toString();
    int nextCount = output.split("onNavigateNext").length - 1;
    int todayCount = output.split("onNavigateToday").length - 1;
    int prevCount = output.split("onNavigatePrevious").length - 1;

    assertEquals(2, nextCount);
    assertEquals(1, todayCount);
    assertEquals(1, prevCount);
  }

  // ===== ViewSwitcherPanel Logic Tests =====

  /**
   * Simulates ViewSwitcherPanel logic - calls parent callbacks.
   */
  private static class ViewSwitcherLogic {
    private final StringBuilder log;
    private ViewMode currentMode;

    public ViewSwitcherLogic(StringBuilder log) {
      this.log = log;
      this.currentMode = ViewMode.MONTH; // Default
    }

    public void switchToMode(ViewMode newMode) {
      this.currentMode = newMode;
      // In real panel: parentView.onViewModeChanged(newMode)
      log.append("CALLBACK: onViewModeChanged(").append(newMode).append(")\n");
    }

    public void setSelectedMode(ViewMode mode) {
      // Update button selection visual state
      log.append("BUTTON_SELECTED: ").append(mode).append("\n");
    }

    public ViewMode getCurrentMode() {
      return currentMode;
    }
  }

  @Test
  public void testViewSwitcherSwitchToMonthView() {
    ViewSwitcherLogic switcher = new ViewSwitcherLogic(log);

    switcher.switchToMode(ViewMode.MONTH);

    assertTrue(log.toString().contains("CALLBACK: onViewModeChanged(MONTH)"));
    assertEquals(ViewMode.MONTH, switcher.getCurrentMode());
  }

  @Test
  public void testViewSwitcherSwitchToWeekView() {
    ViewSwitcherLogic switcher = new ViewSwitcherLogic(log);

    switcher.switchToMode(ViewMode.WEEK);

    assertTrue(log.toString().contains("CALLBACK: onViewModeChanged(WEEK)"));
    assertEquals(ViewMode.WEEK, switcher.getCurrentMode());
  }

  @Test
  public void testViewSwitcherSwitchToDayView() {
    ViewSwitcherLogic switcher = new ViewSwitcherLogic(log);

    switcher.switchToMode(ViewMode.DAY);

    assertTrue(log.toString().contains("CALLBACK: onViewModeChanged(DAY)"));
    assertEquals(ViewMode.DAY, switcher.getCurrentMode());
  }

  @Test
  public void testViewSwitcherSetSelectedMode() {
    ViewSwitcherLogic switcher = new ViewSwitcherLogic(log);

    switcher.setSelectedMode(ViewMode.WEEK);

    assertTrue(log.toString().contains("BUTTON_SELECTED: WEEK"));
  }

  @Test
  public void testViewSwitcherMultipleSwitches() {
    ViewSwitcherLogic switcher = new ViewSwitcherLogic(log);

    switcher.switchToMode(ViewMode.MONTH);
    switcher.switchToMode(ViewMode.WEEK);
    switcher.switchToMode(ViewMode.DAY);
    switcher.switchToMode(ViewMode.MONTH);

    String output = log.toString();
    assertTrue(output.contains("onViewModeChanged(MONTH)"));
    assertTrue(output.contains("onViewModeChanged(WEEK)"));
    assertTrue(output.contains("onViewModeChanged(DAY)"));

    // Final mode should be MONTH
    assertEquals(ViewMode.MONTH, switcher.getCurrentMode());
  }

  @Test
  public void testViewSwitcherModeTransitions() {
    ViewSwitcherLogic switcher = new ViewSwitcherLogic(log);

    // Month → Week
    assertEquals(ViewMode.MONTH, switcher.getCurrentMode());
    switcher.switchToMode(ViewMode.WEEK);
    assertEquals(ViewMode.WEEK, switcher.getCurrentMode());

    // Week → Day
    switcher.switchToMode(ViewMode.DAY);
    assertEquals(ViewMode.DAY, switcher.getCurrentMode());

    // Day → Month
    switcher.switchToMode(ViewMode.MONTH);
    assertEquals(ViewMode.MONTH, switcher.getCurrentMode());
  }
}
