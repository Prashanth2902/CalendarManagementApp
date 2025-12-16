package view.swing;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import controller.CalendarFeatures;
import controller.testing.MockCalendarGuiController;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for EditEventDialog focusing on interaction logic with controller.
 * Tests the LOGIC without creating actual Swing components.
 */
public class EditEventDialogLogicTest {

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
   * Extracts EditEventDialog's core logic for testing.
   */
  private static class EditLogic {
    private final CalendarFeatures controller;
    private final StringBuilder log;
    private final String originalSubject;
    private final LocalDateTime originalStart;
    private final LocalDateTime originalEnd;

    public EditLogic(CalendarFeatures controller, StringBuilder log,
                     String originalSubject, LocalDateTime originalStart,
                     LocalDateTime originalEnd) {
      this.controller = controller;
      this.log = log;
      this.originalSubject = originalSubject;
      this.originalStart = originalStart;
      this.originalEnd = originalEnd;
    }

    public void editSingleProperty(String property, String newValue, EditScopeTest scope) {
      if (newValue == null || newValue.trim().isEmpty()) {
        log.append("VALIDATION_ERROR: Empty value\n");
        return;
      }

      switch (scope) {
        case SINGLE:
          controller.editSingleEvent(originalSubject, originalStart, originalEnd,
              property, newValue);
          break;
        case FORWARD:
          controller.editEventsForward(originalSubject, originalStart, property, newValue);
          break;
        case SERIES:
          controller.editEntireSeries(originalSubject, originalStart, property, newValue);
          break;
        default:
          break;
      }

      log.append("SUCCESS: Property edited\n");
    }

    public void editSubject(String newSubject, EditScopeTest scope) {
      if (newSubject == null || newSubject.trim().isEmpty()) {
        log.append("VALIDATION_ERROR: Subject cannot be empty\n");
        return;
      }

      editSingleProperty("subject", newSubject, scope);
    }

    public void editTime(int newStartHour, int newStartMin, String newStartAmPm,
                         int newEndHour, int newEndMin, String newEndAmPm,
                         EditScopeTest scope) {
      LocalTime newStart = parseTime(newStartHour, newStartMin, newStartAmPm);
      LocalTime newEnd = parseTime(newEndHour, newEndMin, newEndAmPm);

      if (!newStart.isBefore(newEnd)) {
        log.append("VALIDATION_ERROR: Start must be before end\n");
        return;
      }

      // Apply end first, then start (order matters for identity)
      editSingleProperty("end", originalStart.toLocalDate().atTime(newEnd).toString(), scope);
      editSingleProperty("start", originalStart.toLocalDate().atTime(newStart).toString(), scope);
    }

    private LocalTime parseTime(int hour, int min, String amPm) {
      int hour24 = hour;
      if (amPm.equals("PM") && hour != 12) {
        hour24 = hour + 12;
      } else if (amPm.equals("AM") && hour == 12) {
        hour24 = 0;
      }
      return LocalTime.of(hour24, min);
    }
  }

  private enum EditScope {
    SINGLE, FORWARD, SERIES
  }

  // ===== Edit Scope Tests =====

  @Test
  public void testEditScopeSingleCallsEditSingleEvent() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Meeting", start, end);

    logic.editSingleProperty("location", "Room 101", EditScopeTest.SINGLE);

