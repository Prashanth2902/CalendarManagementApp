package util;

import dto.ParsedCopyEventCommand;
import dto.ParsedCopyEventsBetweenCommand;
import dto.ParsedCopyEventsOnCommand;
import dto.ParsedCreateCalendarCommand;
import dto.ParsedCreateEventCommand;
import dto.ParsedEditCalendarCommand;
import dto.ParsedEditEventCommand;
import dto.ParsedEditEventsCommand;
import dto.ParsedEditSeriesCommand;
import dto.ParsedExportCommand;
import dto.ParsedQueryCommand;
import dto.ParsedShowCommand;
import dto.ParsedUseCalendarCommand;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Static utility class for parsing calendar commands using regex patterns.
 * Handles CREATE, EDIT, QUERY, SHOW, EXPORT, and calendar management commands.
 * All methods are static - no instantiation required.
 */
public final class CommandParser {

  private CommandParser() {
  }

  private static final Pattern SINGLE_FROM_TO = Pattern.compile(
      "create event (\"([^\"]+)\"|(\\S+)) from (\\S+) to (\\S+)$");

  private static final Pattern SERIES_FROM_TO_REPEAT_N = Pattern.compile(
      "create event (\"([^\"]+)\"|(\\S+)) from (\\S+) to (\\S+) "
          + "repeats (\\S+) for (\\d+) times$");

  private static final Pattern SERIES_FROM_TO_UNTIL = Pattern.compile(
      "create event (\"([^\"]+)\"|(\\S+)) from (\\S+) to (\\S+) "
          + "repeats (\\S+) until (\\S+)$");

  private static final Pattern SINGLE_ON = Pattern.compile(
      "create event (\"([^\"]+)\"|(\\S+)) on (\\S+)$");

  private static final Pattern SERIES_ON_REPEAT_N = Pattern.compile(
      "create event (\"([^\"]+)\"|(\\S+)) on (\\S+) repeats (\\S+) "
          + "for (\\d+) times$");

  private static final Pattern SERIES_ON_UNTIL = Pattern.compile(
      "create event (\"([^\"]+)\"|(\\S+)) on (\\S+) repeats (\\S+) "
          + "until (\\S+)$");

  private static final Pattern EDIT_EVENT = Pattern.compile(
      "edit event (\\S+) (\"([^\"]+)\"|(\\S+)) from (\\S+) to (\\S+) "
          + "with (.+)$");

  private static final Pattern EDIT_EVENTS = Pattern.compile(
      "edit events (\\S+) (\"([^\"]+)\"|(\\S+)) from (\\S+) with (.+)$");

  private static final Pattern EDIT_SERIES = Pattern.compile(
      "edit series (\\S+) (\"([^\"]+)\"|(\\S+)) from (\\S+) with (.+)$");

  private static final Pattern PRINT_EVENTS_ON_DATE = Pattern.compile(
      "print events on (\\S+)$");

  private static final Pattern PRINT_EVENTS_IN_RANGE = Pattern.compile(
      "print events from (\\S+) to (\\S+)$");

  private static final Pattern SHOW_STATUS = Pattern.compile(
      "show status on (\\S+)$");

  private static final Pattern EXPORT_CAL = Pattern.compile(
      "export cal (\\S+\\.(csv|ics|ical))$");

  private static final Pattern CREATE_CALENDAR = Pattern.compile(
      "create calendar --name (\\S+) --timezone (\\S+)$");

  private static final Pattern EDIT_CALENDAR = Pattern.compile(
      "edit calendar --name (\\S+) --property (\\S+) (.+)$");

  private static final Pattern USE_CALENDAR = Pattern.compile(
      "use calendar --name (\\S+)$");

  private static final Pattern COPY_EVENT = Pattern.compile(
      "copy event (\"([^\"]+)\"|(\\S+)) on (\\S+) --target (\\S+) to (\\S+)$");

  private static final Pattern COPY_EVENTS_ON = Pattern.compile(
      "copy events on (\\S+) --target (\\S+) to (\\S+)$");

