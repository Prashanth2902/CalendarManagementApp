package controller;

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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import model.Calendar;
import model.CalendarManager;
import model.CalendarManagerImpl;
import util.CommandParser;

/**
 * Responsible for routing and executing calendar commands.
 * Encapsulates all command dispatch logic and returns result messages.
 * The controller is responsible for rendering messages to the view.
 * Internally manages multiple calendars through CalendarManager,
 * but exposes only Calendar to external code for backward compatibility.
 */
public class CommandDispatcher {
  private final Map<String, Function<String, String>> commandHandlers;
  private Calendar activeModel;
  private String activeCalendarName;
  private final CalendarManager manager;

  /**
   * Creates a dispatcher with dependencies needed for command execution.
   * The initial model is registered as the "Default" calendar.
   *
   * @param initialModel the initial model that is kept for backward compatibility.
   */
  public CommandDispatcher(Calendar initialModel) {
    this.manager = new CalendarManagerImpl();
    this.commandHandlers = initializeHandlers();
    this.activeModel = initialModel;
    this.activeCalendarName = null;
  }

  /**
   * Creates a dispatcher with no initial model.
   */
  public CommandDispatcher() {
    this.manager = new CalendarManagerImpl();
    this.commandHandlers = initializeHandlers();
    this.activeModel = null;
    this.activeCalendarName = null;
  }

  /**
   * Constructor created for testing.
   *
   * @param calendarManager object that can be injected for testing.
   */
  public CommandDispatcher(CalendarManager calendarManager) {
    this.manager = calendarManager;
    this.commandHandlers = initializeHandlers();
    this.activeModel = null;
    this.activeCalendarName = null;
  }

  /**
   * Initializes all command handlers with their associated patterns.
   * Patterns are checked in order, so more specific patterns should come first.
   *
   * @return a map of command patterns to their handler functions
   */
  private Map<String, Function<String, String>> initializeHandlers() {
    Map<String, Function<String, String>> handlers = new LinkedHashMap<>();

    handlers.put("create event", this::handleCreateEvent);
    handlers.put("edit events", this::handleEditEvents);
    handlers.put("edit series", this::handleEditSeries);
    handlers.put("edit event", this::handleEditEvent);
    handlers.put("print events", this::handlePrint);
    handlers.put("show status", this::handleShow);
    handlers.put("export cal", this::handleExport);

    handlers.put("create calendar", this::handleCreateCalendar);
    handlers.put("edit calendar", this::handleEditCalendar);
    handlers.put("use calendar", this::handleUseCalendar);

    handlers.put("copy events between", this::handleCopyEventsBetween);
    handlers.put("copy events on", this::handleCopyEventsOn);
    handlers.put("copy event", this::handleCopyEvent);

    return handlers;
  }

  /**
   * Dispatches and executes the appropriate handler for the given command.
   * Uses prefix matching to find the first handler that matches the command pattern.
   *
   * @param command the command string to process
   * @return the result message from the command execution
   * @throws IllegalArgumentException if no handler matches the command
   */
  public String dispatch(String command) {
    String normalized = command.trim().toLowerCase();

    for (Map.Entry<String, Function<String, String>> entry : commandHandlers.entrySet()) {
      if (normalized.startsWith(entry.getKey())) {
        return entry.getValue().apply(command);
      }
    }

    throw new IllegalArgumentException("Unknown command: " + command);
  }

  /**
   * Handles "create event" commands.
   * Parses the command and creates a single event or event series.
   *
   * @param command the full command string
   * @return the result message
   */
  private String handleCreateEvent(String command) {
    try {
      ParsedCreateEventCommand parsed = CommandParser.parseCreateCommand(command);
      if (activeModel == null) {
        return "Calendar not selected. Please select a calendar." + "\n\n";
      } else {
        return parsed.execute(activeModel);
      }
    } catch (IllegalArgumentException | IllegalStateException e) {
      return "Error while creating event: " + e.getMessage() + "\n\n";
    }
  }

  /**
   * Handles "edit event" command (single event edit).
   * Uses command pattern with ParsedEditEventCommand.
   * This should only be called for "edit event" (not "edit events" or "edit series").
   *
   * @param command the full command string
   * @return the result message
   */
  private String handleEditEvent(String command) {
    try {
      ParsedEditEventCommand parsed = CommandParser.parseEditEventCommand(command);
      if (activeModel == null) {
        return "Calendar not selected. Please select a calendar." + "\n\n";
      } else {
        return parsed.execute(activeModel);
      }
    } catch (IllegalArgumentException | IllegalStateException e) {
      return "Error while editing event: " + e.getMessage() + "\n\n";
    }
  }

  /**
   * Handles "edit events" command (forward edit).
   * Uses command pattern with ParsedEditEventsCommand.
   *
   * @param command the full command string
   * @return the result message
   */
  private String handleEditEvents(String command) {
    try {
      ParsedEditEventsCommand parsed = CommandParser.parseEditEventsCommand(command);
      if (activeModel == null) {
        return "Calendar not selected. Please select a calendar." + "\n\n";
      } else {
        return parsed.execute(activeModel);
      }
    } catch (IllegalArgumentException | IllegalStateException e) {
      return "Error while editing events: " + e.getMessage() + "\n\n";
    }
  }

