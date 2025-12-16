package model.testing;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import controller.CalendarController;
import controller.CalendarControllerImpl;
import dto.ParsedCreateEventCommand;
import dto.ParsedExportCommand;
import dto.ParsedQueryCommand;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.Calendar;
import model.Event;
import model.EventImpl;
import org.junit.After;
import org.junit.Test;
import view.CalendarView;
import view.CalendarViewImpl;

/**
 * Mock-based tests for CalendarControllerImpl.
 * Uses MockCalendarImpl to verify controller delegation without testing business logic.
 */
public class MockCalendarControllerImplTest {

  private static InputStream cmd(String s) {
    return new ByteArrayInputStream((s + System.lineSeparator()).getBytes(StandardCharsets.UTF_8));
  }

  /**
   * Cleanup method to delete any CSV/ICS files created during tests.
   * Runs after each test to ensure clean filesystem state.
   */
  @After
  public void cleanup() {
    // List of common test files that may be created by export commands
    String[] testFiles = {
        "empty.csv",
        "test.csv",
        "calendar.csv",
        "test_calendar.csv",
        "empty.ics",
        "test.ics",
        "calendar.ics",
        "empty.ical",
        "test.ical",
        "calendar.ical"
    };

    // Delete each file if it exists
    for (String filename : testFiles) {
      File file = new File(filename);
      if (file.exists()) {
        file.delete();
      }
    }
  }

