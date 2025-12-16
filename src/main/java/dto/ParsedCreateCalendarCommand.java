package dto;

import controller.command.CalendarManagementCommand;
import model.CalendarManager;

/**
 * Represents a parsed create calendar command with extracted parameters.
 * Implements CalendarManagementCommand to encapsulate execution logic.
 */
public final class ParsedCreateCalendarCommand implements CalendarManagementCommand {
  private final String name;
  private final String timezone;

  /**
   * Creates a parsed create calendar command.
   *
   * @param name     the calendar name
   * @param timezone the timezone in IANA format
   */
  public ParsedCreateCalendarCommand(String name, String timezone) {
    this.name = name;
    this.timezone = timezone;
  }

  /**
   * Executes the create calendar command on the manager.
   *
   * @param manager the calendar manager to operate on
   * @return success message
   * @throws IllegalArgumentException if calendar creation fails
   */
  @Override
  public String execute(CalendarManager manager) {
    manager.createCalendar(name, timezone);
    return "Calendar created: " + name + " (timezone: " + timezone + ")\n";
  }
}