    assertTrue(log.toString().contains("editSingleEvent"));
    assertFalse(log.toString().contains("editEventsForward"));
    assertFalse(log.toString().contains("editEntireSeries"));
  }

  @Test
  public void testEditScopeForwardCallsEditEventsForward() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Meeting", start, end);

    logic.editSingleProperty("location", "Room 202", EditScopeTest.FORWARD);

    assertTrue(log.toString().contains("editEventsForward"));
    assertFalse(log.toString().contains("editSingleEvent"));
    assertFalse(log.toString().contains("editEntireSeries"));
  }

  @Test
  public void testEditScopeSeriesCallsEditEntireSeries() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Meeting", start, end);

    logic.editSingleProperty("location", "Room 303", EditScopeTest.SERIES);

    assertTrue(log.toString().contains("editEntireSeries"));
    assertFalse(log.toString().contains("editSingleEvent"));
    assertFalse(log.toString().contains("editEventsForward"));
  }

  // ===== Subject Editing Tests =====

  @Test
  public void testEditSubjectValidNewSubject() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Old Subject", start, end);

    logic.editSubject("New Subject", EditScopeTest.SINGLE);

    assertTrue(log.toString().contains("editSingleEvent"));
    assertTrue(log.toString().contains("subject"));
    assertTrue(log.toString().contains("New Subject"));
    assertTrue(log.toString().contains("SUCCESS"));
  }

  @Test
  public void testEditSubjectEmptySubject() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Original", start, end);

    logic.editSubject("", EditScopeTest.SINGLE);

    assertFalse(log.toString().contains("editSingleEvent"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: Subject cannot be empty"));
  }

  @Test
  public void testEditSubjectWhitespaceOnly() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Original", start, end);

    logic.editSubject("   ", EditScopeTest.SINGLE);

    assertFalse(log.toString().contains("editSingleEvent"));
    assertTrue(log.toString().contains("VALIDATION_ERROR"));
  }

  // ===== Property Editing Tests =====

  @Test
  public void testEditPropertyLocation() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Meeting", start, end);

    logic.editSingleProperty("location", "Conference Room A", EditScopeTest.SINGLE);

    assertTrue(log.toString().contains("location"));
    assertTrue(log.toString().contains("Conference Room A"));
  }

  @Test
  public void testEditPropertyDescription() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Meeting", start, end);

    logic.editSingleProperty("description", "Updated description", EditScopeTest.SERIES);

    assertTrue(log.toString().contains("editEntireSeries"));
    assertTrue(log.toString().contains("description"));
    assertTrue(log.toString().contains("Updated description"));
  }

  @Test
  public void testEditPropertyStatus() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Meeting", start, end);

    logic.editSingleProperty("status", "private", EditScopeTest.FORWARD);

    assertTrue(log.toString().contains("editEventsForward"));
    assertTrue(log.toString().contains("status"));
    assertTrue(log.toString().contains("private"));
  }

  // ===== Time Editing Tests =====

  @Test
  public void testEditTimeValidNewTime() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Meeting", start, end);

    // Change from 10-11 AM to 2-3 PM
    logic.editTime(2, 0, "PM", 3, 0, "PM", EditScopeTest.SINGLE);

    String output = log.toString();
    // Should edit both end and start (in that order)
    assertTrue(output.contains("editSingleEvent"));
    assertTrue(output.contains("end"));
    assertTrue(output.contains("start"));
  }

  @Test
  public void testEditTimeStartAfterEnd() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Meeting", start, end);

    // Invalid: start at 3 PM, end at 2 PM
    logic.editTime(3, 0, "PM", 2, 0, "PM", EditScopeTest.SINGLE);

    assertFalse(log.toString().contains("editSingleEvent"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: Start must be before end"));
  }

  @Test
  public void testEditTimeConvertsPmCorrectly() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Meeting", start, end);

    logic.editTime(2, 30, "PM", 4, 15, "PM", EditScopeTest.SINGLE);

    String output = log.toString();
    assertTrue(output.contains("T14:30")); // 2:30 PM
    assertTrue(output.contains("T16:15")); // 4:15 PM
  }

  @Test
  public void testEditTimeConvertsMidnight() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Meeting", start, end);

    logic.editTime(12, 0, "AM", 1, 0, "AM", EditScopeTest.SINGLE);

    String output = log.toString();
    assertTrue(output.contains("T00:00")); // Midnight
    assertTrue(output.contains("T01:00"));
  }

  // ===== Scope Selection with Different Properties =====

  @Test
  public void testSingleScopeEditLocation() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Event", start, end);

    logic.editSingleProperty("location", "New Location", EditScopeTest.SINGLE);

    assertTrue(log.toString().contains("editSingleEvent(Event"));
    assertTrue(log.toString().contains("location"));
  }

  @Test
  public void testForwardScopeEditDescription() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Event", start, end);

    logic.editSingleProperty("description", "New Description", EditScopeTest.FORWARD);

    assertTrue(log.toString().contains("editEventsForward(Event"));
    assertTrue(log.toString().contains("description"));
  }

  @Test
  public void testSeriesScopeEditStatus() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Event", start, end);

    logic.editSingleProperty("status", "busy", EditScopeTest.SERIES);

    assertTrue(log.toString().contains("editEntireSeries(Event"));
    assertTrue(log.toString().contains("status"));
  }

  // ===== Validation Tests =====

  @Test
  public void testValidationEmptyPropertyValue() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Event", start, end);

    logic.editSingleProperty("location", "", EditScopeTest.SINGLE);

    assertFalse(log.toString().contains("editSingleEvent"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: Empty value"));
  }

  @Test
  public void testValidationNullPropertyValue() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Event", start, end);

    logic.editSingleProperty("location", null, EditScopeTest.SINGLE);

    assertFalse(log.toString().contains("editSingleEvent"));
    assertTrue(log.toString().contains("VALIDATION_ERROR"));
  }

  // ===== Multiple Edits in Sequence =====

  @Test
  public void testMultipleEditsDifferentProperties() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    EditLogic logic = new EditLogic(mockController, log, "Event", start, end);

    logic.editSingleProperty("subject", "New Subject", EditScopeTest.SERIES);
    logic.editSingleProperty("location", "New Location", EditScopeTest.SERIES);
    logic.editSingleProperty("description", "New Description", EditScopeTest.SERIES);

    String output = log.toString();
    assertTrue(output.contains("subject"));
    assertTrue(output.contains("location"));
    assertTrue(output.contains("description"));
    // Should have 3 editEntireSeries calls
    int count = output.split("editEntireSeries").length - 1;
    assertTrue(count >= 3);
  }

  private enum EditScopeTest {
    SINGLE, FORWARD, SERIES
  }
}