  private static final Pattern COPY_EVENTS_BETWEEN = Pattern.compile(
      "copy events between (\\S+) and (\\S+) --target (\\S+) to (\\S+)$");


  private static final CreateEventPatternHandler[] CREATE_EVENT_PATTERNS = {
      new CreateEventPatternHandler(SERIES_FROM_TO_REPEAT_N,
          CommandParser::parseSeriesFromToRepeatN),
      new CreateEventPatternHandler(SERIES_FROM_TO_UNTIL,
          CommandParser::parseSeriesFromToUntil),
      new CreateEventPatternHandler(SINGLE_FROM_TO,
          CommandParser::parseSingleFromTo),
      new CreateEventPatternHandler(SERIES_ON_REPEAT_N,
          CommandParser::parseSeriesOnRepeatN),
      new CreateEventPatternHandler(SERIES_ON_UNTIL,
          CommandParser::parseSeriesOnUntil),
      new CreateEventPatternHandler(SINGLE_ON,
          CommandParser::parseSingleOn)
  };

  private static final EditEventPatternHandler[] EDIT_EVENT_PATTERNS = {
      new EditEventPatternHandler(EDIT_EVENT, CommandParser::parseEditEvent)
  };

  private static final EditEventsPatternHandler[] EDIT_EVENTS_PATTERNS = {
      new EditEventsPatternHandler(EDIT_EVENTS, CommandParser::parseEditEvents)
  };

  private static final EditSeriesPatternHandler[] EDIT_SERIES_PATTERNS = {
      new EditSeriesPatternHandler(EDIT_SERIES, CommandParser::parseEditSeries)
  };

  private static final QueryPatternHandler[] QUERY_PATTERNS = {
      new QueryPatternHandler(PRINT_EVENTS_ON_DATE,
          CommandParser::parsePrintEventsOnDate),
      new QueryPatternHandler(PRINT_EVENTS_IN_RANGE,
          CommandParser::parsePrintEventsInRange)
  };

  private static final ShowPatternHandler[] SHOW_PATTERNS = {
      new ShowPatternHandler(SHOW_STATUS, CommandParser::parseShowStatus)
  };

  private static final ExportPatternHandler[] EXPORT_PATTERNS = {
      new ExportPatternHandler(EXPORT_CAL, CommandParser::parseExportCal)
  };

  private static final CreateCalendarPatternHandler[] CREATE_CALENDAR_PATTERNS = {
      new CreateCalendarPatternHandler(CREATE_CALENDAR, CommandParser::parseCreateCalendar)
  };

  private static final EditCalendarPatternHandler[] EDIT_CALENDAR_PATTERNS = {
      new EditCalendarPatternHandler(EDIT_CALENDAR, CommandParser::parseEditCalendar)
  };

  private static final UseCalendarPatternHandler[] USE_CALENDAR_PATTERNS = {
      new UseCalendarPatternHandler(USE_CALENDAR, CommandParser::parseUseCalendar)
  };

  /**
   * Parses a create event command.
   *
   * @param command the full command string
   * @return ParsedCreateEventCommand with extracted values
   * @throws IllegalArgumentException if command format is invalid
   */
  public static ParsedCreateEventCommand parseCreateCommand(String command) {
    if (command == null || command.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be null or empty");
    }

    for (CreateEventPatternHandler handler : CREATE_EVENT_PATTERNS) {
      Matcher matcher = handler.pattern.matcher(command);
      if (matcher.matches()) {
        return handler.parser.apply(matcher);
      }
    }

    throw new IllegalArgumentException("Invalid create event command format");
  }

  /**
   * Parses an "edit event" command (single event with both start and end).
   *
   * @param command the full command string
   * @return ParsedEditEventCommand with extracted values
   * @throws IllegalArgumentException if command format is invalid
   */
  public static ParsedEditEventCommand parseEditEventCommand(String command) {
    if (command == null || command.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be null or empty");
    }

    for (EditEventPatternHandler handler : EDIT_EVENT_PATTERNS) {
      Matcher matcher = handler.pattern.matcher(command);
      if (matcher.matches()) {
        return handler.parser.apply(matcher);
      }
    }

    throw new IllegalArgumentException("Invalid edit event command format");
  }

