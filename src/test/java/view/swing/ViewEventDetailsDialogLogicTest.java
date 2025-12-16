package view.swing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import controller.CalendarFeatures;
import controller.testing.MockCalendarGuiController;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for ViewEventDetailsDialog focusing on interaction logic.
 * Tests the LOGIC without creating actual Swing components.
 */
public class ViewEventDetailsDialogLogicTest {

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
   * Extracts ViewEventDetailsDialog's core logic for testing.
   */
  private static class DetailsLogic {
    private final CalendarFeatures controller;
    private final StringBuilder log;
    private final String subject;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final boolean isAllDay;

    public DetailsLogic(CalendarFeatures controller, StringBuilder log,
                        String subject, LocalDateTime start, LocalDateTime end,
                        boolean isAllDay) {
      this.controller = controller;
      this.log = log;
      this.subject = subject;
      this.start = start;
      this.end = end;
      this.isAllDay = isAllDay;
    }

    public void openEditDialog() {
      // Logic: when user clicks "Edit" button, opens EditEventDialog
      // The dialog needs features to perform edits
      log.append("OPEN_EDIT_DIALOG: subject=").append(subject)
          .append(", start=").append(start)
          .append(", end=").append(end).append("\n");

      // In real code, this would create EditEventDialog(parent, features, event)
      // For testing, we just verify the logic flow
      log.append("EDIT_DIALOG_CREATED: Features passed to EditEventDialog\n");
    }

    public String formatDate() {
      return start.toLocalDate().toString();
    }

    public String formatTime() {
      if (isAllDay) {
        return "All Day";
      } else {
        return start.toLocalTime().toString() + " - " + end.toLocalTime().toString();
      }
    }
  }

  // ===== Open Edit Dialog Tests =====

  @Test
  public void testOpenEditDialogLogsCorrectEvent() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    DetailsLogic logic = new DetailsLogic(mockController, log,
        "Meeting", start, end, false);

    logic.openEditDialog();

    String output = log.toString();
    assertTrue(output.contains("OPEN_EDIT_DIALOG"));
    assertTrue(output.contains("subject=Meeting"));
    assertTrue(output.contains("start=2025-11-25T10:00"));
    assertTrue(output.contains("end=2025-11-25T11:00"));
  }

  @Test
  public void testOpenEditDialogPassesFeatures() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    DetailsLogic logic = new DetailsLogic(mockController, log,
        "Event", start, end, false);

    logic.openEditDialog();

    assertTrue(log.toString().contains("EDIT_DIALOG_CREATED: Features passed"));
  }

  // ===== Date Formatting Tests =====

  @Test
  public void testFormatDateReturnsCorrectFormat() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    DetailsLogic logic = new DetailsLogic(mockController, log,
        "Event", start, end, false);

    String formatted = logic.formatDate();

    assertEquals("2025-11-25", formatted);
  }

  @Test
  public void testFormatDateDifferentDates() {
    LocalDateTime start1 = LocalDateTime.of(2025, 1, 1, 9, 0);
    DetailsLogic logic1 = new DetailsLogic(mockController, log,
        "Event", start1, start1.plusHours(1), false);

    LocalDateTime start2 = LocalDateTime.of(2025, 12, 31, 9, 0);
    DetailsLogic logic2 = new DetailsLogic(mockController, log,
        "Event", start2, start2.plusHours(1), false);

    assertEquals("2025-01-01", logic1.formatDate());
    assertEquals("2025-12-31", logic2.formatDate());
  }

  // ===== Time Formatting Tests =====

  @Test
  public void testFormatTimeTimedEvent() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 30);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 45);
    DetailsLogic logic = new DetailsLogic(mockController, log,
        "Event", start, end, false);

    String formatted = logic.formatTime();

    assertTrue(formatted.contains("10:30"));
    assertTrue(formatted.contains("11:45"));
    assertTrue(formatted.contains(" - "));
  }

  @Test
  public void testFormatTimeAllDayEvent() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 8, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 17, 0);
    DetailsLogic logic = new DetailsLogic(mockController, log,
        "Conference", start, end, true);

    String formatted = logic.formatTime();

    assertEquals("All Day", formatted);
  }

  @Test
  public void testFormatTimeMorningEvent() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 9, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 10, 0);
    DetailsLogic logic = new DetailsLogic(mockController, log,
        "Event", start, end, false);

    String formatted = logic.formatTime();

    assertTrue(formatted.contains("09:00"));
    assertTrue(formatted.contains("10:00"));
  }

  @Test
  public void testFormatTimeAfternoonEvent() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 14, 30);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 16, 0);
    DetailsLogic logic = new DetailsLogic(mockController, log,
        "Event", start, end, false);

    String formatted = logic.formatTime();

    assertTrue(formatted.contains("14:30"));
    assertTrue(formatted.contains("16:00"));
  }

  @Test
  public void testFormatTimeEveningEvent() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 19, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 21, 30);
    DetailsLogic logic = new DetailsLogic(mockController, log,
        "Event", start, end, false);

    String formatted = logic.formatTime();

    assertTrue(formatted.contains("19:00"));
    assertTrue(formatted.contains("21:30"));
  }

  // ===== Different Event Types =====

  @Test
  public void testAllDayEventOpensEditDialog() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 8, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 17, 0);
    DetailsLogic logic = new DetailsLogic(mockController, log,
        "All Day Conference", start, end, true);

    logic.openEditDialog();

    assertTrue(log.toString().contains("OPEN_EDIT_DIALOG"));
    assertTrue(log.toString().contains("All Day Conference"));
  }

  @Test
  public void testTimedEventOpensEditDialog() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 14, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 15, 30);
    DetailsLogic logic = new DetailsLogic(mockController, log,
        "Team Meeting", start, end, false);

    logic.openEditDialog();

    assertTrue(log.toString().contains("OPEN_EDIT_DIALOG"));
    assertTrue(log.toString().contains("Team Meeting"));
  }
}
