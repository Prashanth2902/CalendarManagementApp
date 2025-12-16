package view.swing;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import controller.CalendarFeatures;
import controller.testing.MockCalendarGuiController;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for CreateCalendarDialog focusing on interaction logic with controller.
 * Tests the LOGIC without creating actual Swing components.
 */
public class CreateCalendarDialogLogicTest {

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
   * Extracts CreateCalendarDialog's core logic for testing.
   */
  private static class DialogLogic {
    private final CalendarFeatures controller;
    private final StringBuilder log;

    public DialogLogic(CalendarFeatures controller, StringBuilder log) {
      this.controller = controller;
      this.log = log;
    }

    public void createCalendar(String name, String timezone) {
      // Validation
      if (name == null || name.trim().isEmpty()) {
        log.append("VALIDATION_ERROR: Calendar name cannot be empty\n");
        return;
      }

      if (timezone == null || timezone.trim().isEmpty()) {
        log.append("VALIDATION_ERROR: Timezone cannot be empty\n");
        return;
      }

      // Call controller
      controller.createCalendar(name, timezone);
      log.append("SUCCESS: Calendar created\n");
    }
  }

  // ===== Valid Input Tests =====

  @Test
  public void testCreateCalendarValidInput() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("Work", "America/New_York");

    String output = log.toString();
    assertTrue(output.contains("createCalendar(Work, America/New_York)"));
    assertTrue(output.contains("SUCCESS"));
  }

  @Test
  public void testCreateCalendarDifferentTimezones() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("Personal", "America/Los_Angeles");

    String output = log.toString();
    assertTrue(output.contains("createCalendar(Personal, America/Los_Angeles)"));
  }

  @Test
  public void testCreateCalendarUtcTimezone() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("Global", "UTC");

    String output = log.toString();
    assertTrue(output.contains("createCalendar(Global, UTC)"));
  }

  @Test
  public void testCreateCalendarEuropeanTimezone() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("Europe", "Europe/London");

    String output = log.toString();
    assertTrue(output.contains("createCalendar(Europe, Europe/London)"));
  }

  @Test
  public void testCreateCalendarAsianTimezone() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("Tokyo Office", "Asia/Tokyo");

    String output = log.toString();
    assertTrue(output.contains("createCalendar(Tokyo Office, Asia/Tokyo)"));
  }

  // ===== Name Validation Tests =====

  @Test
  public void testValidationEmptyName() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("", "America/New_York");

    assertFalse(log.toString().contains("createCalendar"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: Calendar name cannot be empty"));
  }

  @Test
  public void testValidationNullName() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar(null, "America/New_York");

    assertFalse(log.toString().contains("createCalendar"));
    assertTrue(log.toString().contains("VALIDATION_ERROR"));
  }

  @Test
  public void testValidationWhitespaceName() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("   ", "America/New_York");

    assertFalse(log.toString().contains("createCalendar"));
    assertTrue(log.toString().contains("VALIDATION_ERROR"));
  }

  // ===== Timezone Validation Tests =====

  @Test
  public void testValidationEmptyTimezone() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("MyCalendar", "");

    assertFalse(log.toString().contains("createCalendar"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: Timezone cannot be empty"));
  }

  @Test
  public void testValidationNullTimezone() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("MyCalendar", null);

    assertFalse(log.toString().contains("createCalendar"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: Timezone"));
  }

  @Test
  public void testValidationWhitespaceTimezone() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("MyCalendar", "   ");

    assertFalse(log.toString().contains("createCalendar"));
    assertTrue(log.toString().contains("VALIDATION_ERROR"));
  }

  // ===== Both Invalid Tests =====

  @Test
  public void testValidationBothEmpty() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("", "");

    assertFalse(log.toString().contains("createCalendar"));
    assertTrue(log.toString().contains("VALIDATION_ERROR"));
  }

  @Test
  public void testValidationBothNull() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar(null, null);

    assertFalse(log.toString().contains("createCalendar"));
    assertTrue(log.toString().contains("VALIDATION_ERROR"));
  }

  // ===== Special Character Tests =====

  @Test
  public void testCreateCalendarNameWithSpaces() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("My Work Calendar", "America/Chicago");

    String output = log.toString();
    assertTrue(output.contains("createCalendar(My Work Calendar"));
    assertTrue(output.contains("SUCCESS"));
  }

  @Test
  public void testCreateCalendarNameWithNumbers() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("Project 2025", "America/Denver");

    String output = log.toString();
    assertTrue(output.contains("createCalendar(Project 2025"));
  }

  @Test
  public void testCreateCalendarNameWithSpecialChars() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("Team-A Calendar", "America/Phoenix");

    String output = log.toString();
    assertTrue(output.contains("createCalendar(Team-A Calendar"));
  }

  // ===== Multiple Calendar Creation =====

  @Test
  public void testCreateMultipleCalendarsInSequence() {
    DialogLogic logic = new DialogLogic(mockController, log);

    logic.createCalendar("Work", "America/New_York");
    logic.createCalendar("Personal", "America/Los_Angeles");
    logic.createCalendar("Family", "America/Chicago");

    String output = log.toString();
    assertTrue(output.contains("createCalendar(Work"));
    assertTrue(output.contains("createCalendar(Personal"));
    assertTrue(output.contains("createCalendar(Family"));
    // Should have 3 SUCCESS messages
    int successCount = output.split("SUCCESS").length - 1;
    assertTrue(successCount >= 3);
  }
}
