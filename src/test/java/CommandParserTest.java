import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import dto.ParsedCreateEventCommand;
import dto.ParsedEditEventCommand;
import dto.ParsedEditEventsCommand;
import dto.ParsedEditSeriesCommand;
import dto.ParsedExportCommand;
import dto.ParsedQueryCommand;
import dto.ParsedShowCommand;
import java.time.DayOfWeek;
import model.Calendar;
import model.testing.MockCalendarImpl;
import org.junit.Test;
import util.CommandParser;

/**
 * Comprehensive test suite for CommandParser
 * Tests all parsing methods, error handling, and edge cases.
 */
public class CommandParserTest {

  @Test
  public void testParseSingleEventFromTo() {
    ParsedCreateEventCommand result = CommandParser.parseCreateCommand(
        "create event \"Meeting\" from 2025-11-01T10:00 to 2025-11-01T11:00");

    assertNotNull(result);
    assertEquals("Meeting", result.getSubject());
    assertNotNull(result.getStartDateTime());
    assertNotNull(result.getEndDateTime());
  }

  @Test
  public void testParseSingleEventFromToUnquoted() {
    ParsedCreateEventCommand result = CommandParser.parseCreateCommand(
        "create event Meeting from 2025-11-01T10:00 to 2025-11-01T11:00");

    assertNotNull(result);
    assertEquals("Meeting", result.getSubject());
  }

  @Test
  public void testParseSeriesFromToRepeatN() {
    ParsedCreateEventCommand result = CommandParser.parseCreateCommand(
        "create event \"Gym\" from 2025-11-03T18:00 to 2025-11-03T19:00 repeats MWF for 5 times");

    assertNotNull(result);
    assertEquals("Gym", result.getSubject());
    assertEquals(Integer.valueOf(5), result.getRepeatCount());
    assertNotNull(result.getWeekdays());
    assertTrue(result.getWeekdays().contains(DayOfWeek.MONDAY));
    assertTrue(result.getWeekdays().contains(DayOfWeek.WEDNESDAY));
    assertTrue(result.getWeekdays().contains(DayOfWeek.FRIDAY));
  }

  @Test
  public void testParseSeriesFromToUntilDate() {
    ParsedCreateEventCommand result = CommandParser.parseCreateCommand(
        "create event \"Class\" from 2025-11-04T14:00 "
            + "to 2025-11-04T15:00 repeats TR until 2025-11-30");

    assertNotNull(result);
    assertEquals("Class", result.getSubject());
    assertNotNull(result.getUntilDate());
    assertTrue(result.getWeekdays().contains(DayOfWeek.TUESDAY));
    assertTrue(result.getWeekdays().contains(DayOfWeek.THURSDAY));
  }

  @Test
  public void testParseSingleEventOn() {
    ParsedCreateEventCommand result = CommandParser.parseCreateCommand(
        "create event \"Conference\" on 2025-11-01");

    assertNotNull(result);
    assertEquals("Conference", result.getSubject());
    assertTrue(result.isAllDay());
  }

  @Test
  public void testParseSeriesOnRepeatN() {
    ParsedCreateEventCommand result = CommandParser.parseCreateCommand(
        "create event \"Holiday\" on 2025-12-25 repeats MTWRF for 3 times");

    assertNotNull(result);
    assertEquals("Holiday", result.getSubject());
    assertTrue(result.isAllDay());
    assertEquals(Integer.valueOf(3), result.getRepeatCount());
  }