  /**
   * Handles "edit series" command (entire series edit).
   * Uses command pattern with ParsedEditSeriesCommand.
   *
   * @param command the full command string
   * @return the result message
   */
  private String handleEditSeries(String command) {
    try {
      ParsedEditSeriesCommand parsed = CommandParser.parseEditSeriesCommand(command);
      if (activeModel == null) {
        return "Calendar not selected. Please select a calendar." + "\n\n";
      } else {
        return parsed.execute(activeModel);
      }
    } catch (IllegalArgumentException | IllegalStateException e) {
      return "Error while editing series: " + e.getMessage() + "\n\n";
    }
  }

  /**
   * Handles "print events" commands.
   * Queries and displays events based on date or date range.
   *
   * @param command the full command string
   * @return the result message
   */
  private String handlePrint(String command) {
    try {
      ParsedQueryCommand parsed = CommandParser.parseQueryCommand(command);
      if (activeModel == null) {
        return "Calendar not selected. Please select a calendar." + "\n\n";
      } else {
        return parsed.execute(activeModel);
      }
    } catch (IllegalArgumentException | IllegalStateException e) {
      return "Error while printing events: " + e.getMessage() + "\n\n";
    }
  }

  /**
   * Handles "show status" commands.
   * Displays whether the user is busy or available at a specific time.
   *
   * @param command the full command string
   * @return the result message
   */
  private String handleShow(String command) {
    try {
      ParsedShowCommand parsed = CommandParser.parseShowCommand(command);
      if (activeModel == null) {
        return "Calendar not selected. Please select a calendar.";
      } else {
        return parsed.execute(activeModel);
      }
    } catch (IllegalArgumentException | IllegalStateException e) {
      return "Error while showing status: " + e.getMessage() + "\n\n";
    }
  }

  /**
   * Handles "export cal" commands.
   * Exports the calendar to a CSV file.
   *
   * @param command the full command string
   * @return the result message
   */
  private String handleExport(String command) {
    try {
      ParsedExportCommand parsed = CommandParser.parseExportCommand(command);
      if (activeModel == null) {
        return "Calendar not selected. Please select a calendar.";
      } else {
        return parsed.execute(activeModel);
      }
    } catch (IllegalArgumentException e) {
      return "Error while exporting calendar: " + e.getMessage() + "\n\n";
    }
  }

  /**
   * Handles "create calendar" commands.
   * Creates a new calendar with a unique name and timezone.
   * Format: create calendar --name &lt;calName&gt; --timezone area/location
   *
   * @param command the full command string
   * @return the result message
   */
  private String handleCreateCalendar(String command) {
    try {
      ParsedCreateCalendarCommand parsed = CommandParser.parseCreateCalendarCommand(command);
      return parsed.execute(manager);
    } catch (IllegalArgumentException e) {
      return "Error while creating calendar: " + e.getMessage() + "\n\n";
    }
  }

  /**
   * Handles "edit calendar" commands.
   * Edits calendar properties (name or timezone).
   * Format: edit calendar --name &lt;name&gt; --property &lt;property-name&gt; &lt;new-value&gt;
   *
   * @param command the full command string
   * @return the result message
   */
  private String handleEditCalendar(String command) {
    try {
      ParsedEditCalendarCommand parsed = CommandParser.parseEditCalendarCommand(command);
      return parsed.execute(manager);
    } catch (IllegalArgumentException e) {
      return "Error while editing calendar: " + e.getMessage() + "\n\n";
    }
  }

  /**
   * Handles "use calendar" commands.
   * Sets the active calendar context for subsequent operations.
   * Format: use calendar --name &lt;name-of-calendar&gt;
   *
   * @param command the full command string
   * @return the result message
   */
  private String handleUseCalendar(String command) {
    try {
      ParsedUseCalendarCommand parsed = CommandParser.parseUseCalendarCommand(command);
      String resultMessage = parsed.execute(manager);

      this.activeModel = parsed.getCalendarModel();
      this.activeCalendarName = parsed.getCalendarName();

      return resultMessage;
    } catch (IllegalArgumentException e) {
      return "Error while switching calendar: " + e.getMessage() + "\n\n";
    }
  }

  /**
   * Handles "copy event" commands.
   * Copies a single event from current calendar to target calendar.
   *
   * @param command the full command string
   * @return the result message
   */
  private String handleCopyEvent(String command) {
    try {
      ParsedCopyEventCommand parsed = CommandParser.parseCopyEventCommand(command);
      return parsed.execute(manager, activeCalendarName);
    } catch (IllegalArgumentException | IllegalStateException e) {
      return "Error while copying event: " + e.getMessage() + "\n\n";
    }
  }

  /**
   * Handles "copy events on" commands.
   * Copies all events on a specific date from current calendar to target calendar.
   *
   * @param command the full command string
   * @return the result message
   */
  private String handleCopyEventsOn(String command) {
    try {

      ParsedCopyEventsOnCommand parsed = CommandParser.parseCopyEventsOnCommand(command);
      return parsed.execute(manager, activeCalendarName);
    } catch (IllegalArgumentException | IllegalStateException e) {
      return "Error while copying events on: " + e.getMessage() + "\n\n";
    }
  }

  /**
   * Handles "copy events between" commands.
   * Copies all events in a date range from current calendar to target calendar.
   *
   * @param command the full command string
   * @return the result message
   */
  private String handleCopyEventsBetween(String command) {
    try {
      ParsedCopyEventsBetweenCommand parsed = CommandParser.parseCopyEventsBetweenCommand(command);
      return parsed.execute(manager, activeCalendarName);
    } catch (IllegalArgumentException | IllegalStateException e) {
      return "Error while copying events between: " + e.getMessage() + "\n\n";
    }
  }
}
