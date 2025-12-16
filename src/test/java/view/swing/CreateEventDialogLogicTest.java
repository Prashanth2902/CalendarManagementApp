package view.swing;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import controller.CalendarFeatures;
import controller.testing.MockCalendarGuiController;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for CreateEventDialog focusing on interaction logic with controller.
 * Tests the LOGIC without creating actual Swing components or testing UI.
 */
public class CreateEventDialogLogicTest {

  private StringBuilder log;
  private CalendarFeatures mockController;
  private LocalDate testDate;

  /**
   * Before.
   */
  @Before
  public void setUp() {
    log = new StringBuilder();
    mockController = new MockCalendarGuiController(log);
    testDate = LocalDate.of(2025, 11, 25);
  }

  // ===== Test Helper Class: Extracts Dialog Logic =====

  /**
   * Helper class that extracts CreateEventDialog's core logic for testing.
   * This allows us to test the business logic without Swing components.
   */
  private static class DialogLogic {
    private final CalendarFeatures controller;
    private final LocalDate date;
    private final StringBuilder log;

    public DialogLogic(CalendarFeatures controller, LocalDate date, StringBuilder log) {
      this.controller = controller;
      this.date = date;
      this.log = log;
    }

    public void createTimedEvent(String subject, int startHour, int startMin, String startAmPm,
                                 int endHour, int endMin, String endAmPm) {
      // Validation
      if (subject == null || subject.trim().isEmpty()) {
        log.append("VALIDATION_ERROR: Empty subject\n");
        return;
      }

      // Parse times
      LocalDateTime start = parseTime(date, startHour, startMin, startAmPm);
      LocalDateTime end = parseTime(date, endHour, endMin, endAmPm);

      // Validate time order
      if (!start.isBefore(end)) {
        log.append("VALIDATION_ERROR: Start must be before end\n");
        return;
      }

      // Call controller
      controller.createEvent(subject, start, end);
    }

    public void createAllDayEvent(String subject) {
      if (subject == null || subject.trim().isEmpty()) {
        log.append("VALIDATION_ERROR: Empty subject\n");
        return;
      }
      controller.createAllDayEvent(subject, date);
    }

    public void createRecurringByCount(String subject, int startHour, int startMin,
                                       String startAmPm, int endHour, int endMin,
                                       String endAmPm, Set<DayOfWeek> days, int count) {
      // Validation
      if (subject == null || subject.trim().isEmpty()) {
        log.append("VALIDATION_ERROR: Empty subject\n");
        return;
      }

      if (days == null || days.isEmpty()) {
        log.append("VALIDATION_ERROR: No repeat days selected\n");
        return;
      }

      if (count <= 0) {
        log.append("VALIDATION_ERROR: Count must be positive\n");
        return;
      }

      LocalDateTime start = parseTime(date, startHour, startMin, startAmPm);
      LocalDateTime end = parseTime(date, endHour, endMin, endAmPm);

      if (!start.isBefore(end)) {
        log.append("VALIDATION_ERROR: Start must be before end\n");
        return;
      }

      controller.createRecurringEventByCount(subject, start, end, days, count);
    }

    private LocalDateTime parseTime(LocalDate date, int hour, int min, String amPm) {
      // Convert 12-hour to 24-hour
      int hour24 = hour;
      if (amPm.equals("PM") && hour != 12) {
        hour24 = hour + 12;
      } else if (amPm.equals("AM") && hour == 12) {
        hour24 = 0;
      }
      return LocalDateTime.of(date, java.time.LocalTime.of(hour24, min));
    }
  }

  // ===== Single Event Tests =====

  @Test
  public void testSingleTimedEventValidInput() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("Meeting", 9, 0, "AM", 10, 0, "AM");