  /**
   * Parses an "edit events" command (forward edit with only start time).
   *
   * @param command the full command string
   * @return ParsedEditEventsCommand with extracted values
   * @throws IllegalArgumentException if command format is invalid
   */
  public static ParsedEditEventsCommand parseEditEventsCommand(String command) {
    if (command == null || command.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be null or empty");
    }

    for (EditEventsPatternHandler handler : EDIT_EVENTS_PATTERNS) {
      Matcher matcher = handler.pattern.matcher(command);
      if (matcher.matches()) {
        return handler.parser.apply(matcher);
      }
    }

    throw new IllegalArgumentException("Invalid edit events command format");
  }

  /**
   * Parses an "edit series" command (entire series edit with only start time).
   *
   * @param command the full command string
   * @return ParsedEditSeriesCommand with extracted values
   * @throws IllegalArgumentException if command format is invalid
   */
  public static ParsedEditSeriesCommand parseEditSeriesCommand(String command) {
    if (command == null || command.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be null or empty");
    }

    for (EditSeriesPatternHandler handler : EDIT_SERIES_PATTERNS) {
      Matcher matcher = handler.pattern.matcher(command);
      if (matcher.matches()) {
        return handler.parser.apply(matcher);
      }
    }

    throw new IllegalArgumentException("Invalid edit series command format");
  }

  /**
   * Parses a print events query command.
   *
   * @param command the full command string
   * @return ParsedQueryCommand with extracted values
   * @throws IllegalArgumentException if command format is invalid
   */
  public static ParsedQueryCommand parseQueryCommand(String command) {
    if (command == null || command.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be null or empty");
    }

    for (QueryPatternHandler handler : QUERY_PATTERNS) {
      Matcher matcher = handler.pattern.matcher(command);
      if (matcher.matches()) {
        return handler.parser.apply(matcher);
      }
    }

    throw new IllegalArgumentException("Invalid query command format");
  }

  /**
   * Parses a show status command.
   *
   * @param command the full command string
   * @return ParsedShowCommand with extracted values
   * @throws IllegalArgumentException if command format is invalid
   */
  public static ParsedShowCommand parseShowCommand(String command) {
    if (command == null || command.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be null or empty");
    }

    for (ShowPatternHandler handler : SHOW_PATTERNS) {
      Matcher matcher = handler.pattern.matcher(command);
      if (matcher.matches()) {
        return handler.parser.apply(matcher);
      }
    }

    throw new IllegalArgumentException("Invalid show command format");
  }

  /**
   * Parses an export command.
   *
   * @param command the full command string
   * @return ParsedExportCommand with extracted filename
   * @throws IllegalArgumentException if command format is invalid
   */
  public static ParsedExportCommand parseExportCommand(String command) {
    if (command == null || command.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be null or empty");
    }

    for (ExportPatternHandler handler : EXPORT_PATTERNS) {
      Matcher matcher = handler.pattern.matcher(command);
      if (matcher.matches()) {
        return handler.parser.apply(matcher);
      }
    }

    throw new IllegalArgumentException("Invalid export command format");
  }

  /**
   * Parses a create calendar command using regex pattern matching.
   * Format: create calendar --name &lt;calName&gt; --timezone &lt;timezone&gt;
   *
   * @param command the full command string
   * @return ParsedCreateCalendarCommand with extracted values
   * @throws IllegalArgumentException if command format is invalid
   */
  public static ParsedCreateCalendarCommand parseCreateCalendarCommand(String command) {
    if (command == null || command.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be null or empty");
    }

    for (CreateCalendarPatternHandler handler : CREATE_CALENDAR_PATTERNS) {
      Matcher matcher = handler.pattern.matcher(command);
      if (matcher.matches()) {
        return handler.parser.apply(matcher);
      }
    }

    throw new IllegalArgumentException("Invalid create calendar command format. "
        + "Expected: create calendar --name <n> --timezone <timezone>");
  }