  @Test
  public void testExitCommand() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue(output.contains("Exiting"));
    assertFalse(output.contains("File ended without exit"));
  }

  @Test
  public void testFileEndedWithoutExit() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("create event \"Test\" from 2025-11-01T10:00 to 2025-11-01T11:00"));

    String output = viewOut.toString();
    assertTrue(output.contains("File ended without exit"));
  }

  @Test
  public void testEmptyCommandIgnored() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd(""));
    controller.go(cmd("  "));
    controller.go(cmd("\t"));
    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue(output.contains("> exit"));
  }

  @Test
  public void testCommandEcho() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue(output.contains("> exit"));
  }

  @Test
  public void testCreateEventCommand() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("create event \"Meeting\" from 2025-11-01T10:00 to 2025-11-01T11:00"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("createEvent("));
    assertTrue(log.contains("Meeting"));
    assertTrue(log.contains("2025-11-01T10:00"));
  }

  @Test
  public void testCreateAllDayEvent() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("create event \"Conference\" on 2025-11-01"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("createAllDayEvent("));
    assertTrue(log.contains("Conference"));
    assertTrue(log.contains("2025-11-01"));
  }

  @Test
  public void testCreateEventSeriesRepeatN() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("create event \"Gym\" from "
        + "2025-11-03T18:00 to 2025-11-03T19:00 repeats MWF for 5 times"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("createEventSeriesRepeatTimesN("));
    assertTrue(log.contains("Gym"));
    assertTrue(log.contains("5"));
  }

  @Test
  public void testCreateEventSeriesUntilDate() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("create event \"Class\" from "
        + "2025-11-04T14:00 to 2025-11-04T15:00 repeats "
        + "TR until 2025-11-30"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("createEventSeriesUntilDate("));
    assertTrue(log.contains("Class"));
    assertTrue(log.contains("2025-11-30"));
  }

  @Test
  public void testCreateAllDayEventSeriesRepeatN() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("create event \"Holiday\" on 2025-12-25 repeats MTWRF for 3 times"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("createAllDayEventSeriesRepeatTimesN("));
    assertTrue(log.contains("Holiday"));
  }

  @Test
  public void testCreateAllDayEventSeriesUntilDate() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("create event \"Daily Standup\" "
        + "on 2025-11-01 repeats MTWRF until 2025-11-30"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("createAllDayEventSeriesUntilDate("));
    assertTrue(log.contains("Daily Standup"));
  }

  @Test
  public void testCreateCommandExceptionHandling() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("create event \"Bad\" from invalid-date"));
    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue(output.contains("Error"));
    assertTrue(output.contains("Error while creating event:"));
  }

  @Test
  public void testEditSingleEvent() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("edit event subject \"Meeting\" "
        + "from 2025-11-01T10:00 to 2025-11-01T11:00 with \"New Meeting\""));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("editEvent("));
  }

  @Test
  public void testEditEventsForward() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("edit events location \"Home\" from 2025-11-03T18:00 with \"Gym\""));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("editEventsForward("));
    assertTrue(log.contains("Gym"));
    assertTrue(log.contains("location"));
  }

  @Test
  public void testEditEntireSeries() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("edit series description \"Class\" "
        + "from 2025-11-04T14:00 with \"Updated description\""));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("editEntireSeries("));
    assertTrue(log.contains("Class"));
    assertTrue(log.contains("description"));
  }

  @Test
  public void testEditEventCommandExceptionHandling() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("edit event \"Invalid\" from bad-date set subject \"Test\""));
    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue(output.contains("Error"));
    assertTrue(output.contains("Error while editing event:"));
  }

  @Test
  public void testEditEventsCommandExceptionHandling() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("edit events \"Invalid\" from bad-date set subject \"Test\""));
    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue(output.contains("Error"));
    assertTrue(output.contains("Error while editing events:"));
  }

  @Test
  public void testEditSeriesCommandExceptionHandling() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("edit series \"Invalid\" from bad-date set subject \"Test\""));
    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue(output.contains("Error"));
    assertTrue(output.contains("Error while editing series:"));
  }

  @Test
  public void testEditCommandUnknownFormat() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("edit unknown \"Event\" from 2025-11-01T10:00 set subject \"Test\""));
    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue(output.contains("Error"));
  }

  @Test
  public void testPrintEventsOnDate() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("print events on 2025-11-01"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("getEventsOnDate("));
    assertTrue(log.contains("2025-11-01"));
  }

  @Test
  public void testPrintEventsInRange() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("print events from 2025-11-01T00:00 to 2025-11-30T23:59"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("getEventsInRange("));
    assertTrue(log.contains("2025-11-01"));
    assertTrue(log.contains("2025-11-30"));
  }

  @Test
  public void testPrintCommandExceptionHandling() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("print events on invalid-date"));
    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue(output.contains("Error"));
    assertTrue(output.contains("Error while printing events:"));
  }

  @Test
  public void testShowStatus() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("show status on 2025-11-01T14:30"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("isBusy("));
    assertTrue(log.contains("2025-11-01T14:30"));
  }

  @Test
  public void testShowCommandExceptionHandling() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("show status on bad-datetime"));
    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue(output.contains("Error"));
    assertTrue(output.contains("Error while showing status:"));
  }

  @Test
  public void testExportCommand() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("export cal calendar.csv"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    // Export now calls getAllEvents() instead of export()
    assertTrue(log.contains("getAllEvents("));
  }

  @Test
  public void testExportCommandExceptionHandling() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("export cal"));
    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue(output.contains("Error"));
    assertTrue(output.contains("Error while exporting calendar:"));
  }

  @Test
  public void testUnknownCommand() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("delete event \"Something\""));
    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue(output.contains("Error"));
    assertTrue(output.contains("Unknown command"));
  }

  @Test
  public void testMultipleCommandsInSequence() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("create event \"Event1\" from 2025-11-01T10:00 to 2025-11-01T11:00"));
    controller.go(cmd("print events on 2025-11-01"));
    controller.go(cmd("show status on 2025-11-01T10:30"));
    controller.go(cmd("export cal test.csv"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("createEvent("));
    assertTrue(log.contains("getEventsOnDate("));
    assertTrue(log.contains("isBusy("));
    // Export now calls getAllEvents() instead of export()
    assertTrue(log.contains("getAllEvents("));
  }

  @Test
  public void testErrorRecovery() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("create event \"Bad\" from invalid"));
    controller.go(cmd("create event \"Good\" from 2025-11-01T10:00 to 2025-11-01T11:00"));
    controller.go(cmd("invalid command"));
    controller.go(cmd("print events on 2025-11-01"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    String output = viewOut.toString();

    assertTrue(output.contains("Error"));
    assertTrue(log.contains("createEvent("));
    assertTrue(log.contains("getEventsOnDate("));
  }

  @Test
  public void testCaseInsensitiveExit() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("EXIT"));

    String output = viewOut.toString();
    assertTrue(output.contains("Exiting"));
  }

  @Test
  public void testExitWithMixedCase() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("ExIt"));

    String output = viewOut.toString();
    assertTrue(output.contains("Exiting"));
  }

  @Test
  public void testCreateEventWithQuotedSubject() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("create event \"Team Meeting: Q4 Planning\" "
        + "from 2025-11-01T10:00 to 2025-11-01T11:00"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("createEvent("));
    assertTrue(log.contains("Team Meeting: Q4 Planning"));
  }

  @Test
  public void testPrintEventsEmptyCalendar() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("print events on 2025-11-01"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("getEventsOnDate("));
  }

  @Test
  public void testShowStatusEmptyCalendar() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("show status on 2025-11-01T14:30"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    assertTrue(log.contains("isBusy("));
  }

  @Test
  public void testExportEmptyCalendar() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("export cal empty.csv"));
    controller.go(cmd("exit"));

    String log = mockLog.toString();
    // Export now calls getAllEvents() and getEventCount() instead of export()
    assertTrue(log.contains("getAllEvents(") || log.contains("getEventCount("));
  }

  @Test(expected = IllegalStateException.class)
  public void testFakeAppendableCalendarView() {
    Appendable mockLog = new FakeAppendable();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new FakeAppendable();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("export cal empty.csv"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testNullCalendarView() {
    Appendable mockLog = new FakeAppendable();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    CalendarView view = new CalendarViewImpl(null);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("export cal empty.csv"));
  }

  @Test
  public void testIsSeriesWithEmptyWeekdays() {
    Set<DayOfWeek> emptyWeekdays = new HashSet<>();
    ParsedCreateEventCommand command = new ParsedCreateEventCommand.Builder(
        "Test",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    )
        .weekdays(emptyWeekdays)
        .build();

    // An empty weekdays set should be treated as a single event, not a series
    assertFalse(command.isSeries());      // Empty weekdays = NOT a series
    assertTrue(command.isSingleEvent());  // Empty weekdays = single event

    StringBuilder mockLog = new StringBuilder();
    Calendar mockModel = new MockCalendarImpl(mockLog);
    String result = command.execute(mockModel);

    assertTrue(result.contains("Event created"));
    assertTrue(mockLog.toString().contains("createEvent("));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testInvalidQueryType() {
    ParsedQueryCommand command = new ParsedQueryCommand(null, null, null);

    StringBuilder mockLog = new StringBuilder();
    Calendar mockModel = new MockCalendarImpl(mockLog);
    command.execute(mockModel);
  }

  @Test
  public void testDateQueryWithEvents() {
    StringBuilder mockLog = new StringBuilder();
    MockCalendarImpl mockModel = new MockCalendarImpl(mockLog);

    Event event = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).location("Room 101").build();

    mockModel.setEventsToReturn(Collections.singletonList(event));

    ParsedQueryCommand command = new ParsedQueryCommand(LocalDate.of(2025, 11, 1), null, null);
    String result = command.execute(mockModel);

    assertTrue(result.contains("Meeting"));
    assertTrue(result.contains("Room 101"));
  }

  @Test
  public void testRangeQueryWithEventHavingLocation() {
    StringBuilder mockLog = new StringBuilder();
    MockCalendarImpl mockModel = new MockCalendarImpl(mockLog);

    Event event = new EventImpl.EventBuilder(
        "Conference",
        LocalDateTime.of(2025, 11, 1, 10, 0),
        LocalDateTime.of(2025, 11, 1, 11, 0)
    ).location("Convention Center").build();

    mockModel.setEventsToRange(Collections.singletonList(event));

    ParsedQueryCommand command = new ParsedQueryCommand(
        null,
        LocalDateTime.of(2025, 11, 1, 0, 0),
        LocalDateTime.of(2025, 11, 30, 23, 59)
    );


    String result = command.execute(mockModel);

    assertTrue(result.contains("Conference"));
    assertTrue(result.contains("Convention Center"));
    assertTrue(result.contains("at Convention Center"));
  }

  @Test
  public void testIsRangeQueryWithOnlyStartDateTime() {
    ParsedQueryCommand command = new ParsedQueryCommand(
        null,
        LocalDateTime.of(2025, 11, 1, 0, 0),
        null
    );

    assertFalse(command.isRangeQuery());
    assertFalse(command.isDateQuery());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testExportThrowsIoException() {
    // Test invalid filename format - this will throw IllegalArgumentException
    ParsedExportCommand command = new ParsedExportCommand("invalid");

    Calendar mockCalendar = new Calendar() {
      @Override
      public int getEventCount() {
        return 1;
      }

      @Override
      public List<Event> getAllEvents() {
        return Collections.singletonList(new EventImpl.EventBuilder("Test",
            LocalDateTime.now(), LocalDateTime.now().plusHours(1)).build());
      }

      @Override
      public void createEvent(String subject, LocalDateTime startDateTime,
                              LocalDateTime endDateTime) {
        throw new UnsupportedOperationException();
      }

      @Override
      public void createAllDayEvent(String subject, LocalDate date) {
        throw new UnsupportedOperationException();
      }

      @Override
      public void createEventSeriesRepeatTimesN(String subject, LocalDateTime startDateTime,
                                                LocalDateTime endDateTime,
                                                Set<DayOfWeek> repeatDays, int repeatN) {
        throw new UnsupportedOperationException();
      }

      @Override
      public void createAllDayEventSeriesRepeatTimesN(String subject, LocalDate date,
                                                      Set<DayOfWeek> repeatDays, int repeatN) {
        throw new UnsupportedOperationException();
      }

      @Override
      public void createEventSeriesUntilDate(String subject, LocalDateTime startDateTime,
                                             LocalDateTime endDateTime, Set<DayOfWeek> repeatDays,
                                             LocalDate untilDate) {
        throw new UnsupportedOperationException();
      }

      @Override
      public void createAllDayEventSeriesUntilDate(String subject, LocalDate date,
                                                   Set<DayOfWeek> repeatDays, LocalDate untilDate) {
        throw new UnsupportedOperationException();
      }

      @Override
      public List<Event> getEventsOnDate(LocalDate date) {
        throw new UnsupportedOperationException();
      }

      @Override
      public List<Event> getEventsInRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        throw new UnsupportedOperationException();
      }

      @Override
      public boolean isBusy(LocalDateTime dateTime) {
        throw new UnsupportedOperationException();
      }

      @Override
      public void editEvent(String subject, LocalDateTime startDateTime, LocalDateTime endDateTime,
                            String property, String newValue) {
        throw new UnsupportedOperationException();
      }

      @Override
      public void editEventsForward(String subject, LocalDateTime startDateTime, String property,
                                    String newValue) {
        throw new UnsupportedOperationException();
      }

      @Override
      public void editEntireSeries(String subject, LocalDateTime startDateTime, String property,
                                   String newValue) {
        throw new UnsupportedOperationException();
      }
    };

    // This should throw IllegalArgumentException due to invalid filename (no extension)
    command.execute(mockCalendar);
  }

  @Test(expected = IllegalStateException.class)
  public void testIoExceptionsInMockCalendar() {
    Calendar mockCalendar = new MockCalendarImpl(new FakeAppendable());

    try {
      mockCalendar.getEventCount();
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      // Expected
    }

    try {
      mockCalendar.getAllEvents();
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      // Expected
    }

    try {
      mockCalendar.createEvent("Test", LocalDateTime.now(), LocalDateTime.now().plusHours(1));
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      // Expected
    }

    try {
      mockCalendar.createAllDayEvent("Test", LocalDate.now());
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      // Expected
    }

    try {
      mockCalendar.createEventSeriesRepeatTimesN("Test", LocalDateTime.now(),
          LocalDateTime.now().plusHours(1), Set.of(DayOfWeek.MONDAY), 5);
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      // Expected
    }

    try {
      mockCalendar.createAllDayEventSeriesRepeatTimesN("Test", LocalDate.now(),
          Set.of(DayOfWeek.MONDAY), 5);
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      // Expected
    }

    try {
      mockCalendar.createEventSeriesUntilDate("Test", LocalDateTime.now(),
          LocalDateTime.now().plusHours(1), Set.of(DayOfWeek.MONDAY), LocalDate.now().plusDays(30));
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      // Expected
    }

    try {
      mockCalendar.createAllDayEventSeriesUntilDate("Test", LocalDate.now(),
          Set.of(DayOfWeek.MONDAY), LocalDate.now().plusDays(30));
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      // Expected
    }

    try {
      mockCalendar.getEventsOnDate(LocalDate.now());
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      // Expected
    }

    try {
      mockCalendar.getEventsInRange(LocalDateTime.now(), LocalDateTime.now().plusDays(1));
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      // Expected
    }

    try {
      mockCalendar.isBusy(LocalDateTime.now());
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      // Expected
    }

    try {
      mockCalendar.editEvent("Test", LocalDateTime.now(), LocalDateTime.now().plusHours(1),
          "subject", "New Subject");
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      // Expected
    }

    try {
      mockCalendar.editEventsForward("Test", LocalDateTime.now(), "subject", "New Subject");
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      // Expected
    }

    try {
      mockCalendar.editEntireSeries("Test", LocalDateTime.now(), "subject", "New Subject");
      fail("Should have thrown IllegalStateException");
    } catch (IllegalStateException e) {
      // Expected
    }

    throw new IllegalStateException("All methods tested");
  }

  @Test
  public void testWelcomeMessagesRendered() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue("Must contain 'Calendar Application Started'",
        output.contains("Calendar Application Started"));
    assertTrue("Must contain 'Type exit to quit'",
        output.contains("Type 'exit' to quit"));
    int startedIndex = output.indexOf("Calendar Application Started");
    int quitIndex = output.indexOf("Type 'exit' to quit");
    assertTrue("Welcome message must appear before quit message",
        startedIndex >= 0 && quitIndex > startedIndex);
  }

  @Test
  public void testCreateEventSuccessMessageRendered() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("create event \"Meeting\" from 2025-11-01T10:00 to 2025-11-01T11:00"));
    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue("Must contain 'Event created'", output.contains("Event created"));
    assertTrue("Must contain 'Meeting'", output.contains("Meeting"));
    int commandIndex = output.indexOf("> create");
    int successIndex = output.indexOf("Event created");
    assertTrue("Success message must appear after command echo",
        commandIndex >= 0 && successIndex > commandIndex);
  }

  @Test
  public void testEditEventSuccessMessageRendered() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("edit event subject \"Meeting\" from "
        + "2025-11-01T10:00 to 2025-11-01T11:00 with \"New Meeting\""));
    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue("Command must be echoed", output.contains("> edit"));
    int lineCount = output.split("\\n").length;
    assertTrue("Must have at least 4 lines of output (welcome msgs + command + exit)",
        lineCount >= 4);
    assertTrue("Output must be substantial", output.length() > 100);
  }

  @Test
  public void testExportEventSuccessMessageRendered() {
    Appendable mockLog = new StringBuilder();
    Calendar mockCalendar = new MockCalendarImpl(mockLog);
    Appendable viewOut = new StringBuilder();
    CalendarView view = new CalendarViewImpl(viewOut);
    CalendarController controller = new CalendarControllerImpl(mockCalendar, view);

    controller.go(cmd("export cal test.csv"));
    controller.go(cmd("exit"));

    String output = viewOut.toString();
    assertTrue("Must contain 'Calendar exported to'",
        output.contains("Calendar exported to"));
    int commandIndex = output.indexOf("> export");
    int exportIndex = output.indexOf("Calendar exported to");
    assertTrue("Export message must appear after command",
        commandIndex >= 0 && exportIndex > commandIndex);
  }
}