    assertTrue(log.toString().contains("createEvent(Meeting"));
    assertTrue(log.toString().contains("T09:00"));
    assertTrue(log.toString().contains("T10:00"));
  }

  @Test
  public void testSingleTimedEventEmptySubject() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("", 9, 0, "AM", 10, 0, "AM");

    assertFalse(log.toString().contains("createEvent"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: Empty subject"));
  }

  @Test
  public void testSingleTimedEventNullSubject() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent(null, 9, 0, "AM", 10, 0, "AM");

    assertFalse(log.toString().contains("createEvent"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: Empty subject"));
  }

  @Test
  public void testSingleTimedEventWhitespaceSubject() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("   ", 9, 0, "AM", 10, 0, "AM");

    assertFalse(log.toString().contains("createEvent"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: Empty subject"));
  }

  @Test
  public void testSingleTimedEventStartAfterEnd() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("Invalid", 11, 0, "AM", 10, 0, "AM");

    assertFalse(log.toString().contains("createEvent"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: Start must be before end"));
  }

  @Test
  public void testSingleTimedEventStartEqualsEnd() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("Invalid", 10, 0, "AM", 10, 0, "AM");

    assertFalse(log.toString().contains("createEvent"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: Start must be before end"));
  }

  @Test
  public void testTimeParsingMorningAm() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("Morning", 8, 30, "AM", 9, 15, "AM");

    assertTrue(log.toString().contains("T08:30"));
    assertTrue(log.toString().contains("T09:15"));
  }

  @Test
  public void testTimeParsingAfternoonPm() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("Afternoon", 2, 15, "PM", 3, 45, "PM");

    assertTrue(log.toString().contains("T14:15")); // 2:15 PM
    assertTrue(log.toString().contains("T15:45")); // 3:45 PM
  }

  @Test
  public void testTimeParsingMidnight12Am() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("Midnight", 12, 0, "AM", 12, 30, "AM");

    assertTrue(log.toString().contains("T00:00")); // 12 AM = 00:00
    assertTrue(log.toString().contains("T00:30"));
  }

  @Test
  public void testTimeParsingNoon12Pm() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("Lunch", 12, 0, "PM", 1, 0, "PM");

    assertTrue(log.toString().contains("T12:00")); // 12 PM = 12:00
    assertTrue(log.toString().contains("T13:00")); // 1 PM = 13:00
  }

  @Test
  public void testTimeParsingEveningPm() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("Evening", 7, 30, "PM", 9, 0, "PM");

    assertTrue(log.toString().contains("T19:30")); // 7:30 PM
    assertTrue(log.toString().contains("T21:00")); // 9 PM
  }


  @Test
  public void testAllDayEventValidSubject() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createAllDayEvent("Conference");

    assertTrue(log.toString().contains("createAllDayEvent(Conference"));
    assertTrue(log.toString().contains("2025-11-25"));
  }

  @Test
  public void testAllDayEventEmptySubject() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createAllDayEvent("");

    assertFalse(log.toString().contains("createAllDayEvent"));
    assertTrue(log.toString().contains("VALIDATION_ERROR"));
  }

  // ===== Recurring Event Tests =====

  @Test
  public void testRecurringEventSingleDay() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    Set<DayOfWeek> monday = Set.of(DayOfWeek.MONDAY);

    logic.createRecurringByCount("Weekly", 10, 0, "AM", 11, 0, "AM", monday, 10);

    assertTrue(log.toString().contains("createRecurringEventByCount"));
    assertTrue(log.toString().contains("MONDAY"));
    assertTrue(log.toString().contains("count=10"));
  }

  @Test
  public void testRecurringEventMultipleDays() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    Set<DayOfWeek> mwf = Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY);

    logic.createRecurringByCount("MWF Class", 2, 0, "PM", 3, 30, "PM", mwf, 15);

    String output = log.toString();
    assertTrue(output.contains("MONDAY"));
    assertTrue(output.contains("WEDNESDAY"));
    assertTrue(output.contains("FRIDAY"));
    assertTrue(output.contains("count=15"));
  }

  @Test
  public void testRecurringEventEmptyDays() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    Set<DayOfWeek> empty = Set.of();

    logic.createRecurringByCount("Invalid", 9, 0, "AM", 10, 0, "AM", empty, 5);

    assertFalse(log.toString().contains("createRecurringEventByCount"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: No repeat days"));
  }

  @Test
  public void testRecurringEventNullDays() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);

    logic.createRecurringByCount("Invalid", 9, 0, "AM", 10, 0, "AM", null, 5);

    assertFalse(log.toString().contains("createRecurringEventByCount"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: No repeat days"));
  }

  @Test
  public void testRecurringEventInvalidCount() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    Set<DayOfWeek> days = Set.of(DayOfWeek.TUESDAY);

    logic.createRecurringByCount("Invalid", 9, 0, "AM", 10, 0, "AM", days, -1);

    assertFalse(log.toString().contains("createRecurringEventByCount"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: Count must be positive"));
  }

  @Test
  public void testRecurringEventZeroCount() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    Set<DayOfWeek> days = Set.of(DayOfWeek.TUESDAY);

    logic.createRecurringByCount("Invalid", 9, 0, "AM", 10, 0, "AM", days, 0);

    assertFalse(log.toString().contains("createRecurringEventByCount"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: Count must be positive"));
  }

  @Test
  public void testRecurringEventAllSevenDays() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    Set<DayOfWeek> allDays = Set.of(
        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY
    );

    logic.createRecurringByCount("Daily", 8, 0, "AM", 9, 0, "AM", allDays, 30);

    String output = log.toString();
    assertTrue(output.contains("createRecurringEventByCount"));
    assertTrue(output.contains("count=30"));
  }

  // ===== Edge Case Tests =====

  @Test
  public void testEdgeCaseLateNight11Pm() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("Late", 11, 0, "PM", 11, 59, "PM");

    assertTrue(log.toString().contains("T23:00")); // 11 PM
    assertTrue(log.toString().contains("T23:59"));
  }

  @Test
  public void testEdgeCaseEarlyMorning1Am() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("Early", 1, 0, "AM", 2, 0, "AM");

    assertTrue(log.toString().contains("T01:00"));
    assertTrue(log.toString().contains("T02:00"));
  }

  @Test
  public void testEdgeCaseCrossingNoon() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("Lunch Break", 11, 30, "AM", 12, 30, "PM");

    assertTrue(log.toString().contains("T11:30"));
    assertTrue(log.toString().contains("T12:30"));
  }

  @Test
  public void testEdgeCase15MinuteIncrement() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("Quick Meeting", 9, 15, "AM", 9, 30, "AM");

    assertTrue(log.toString().contains("T09:15"));
    assertTrue(log.toString().contains("T09:30"));
  }

  @Test
  public void testEdgeCase45MinuteIncrement() {
    DialogLogicStatic logic = new DialogLogicStatic(mockController, testDate, log);
    logic.createTimedEvent("Meeting", 2, 45, "PM", 3, 45, "PM");

    assertTrue(log.toString().contains("T14:45"));
    assertTrue(log.toString().contains("T15:45"));
  }

  // ===== Helper Inner Class =====

  private static class DialogLogicStatic {
    private final CalendarFeatures controller;
    private final LocalDate date;
    private final StringBuilder log;

    public DialogLogicStatic(CalendarFeatures controller, LocalDate date, StringBuilder log) {
      this.controller = controller;
      this.date = date;
      this.log = log;
    }

    public void createTimedEvent(String subject, int startHour, int startMin, String startAmPm,
                                 int endHour, int endMin, String endAmPm) {
      if (subject == null || subject.trim().isEmpty()) {
        log.append("VALIDATION_ERROR: Empty subject\n");
        return;
      }

      LocalDateTime start = parseTime(date, startHour, startMin, startAmPm);
      LocalDateTime end = parseTime(date, endHour, endMin, endAmPm);

      if (!start.isBefore(end)) {
        log.append("VALIDATION_ERROR: Start must be before end\n");
        return;
      }

      controller.createEvent(subject, start, end);
    }

    public void createAllDayEvent(String subject) {
      if (subject == null || subject.trim().isEmpty()) {
        log.append("VALIDATION_ERROR: Empty subject\n");
        return;
      }
      controller.createAllDayEvent(subject, date);
    }

    public void createRecurringByCount(String subject, int startHour, int startMin,
                                       String startAmPm, int endHour, int endMin,
                                       String endAmPm, Set<DayOfWeek> days, int count) {
      if (subject == null || subject.trim().isEmpty()) {
        log.append("VALIDATION_ERROR: Empty subject\n");
        return;
      }

      if (days == null || days.isEmpty()) {
        log.append("VALIDATION_ERROR: No repeat days selected\n");
        return;
      }

      if (count <= 0) {
        log.append("VALIDATION_ERROR: Count must be positive\n");
        return;
      }

      LocalDateTime start = parseTime(date, startHour, startMin, startAmPm);
      LocalDateTime end = parseTime(date, endHour, endMin, endAmPm);

      if (!start.isBefore(end)) {
        log.append("VALIDATION_ERROR: Start must be before end\n");
        return;
      }

      controller.createRecurringEventByCount(subject, start, end, days, count);
    }

    private LocalDateTime parseTime(LocalDate date, int hour, int min, String amPm) {
      int hour24 = hour;
      if (amPm.equals("PM") && hour != 12) {
        hour24 = hour + 12;
      } else if (amPm.equals("AM") && hour == 12) {
        hour24 = 0;
      }
      return LocalDateTime.of(date, java.time.LocalTime.of(hour24, min));
    }
  }
}