  /**
   * Parses an edit calendar command using regex pattern matching.
   * Format: edit calendar --name &lt;name&gt; --property &lt;property&gt; &lt;value&gt;
   *
   * @param command the full command string
   * @return ParsedEditCalendarCommand with extracted values
   * @throws IllegalArgumentException if command format is invalid
   */
  public static ParsedEditCalendarCommand parseEditCalendarCommand(String command) {
    if (command == null || command.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be null or empty");
    }

    for (EditCalendarPatternHandler handler : EDIT_CALENDAR_PATTERNS) {
      Matcher matcher = handler.pattern.matcher(command);
      if (matcher.matches()) {
        return handler.parser.apply(matcher);
      }
    }

    throw new IllegalArgumentException("Invalid edit calendar command format. "
        + "Expected: edit calendar --name <n> --property <property> <value>");
  }

  /**
   * Parses a use calendar command using regex pattern matching.
   * Format: use calendar --name &lt;name&gt;
   *
   * @param command the full command string
   * @return ParsedUseCalendarCommand with extracted values
   * @throws IllegalArgumentException if command format is invalid
   */
  public static ParsedUseCalendarCommand parseUseCalendarCommand(String command) {
    if (command == null || command.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be null or empty");
    }

    for (UseCalendarPatternHandler handler : USE_CALENDAR_PATTERNS) {
      Matcher matcher = handler.pattern.matcher(command);
      if (matcher.matches()) {
        return handler.parser.apply(matcher);
      }
    }

    throw new IllegalArgumentException("Invalid use calendar command format. "
        + "Expected: use calendar --name <n>");
  }

  /**
   * Parses a copy event command.
   * Format: copy event &lt;subject&gt; on &lt;datetime&gt; --target &lt;cal&gt; to &lt;datetime&gt;
   *
   * @param command the full command string
   * @return ParsedCopyEventCommand with extracted values
   * @throws IllegalArgumentException if command format is invalid
   */
  public static ParsedCopyEventCommand parseCopyEventCommand(String command) {
    if (command == null || command.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be null or empty");
    }

    Matcher matcher = COPY_EVENT.matcher(command);
    if (matcher.matches()) {
      String subject = extractSubject(matcher, 2, 3);
      LocalDateTime sourceDateTime = parseDateTime(matcher.group(4));
      String targetCalendar = matcher.group(5);
      LocalDateTime targetDateTime = parseDateTime(matcher.group(6));
      return new ParsedCopyEventCommand(subject, sourceDateTime,
          targetCalendar, targetDateTime);
    }

    throw new IllegalArgumentException("Invalid copy event command format");
  }

  /**
   * Parses a copy events on date command.
   * Format: copy events on &lt;date&gt; --target &lt;cal&gt; to &lt;date&gt;
   *
   * @param command the full command string
   * @return ParsedCopyEventsOnCommand with extracted values
   * @throws IllegalArgumentException if command format is invalid
   */
  public static ParsedCopyEventsOnCommand parseCopyEventsOnCommand(String command) {
    if (command == null || command.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be null or empty");
    }

    Matcher matcher = COPY_EVENTS_ON.matcher(command);
    if (matcher.matches()) {
      LocalDate sourceDate = parseDate(matcher.group(1));
      String targetCalendar = matcher.group(2);
      LocalDate targetDate = parseDate(matcher.group(3));
      return new ParsedCopyEventsOnCommand(sourceDate, targetCalendar, targetDate);
    }

    throw new IllegalArgumentException("Invalid copy events on command format");
  }