  @Test
  public void testParseSeriesOnUntilDate() {
    ParsedCreateEventCommand result = CommandParser.parseCreateCommand(
        "create event \"Standup\" on 2025-11-01 repeats MTWRF until 2025-11-30");

    assertNotNull(result);
    assertEquals("Standup", result.getSubject());
    assertTrue(result.isAllDay());
    assertNotNull(result.getUntilDate());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCreateCommandNull() {
    CommandParser.parseCreateCommand(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCreateCommandEmpty() {
    CommandParser.parseCreateCommand("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCreateCommandWhitespace() {
    CommandParser.parseCreateCommand("   ");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCreateCommandInvalidFormat() {
    CommandParser.parseCreateCommand("create event invalid format");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCreateCommandInvalidDateTime() {
    CommandParser.parseCreateCommand("create event \"Test\" from bad-date to 2025-11-01T11:00");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCreateCommandInvalidDate() {
    CommandParser.parseCreateCommand("create event \"Test\" on invalid-date");
  }

  @Test
  public void testParseWeekdaysAllDays() {
    ParsedCreateEventCommand result = CommandParser.parseCreateCommand(
        "create event \"Daily\" from 2025-11-01T09:00 to "
            + "2025-11-01T10:00 repeats MTWRFSU for 1 times");

    assertNotNull(result.getWeekdays());
    assertEquals(7, result.getWeekdays().size());
    assertTrue(result.getWeekdays().contains(DayOfWeek.MONDAY));
    assertTrue(result.getWeekdays().contains(DayOfWeek.TUESDAY));
    assertTrue(result.getWeekdays().contains(DayOfWeek.WEDNESDAY));
    assertTrue(result.getWeekdays().contains(DayOfWeek.THURSDAY));
    assertTrue(result.getWeekdays().contains(DayOfWeek.FRIDAY));
    assertTrue(result.getWeekdays().contains(DayOfWeek.SATURDAY));
    assertTrue(result.getWeekdays().contains(DayOfWeek.SUNDAY));
  }

  @Test
  public void testParseWeekdaysSaturday() {
    ParsedCreateEventCommand result = CommandParser.parseCreateCommand(
        "create event \"Weekend\" from 2025-11-01T09:00 to 2025-11-01T10:00 repeats S for 1 times");

    assertTrue(result.getWeekdays().contains(DayOfWeek.SATURDAY));
  }

  @Test
  public void testParseWeekdaysSunday() {
    ParsedCreateEventCommand result = CommandParser.parseCreateCommand(
        "create event \"Sunday\" from 2025-11-01T09:00 to 2025-11-01T10:00 repeats U for 1 times");

    assertTrue(result.getWeekdays().contains(DayOfWeek.SUNDAY));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseWeekdaysInvalidCode() {
    CommandParser.parseCreateCommand(
        "create event \"Bad\" from 2025-11-01T09:00 to 2025-11-01T10:00 repeats X for 1 times");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseWeekdaysEmpty() {
    CommandParser.parseCreateCommand(
        "create event \"Bad\" from 2025-11-01T09:00 to 2025-11-01T10:00 repeats  for 1 times");
  }

  @Test
  public void testParseEditEvent() {
    ParsedEditEventCommand result = CommandParser.parseEditEventCommand(
        "edit event subject \"Meeting\" from 2025-11-01T10:00 "
            + "to 2025-11-01T11:00 with \"New Meeting\"");

    assertNotNull(result);
    assertEquals("subject", result.getProperty());
    assertEquals("Meeting", result.getSubject());
    assertNotNull(result.getStartDateTime());
    assertNotNull(result.getEndDateTime());
  }

  @Test
  public void testParseEditEventUnquoted() {
    ParsedEditEventCommand result = CommandParser.parseEditEventCommand(
        "edit event location Meeting from 2025-11-01T10:00 to 2025-11-01T11:00 with Room101");

    assertNotNull(result);
    assertEquals("Meeting", result.getSubject());
  }

  @Test
  public void testParseEditEvents() {
    ParsedEditEventsCommand result = CommandParser.parseEditEventsCommand(
        "edit events location \"Gym\" from 2025-11-03T18:00 with \"New Gym\"");

    assertNotNull(result);
    assertEquals("location", result.getProperty());
    assertEquals("Gym", result.getSubject());
    assertNotNull(result.getStartDateTime());
  }

  @Test
  public void testParseEditSeries() {
    ParsedEditSeriesCommand result = CommandParser.parseEditSeriesCommand(
        "edit series description \"Class\" from 2025-11-04T14:00 with \"Updated\"");

    assertNotNull(result);
    assertEquals("description", result.getProperty());
    assertEquals("Class", result.getSubject());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseEditCommandNull() {
    CommandParser.parseEditEventCommand(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseEditCommandEmpty() {
    CommandParser.parseEditEventCommand("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseEditCommandWhitespace() {
    CommandParser.parseEditEventCommand("   ");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseEditCommandInvalidFormat() {
    CommandParser.parseEditEventCommand("edit event invalid");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseEditCommandInvalidDateTime() {
    CommandParser.parseEditEventCommand(
        "edit event subject \"Test\" from bad-date to 2025-11-01T11:00 with \"New\"");
  }

  @Test
  public void testParsePrintEventsOnDate() {
    ParsedQueryCommand result = CommandParser.parseQueryCommand(
        "print events on 2025-11-01");

    assertNotNull(result);
    assertNotNull(result.getDate());
  }

  @Test
  public void testParsePrintEventsInRange() {
    ParsedQueryCommand result = CommandParser.parseQueryCommand(
        "print events from 2025-11-01T00:00 to 2025-11-30T23:59");

    assertNotNull(result);
    assertNotNull(result.getStartDateTime());
    assertNotNull(result.getEndDateTime());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseQueryCommandNull() {
    CommandParser.parseQueryCommand(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseQueryCommandEmpty() {
    CommandParser.parseQueryCommand("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseQueryCommandWhitespace() {
    CommandParser.parseQueryCommand("   ");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseQueryCommandInvalidFormat() {
    CommandParser.parseQueryCommand("print events invalid");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseQueryCommandInvalidDate() {
    CommandParser.parseQueryCommand("print events on bad-date");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseQueryCommandInvalidDateTime() {
    CommandParser.parseQueryCommand("print events from bad-datetime to 2025-11-30T23:59");
  }

  @Test
  public void testParseShowStatus() {
    ParsedShowCommand result = CommandParser.parseShowCommand(
        "show status on 2025-11-01T14:30");

    assertNotNull(result);
    assertNotNull(result.getDateTime());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseShowCommandNull() {
    CommandParser.parseShowCommand(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseShowCommandEmpty() {
    CommandParser.parseShowCommand("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseShowCommandWhitespace() {
    CommandParser.parseShowCommand("   ");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseShowCommandInvalidFormat() {
    CommandParser.parseShowCommand("show status invalid");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseShowCommandInvalidDateTime() {
    CommandParser.parseShowCommand("show status on bad-datetime");
  }

  @Test
  public void testParseExportCommand() {
    ParsedExportCommand result = CommandParser.parseExportCommand(
        "export cal calendar.csv");

    assertNotNull(result);
    assertEquals("calendar.csv", result.getFilename());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseExportCommandNull() {
    CommandParser.parseExportCommand(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseExportCommandEmpty() {
    CommandParser.parseExportCommand("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseExportCommandWhitespace() {
    CommandParser.parseExportCommand("   ");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseExportCommandInvalidFormat() {
    CommandParser.parseExportCommand("export cal invalid");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseExportCommandNoExtension() {
    CommandParser.parseExportCommand("export cal noextension");
  }


  @Test
  public void testParseCreateCommandLowercaseWeekdays() {
    ParsedCreateEventCommand result = CommandParser.parseCreateCommand(
        "create event \"Test\" from 2025-11-01T09:00 to 2025-11-01T10:00 repeats mwf for 1 times");

    assertNotNull(result.getWeekdays());
    assertTrue(result.getWeekdays().contains(DayOfWeek.MONDAY));
    assertTrue(result.getWeekdays().contains(DayOfWeek.WEDNESDAY));
    assertTrue(result.getWeekdays().contains(DayOfWeek.FRIDAY));
  }

  @Test
  public void testParseCreateCommandMixedCaseWeekdays() {
    ParsedCreateEventCommand result = CommandParser.parseCreateCommand(
        "create event \"Test\" from 2025-11-01T09:00 to 2025-11-01T10:00 repeats MwF for 1 times");

    assertNotNull(result.getWeekdays());
    assertEquals(3, result.getWeekdays().size());
  }

  @Test
  public void testParseEditCommandWithSpacesInNewValue() {
    ParsedEditEventCommand result = CommandParser.parseEditEventCommand(
        "edit event subject \"Meeting\" from 2025-11-01T10:00 "
            + "to 2025-11-01T11:00 with \"New Meeting Title\"");

    assertEquals("\"New Meeting Title\"", result.getNewValue());
  }

  @Test
  public void testIsAllDayReturnsFalseForTimedEvent() {
    ParsedCreateEventCommand command = CommandParser.parseCreateCommand(
        "create event \"Meeting\" from 2025-11-01T10:00 to 2025-11-01T11:00");

    assertFalse(command.isAllDay());
  }

  @Test
  public void testIsAllDayReturnsTrueForAllDayEvent() {
    ParsedCreateEventCommand command = CommandParser.parseCreateCommand(
        "create event \"Conference\" on 2025-11-01");

    assertTrue(command.isAllDay());
  }

  @Test
  public void testExecuteSingleEventReturnsMessage() {
    ParsedCreateEventCommand command = CommandParser.parseCreateCommand(
        "create event \"Meeting\" from 2025-11-01T10:00 to 2025-11-01T11:00");

    StringBuilder mockLog = new StringBuilder();
    Calendar mockModel = new MockCalendarImpl(mockLog);
    String result = command.execute(mockModel);

    assertFalse(result.isEmpty());
    assertTrue(result.contains("Event created"));
    assertTrue(result.contains("Meeting"));
  }

  @Test
  public void testExecuteSingleAllDayEventReturnsMessage() {
    ParsedCreateEventCommand command = CommandParser.parseCreateCommand(
        "create event \"Conference\" on 2025-11-01");

    StringBuilder mockLog = new StringBuilder();
    Calendar mockModel = new MockCalendarImpl(mockLog);
    String result = command.execute(mockModel);

    assertFalse(result.isEmpty());
    assertTrue(result.contains("All-day event created"));
    assertTrue(result.contains("Conference"));
  }

  @Test
  public void testExecuteRepeatnReturnsMessage() {
    ParsedCreateEventCommand command = CommandParser.parseCreateCommand(
        "create event \"Gym\" from 2025-11-03T18:00 to 2025-11-03T19:00 repeats MWF for 5 times");

    StringBuilder mockLog = new StringBuilder();
    Calendar mockModel = new MockCalendarImpl(mockLog);
    String result = command.execute(mockModel);

    assertFalse(result.isEmpty());
    assertTrue(result.contains("Event series created"));
    assertTrue(result.contains("occurrences"));
    assertTrue(result.contains("5"));
  }

  @Test
  public void testExecuteRepeatUntilReturnsMessage() {
    ParsedCreateEventCommand command = CommandParser.parseCreateCommand(
        "create event \"Class\" from "
            + "2025-11-04T14:00 to 2025-11-04T15:00 repeats TR until 2025-11-30");

    StringBuilder mockLog = new StringBuilder();
    Calendar mockModel = new MockCalendarImpl(mockLog);
    String result = command.execute(mockModel);

    assertFalse(result.isEmpty());
    assertTrue(result.contains("Event series created"));
    assertTrue(result.contains("until"));
    assertTrue(result.contains("2025-11-30"));
  }

  @Test
  public void testEditEventReturnsMessage() {
    ParsedEditEventCommand command = CommandParser.parseEditEventCommand(
        "edit event subject \"Meeting\" from "
            + "2025-11-01T10:00 to 2025-11-01T11:00 with \"New Meeting\"");

    StringBuilder mockLog = new StringBuilder();
    Calendar mockModel = new MockCalendarImpl(mockLog);
    String result = command.execute(mockModel);

    assertFalse(result.isEmpty());
    assertTrue(result.contains("Event edited successfully"));
  }

  @Test
  public void testEditEventsForwardReturnsMessage() {
    ParsedEditEventsCommand command = CommandParser.parseEditEventsCommand(
        "edit events location \"Gym\" from 2025-11-03T18:00 with \"New Gym\"");

    StringBuilder mockLog = new StringBuilder();
    Calendar mockModel = new MockCalendarImpl(mockLog);
    String result = command.execute(mockModel);

    assertFalse(result.isEmpty());
    assertTrue(result.contains("Events edited successfully"));
  }

  @Test
  public void testEditEntireSeriesReturnsMessage() {
    ParsedEditSeriesCommand command = CommandParser.parseEditSeriesCommand(
        "edit series description \"Class\" from 2025-11-04T14:00 with \"Updated\"");

    StringBuilder mockLog = new StringBuilder();
    Calendar mockModel = new MockCalendarImpl(mockLog);
    String result = command.execute(mockModel);

    assertFalse(result.isEmpty());
    assertTrue(result.contains("Series edited successfully"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseEditEventsCommandNull() {
    CommandParser.parseEditEventsCommand(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseEditEventsCommandEmpty() {
    CommandParser.parseEditEventsCommand("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseEditEventsCommandWhitespace() {
    CommandParser.parseEditEventsCommand("   ");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseEditSeriesCommandNull() {
    CommandParser.parseEditSeriesCommand(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseEditSeriesCommandEmpty() {
    CommandParser.parseEditSeriesCommand("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseEditSeriesCommandWhitespace() {
    CommandParser.parseEditSeriesCommand("   ");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCreateCalendarCommandNull() {
    CommandParser.parseCreateCalendarCommand(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCreateCalendarCommandEmpty() {
    CommandParser.parseCreateCalendarCommand("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCreateCalendarCommandWhitespace() {
    CommandParser.parseCreateCalendarCommand("   ");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseEditCalendarCommandNull() {
    CommandParser.parseEditCalendarCommand(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseEditCalendarCommandEmpty() {
    CommandParser.parseEditCalendarCommand("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseEditCalendarCommandWhitespace() {
    CommandParser.parseEditCalendarCommand("   ");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseUseCalendarCommandNull() {
    CommandParser.parseUseCalendarCommand(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseUseCalendarCommandEmpty() {
    CommandParser.parseUseCalendarCommand("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseUseCalendarCommandWhitespace() {
    CommandParser.parseUseCalendarCommand("   ");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCopyEventCommandNull() {
    CommandParser.parseCopyEventCommand(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCopyEventCommandEmpty() {
    CommandParser.parseCopyEventCommand("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCopyEventCommandWhitespace() {
    CommandParser.parseCopyEventCommand("   ");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCopyEventsOnCommandNull() {
    CommandParser.parseCopyEventsOnCommand(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCopyEventsOnCommandEmpty() {
    CommandParser.parseCopyEventsOnCommand("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCopyEventsOnCommandWhitespace() {
    CommandParser.parseCopyEventsOnCommand("   ");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCopyEventsBetweenCommandNull() {
    CommandParser.parseCopyEventsBetweenCommand(null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCopyEventsBetweenCommandEmpty() {
    CommandParser.parseCopyEventsBetweenCommand("");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testParseCopyEventsBetweenCommandWhitespace() {
    CommandParser.parseCopyEventsBetweenCommand("   ");
  }

  /**
   * Test parsing valid create calendar command.
   */
  @Test
  public void testParseCreateCalendarCommandValid() {
    dto.ParsedCreateCalendarCommand result = CommandParser.parseCreateCalendarCommand(
        "create calendar --name WorkCal --timezone America/New_York");

    assertNotNull(result);
  }

  /**
   * Test parsing valid use calendar command.
   */
  @Test
  public void testParseUseCalendarCommandValid() {
    dto.ParsedUseCalendarCommand result = CommandParser.parseUseCalendarCommand(
        "use calendar --name WorkCal");

    assertNotNull(result);
    assertEquals("WorkCal", result.getCalendarName());
  }


}
