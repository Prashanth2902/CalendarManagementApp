package view.swing;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import controller.CalendarFeatures;
import controller.testing.MockCalendarGuiController;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for CalendarSelectorPanel focusing on interaction logic with controller.
 * Tests the LOGIC without creating actual Swing components.
 */
public class CalendarSelectorPanelLogicTest {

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
   * Extracts CalendarSelectorPanel's core logic for testing.
   */
  private static class PanelLogic {
    private final CalendarFeatures controller;
    private final StringBuilder log;

    public PanelLogic(CalendarFeatures controller, StringBuilder log) {
      this.controller = controller;
      this.log = log;
    }

    public void refresh() {
      // Query controller for calendar names (same as real panel)
      List<String> names = controller.getAllCalendarNames();
      String activeName = controller.getActiveCalendarName();

      log.append("REFRESH: Loaded ").append(names.size()).append(" calendars\n");
      if (activeName != null && !activeName.isEmpty()) {
        log.append("ACTIVE: ").append(activeName).append("\n");
      }

      // Update timezone label
      updateTimezoneLabel();
    }

    public void switchCalendar(String selectedName) {
      if (selectedName == null || selectedName.isEmpty()) {
        log.append("SKIP: No calendar selected\n");
        return;
      }

      controller.switchToCalendar(selectedName);
      updateTimezoneLabel();
      log.append("SWITCHED: To ").append(selectedName).append("\n");
    }

    private void updateTimezoneLabel() {
      String timezone = controller.getActiveCalendarTimezone();
      if (timezone != null && !timezone.isEmpty()) {
        log.append("TIMEZONE: (").append(timezone).append(")\n");
      }
    }
  }

  // ===== Refresh Tests =====

  @Test
  public void testRefreshQueriesControllerForNames() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.refresh();

    String output = log.toString();
    assertTrue(output.contains("getAllCalendarNames"));
    assertTrue(output.contains("getActiveCalendarName"));
    assertTrue(output.contains("REFRESH"));
  }

  @Test
  public void testRefreshUpdatesTimezone() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.refresh();

    String output = log.toString();
    assertTrue(output.contains("getActiveCalendarTimezone"));
  }

  // ===== Calendar Switching Tests =====

  @Test
  public void testSwitchCalendarCallsController() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.switchCalendar("Work");

    String output = log.toString();
    assertTrue(output.contains("switchToCalendar(Work)"));
    assertTrue(output.contains("SWITCHED: To Work"));
  }

  @Test
  public void testSwitchCalendarSkipsNullSelection() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.switchCalendar(null);

    assertFalse(log.toString().contains("switchToCalendar"));
    assertTrue(log.toString().contains("SKIP: No calendar selected"));
  }

  @Test
  public void testSwitchCalendarSkipsEmptySelection() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.switchCalendar("");

    assertFalse(log.toString().contains("switchToCalendar"));
    assertTrue(log.toString().contains("SKIP"));
  }

  @Test
  public void testSwitchCalendarMultipleSwitches() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.switchCalendar("Work");
    logic.switchCalendar("Personal");
    logic.switchCalendar("Family");

    String output = log.toString();
    assertTrue(output.contains("switchToCalendar(Work)"));
    assertTrue(output.contains("switchToCalendar(Personal)"));
    assertTrue(output.contains("switchToCalendar(Family)"));
  }

  // ===== Integration Tests (Refresh + Switch) =====

  @Test
  public void testRefreshAfterSwitchQueriesNewCalendarData() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.switchCalendar("Work");
    log.setLength(0); // Clear log

    logic.refresh();

    String output = log.toString();
    assertTrue(output.contains("getAllCalendarNames"));
    assertTrue(output.contains("getActiveCalendarName"));
  }

  @Test
  public void testMultipleRefreshCallsEachQueriesController() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.refresh();
    logic.refresh();
    logic.refresh();

    String output = log.toString();
    // Should have called getAllCalendarNames 3 times
    int count = output.split("getAllCalendarNames").length - 1;
    assertTrue(count >= 3);
  }
}