  /**
   * Parses a copy events between dates command.
   * Format: copy events between &lt;date&gt; and &lt;date&gt; --target &lt;cal&gt; to &lt;date&gt;
   *
   * @param command the full command string
   * @return ParsedCopyEventsBetweenCommand with extracted values
   * @throws IllegalArgumentException if command format is invalid
   */
  public static ParsedCopyEventsBetweenCommand parseCopyEventsBetweenCommand(String command) {
    if (command == null || command.trim().isEmpty()) {
      throw new IllegalArgumentException("Command cannot be null or empty");
    }

    Matcher matcher = COPY_EVENTS_BETWEEN.matcher(command);
    if (matcher.matches()) {
      LocalDate sourceStartDate = parseDate(matcher.group(1));
      LocalDate sourceEndDate = parseDate(matcher.group(2));
      String targetCalendar = matcher.group(3);
      LocalDate targetStartDate = parseDate(matcher.group(4));
      return new ParsedCopyEventsBetweenCommand(sourceStartDate, sourceEndDate,
          targetCalendar, targetStartDate);
    }

    throw new IllegalArgumentException("Invalid copy events between command format");
  }

  private static ParsedCreateEventCommand parseSingleFromTo(Matcher matcher) {
    String subject = extractSubject(matcher, 2, 3);
    LocalDateTime start = parseDateTime(matcher.group(4));
    LocalDateTime end = parseDateTime(matcher.group(5));

    return new ParsedCreateEventCommand.Builder(subject, start, end)
        .build();
  }

  private static ParsedCreateEventCommand parseSeriesFromToRepeatN(Matcher matcher) {
    String subject = extractSubject(matcher, 2, 3);
    LocalDateTime start = parseDateTime(matcher.group(4));
    LocalDateTime end = parseDateTime(matcher.group(5));
    Set<DayOfWeek> weekdays = parseWeekdays(matcher.group(6));
    int count = Integer.parseInt(matcher.group(7));

    return new ParsedCreateEventCommand.Builder(subject, start, end)
        .weekdays(weekdays)
        .repeatCount(count)
        .build();
  }

  private static ParsedCreateEventCommand parseSeriesFromToUntil(Matcher matcher) {
    String subject = extractSubject(matcher, 2, 3);
    LocalDateTime start = parseDateTime(matcher.group(4));
    LocalDateTime end = parseDateTime(matcher.group(5));
    Set<DayOfWeek> weekdays = parseWeekdays(matcher.group(6));
    LocalDate until = parseDate(matcher.group(7));

    return new ParsedCreateEventCommand.Builder(subject, start, end)
        .weekdays(weekdays)
        .untilDate(until)
        .build();
  }

  private static ParsedCreateEventCommand parseSingleOn(Matcher matcher) {
    String subject = extractSubject(matcher, 2, 3);
    LocalDate date = parseDate(matcher.group(4));

    return new ParsedCreateEventCommand.Builder(subject, date.atTime(8, 0), date.atTime(17, 0))
        .isAllDay(true)
        .build();
  }

  private static ParsedCreateEventCommand parseSeriesOnRepeatN(Matcher matcher) {
    String subject = extractSubject(matcher, 2, 3);
    LocalDate date = parseDate(matcher.group(4));
    Set<DayOfWeek> weekdays = parseWeekdays(matcher.group(5));
    int count = Integer.parseInt(matcher.group(6));

    return new ParsedCreateEventCommand.Builder(subject, date.atTime(8, 0), date.atTime(17, 0))
        .weekdays(weekdays)
        .repeatCount(count)
        .isAllDay(true)
        .build();
  }

  private static ParsedCreateEventCommand parseSeriesOnUntil(Matcher matcher) {
    String subject = extractSubject(matcher, 2, 3);
    LocalDate date = parseDate(matcher.group(4));
    Set<DayOfWeek> weekdays = parseWeekdays(matcher.group(5));
    LocalDate until = parseDate(matcher.group(6));

    return new ParsedCreateEventCommand.Builder(subject, date.atTime(8, 0), date.atTime(17, 0))
        .weekdays(weekdays)
        .untilDate(until)
        .isAllDay(true)
        .build();
  }

  private static ParsedEditEventCommand parseEditEvent(Matcher matcher) {
    String property = matcher.group(1);
    String subject = extractSubject(matcher, 3, 4);
    LocalDateTime start = parseDateTime(matcher.group(5));
    LocalDateTime end = parseDateTime(matcher.group(6));
    String newValue = matcher.group(7).trim();

    return new ParsedEditEventCommand(property, subject, start, end, newValue);
  }

  private static ParsedEditEventsCommand parseEditEvents(Matcher matcher) {
    String property = matcher.group(1);
    String subject = extractSubject(matcher, 3, 4);
    LocalDateTime start = parseDateTime(matcher.group(5));
    String newValue = matcher.group(6).trim();

    return new ParsedEditEventsCommand(property, subject, start, newValue);
  }

  private static ParsedEditSeriesCommand parseEditSeries(Matcher matcher) {
    String property = matcher.group(1);
    String subject = extractSubject(matcher, 3, 4);
    LocalDateTime start = parseDateTime(matcher.group(5));
    String newValue = matcher.group(6).trim();

    return new ParsedEditSeriesCommand(property, subject, start, newValue);
  }

  private static ParsedQueryCommand parsePrintEventsOnDate(Matcher matcher) {
    LocalDate date = parseDate(matcher.group(1));
    return new ParsedQueryCommand(date, null, null);
  }

  private static ParsedQueryCommand parsePrintEventsInRange(Matcher matcher) {
    LocalDateTime start = parseDateTime(matcher.group(1));
    LocalDateTime end = parseDateTime(matcher.group(2));
    return new ParsedQueryCommand(null, start, end);
  }

  private static ParsedShowCommand parseShowStatus(Matcher matcher) {
    LocalDateTime dateTime = parseDateTime(matcher.group(1));
    return new ParsedShowCommand(dateTime);
  }

  private static ParsedExportCommand parseExportCal(Matcher matcher) {
    String filename = matcher.group(1);
    return new ParsedExportCommand(filename);
  }

  private static ParsedCreateCalendarCommand parseCreateCalendar(Matcher matcher) {
    String name = matcher.group(1);
    String timezone = matcher.group(2);
    return new ParsedCreateCalendarCommand(name, timezone);
  }

  private static ParsedEditCalendarCommand parseEditCalendar(Matcher matcher) {
    String calendarName = matcher.group(1);
    String property = matcher.group(2);
    String newValue = matcher.group(3).trim();
    return new ParsedEditCalendarCommand(calendarName, property, newValue);
  }

  private static ParsedUseCalendarCommand parseUseCalendar(Matcher matcher) {
    String calendarName = matcher.group(1);
    return new ParsedUseCalendarCommand(calendarName);
  }

  private static String extractSubject(Matcher matcher, int quotedGroup,
                                       int unquotedGroup) {
    String quotedSubject = matcher.group(quotedGroup);
    String unquotedSubject = matcher.group(unquotedGroup);
    return quotedSubject != null ? quotedSubject : unquotedSubject;
  }

  private static LocalDateTime parseDateTime(String dateTimeString) {
    try {
      return LocalDateTime.parse(dateTimeString);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException("Invalid datetime format: '"
          + dateTimeString + "'. Expected: YYYY-MM-DDThh:mm");
    }
  }

  private static LocalDate parseDate(String dateString) {
    try {
      return LocalDate.parse(dateString);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException("Invalid date format: '"
          + dateString + "'. Expected: YYYY-MM-DD");
    }
  }

  private static Set<DayOfWeek> parseWeekdays(String weekdayString) {
    Set<DayOfWeek> days = new HashSet<>();

    for (char c : weekdayString.toUpperCase().toCharArray()) {
      switch (c) {
        case 'M':
          days.add(DayOfWeek.MONDAY);
          break;
        case 'T':
          days.add(DayOfWeek.TUESDAY);
          break;
        case 'W':
          days.add(DayOfWeek.WEDNESDAY);
          break;
        case 'R':
          days.add(DayOfWeek.THURSDAY);
          break;
        case 'F':
          days.add(DayOfWeek.FRIDAY);
          break;
        case 'S':
          days.add(DayOfWeek.SATURDAY);
          break;
        case 'U':
          days.add(DayOfWeek.SUNDAY);
          break;
        default:
          throw new IllegalArgumentException("Invalid weekday code: " + c
              + ". Valid: M T W R F S U");
      }
    }
    return days;
  }

  /**
   * Pairs a create event pattern with its parsing function.
   */
  private static class CreateEventPatternHandler {
    final Pattern pattern;
    final Function<Matcher, ParsedCreateEventCommand> parser;

    CreateEventPatternHandler(Pattern pattern,
                              Function<Matcher, ParsedCreateEventCommand> parser) {
      this.pattern = pattern;
      this.parser = parser;
    }
  }

  /**
   * Pairs an edit event pattern with its parsing function.
   */
  private static class EditEventPatternHandler {
    final Pattern pattern;
    final Function<Matcher, ParsedEditEventCommand> parser;

    EditEventPatternHandler(Pattern pattern,
                            Function<Matcher, ParsedEditEventCommand> parser) {
      this.pattern = pattern;
      this.parser = parser;
    }
  }

  /**
   * Pairs an edit events pattern with its parsing function.
   */
  private static class EditEventsPatternHandler {
    final Pattern pattern;
    final Function<Matcher, ParsedEditEventsCommand> parser;

    EditEventsPatternHandler(Pattern pattern,
                             Function<Matcher, ParsedEditEventsCommand> parser) {
      this.pattern = pattern;
      this.parser = parser;
    }
  }

  /**
   * Pairs an edit series pattern with its parsing function.
   */
  private static class EditSeriesPatternHandler {
    final Pattern pattern;
    final Function<Matcher, ParsedEditSeriesCommand> parser;

    EditSeriesPatternHandler(Pattern pattern,
                             Function<Matcher, ParsedEditSeriesCommand> parser) {
      this.pattern = pattern;
      this.parser = parser;
    }
  }

  /**
   * Pairs a query pattern with its parsing function.
   */
  private static class QueryPatternHandler {
    final Pattern pattern;
    final Function<Matcher, ParsedQueryCommand> parser;

    QueryPatternHandler(Pattern pattern,
                        Function<Matcher, ParsedQueryCommand> parser) {
      this.pattern = pattern;
      this.parser = parser;
    }
  }

  /**
   * Pairs a show pattern with its parsing function.
   */
  private static class ShowPatternHandler {
    final Pattern pattern;
    final Function<Matcher, ParsedShowCommand> parser;

    ShowPatternHandler(Pattern pattern,
                       Function<Matcher, ParsedShowCommand> parser) {
      this.pattern = pattern;
      this.parser = parser;
    }
  }

  /**
   * Pairs an export pattern with its parsing function.
   */
  private static class ExportPatternHandler {
    final Pattern pattern;
    final Function<Matcher, ParsedExportCommand> parser;

    ExportPatternHandler(Pattern pattern,
                         Function<Matcher, ParsedExportCommand> parser) {
      this.pattern = pattern;
      this.parser = parser;
    }
  }

  /**
   * Pairs a creation calendar pattern with its parsing function.
   */
  private static class CreateCalendarPatternHandler {
    final Pattern pattern;
    final Function<Matcher, ParsedCreateCalendarCommand> parser;

    CreateCalendarPatternHandler(Pattern pattern,
                                 Function<Matcher, ParsedCreateCalendarCommand> parser) {
      this.pattern = pattern;
      this.parser = parser;
    }
  }

  /**
   * Pairs an edit calendar pattern with its parsing function.
   */
  private static class EditCalendarPatternHandler {
    final Pattern pattern;
    final Function<Matcher, ParsedEditCalendarCommand> parser;

    EditCalendarPatternHandler(Pattern pattern,
                               Function<Matcher, ParsedEditCalendarCommand> parser) {
      this.pattern = pattern;
      this.parser = parser;
    }
  }

  /**
   * Pairs a use calendar pattern with its parsing function.
   */
  private static class UseCalendarPatternHandler {
    final Pattern pattern;
    final Function<Matcher, ParsedUseCalendarCommand> parser;

    UseCalendarPatternHandler(Pattern pattern,
                              Function<Matcher, ParsedUseCalendarCommand> parser) {
      this.pattern = pattern;
      this.parser = parser;
    }
  }
}
