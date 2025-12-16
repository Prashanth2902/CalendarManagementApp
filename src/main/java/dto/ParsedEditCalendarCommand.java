package dto;

import controller.command.CalendarManagementCommand;
import model.CalendarManager;

/**
 * Represents a parsed edit calendar command with extracted parameters.
 * Implements CalendarManagementCommand to encapsulate execution logic.
 */
public final class ParsedEditCalendarCommand implements CalendarManagementCommand {
  private final String calendarName;
  private final String property;
  private final String newValue;

  /**
   * Creates a parsed edit calendar command.
   *
   * @param calendarName the name of the calendar to edit
   * @param property     the property to edit (name or timezone)
   * @param newValue     the new value for the property
   */
  public ParsedEditCalendarCommand(String calendarName, String property, String newValue) {
    this.calendarName = calendarName;
    this.property = property;
    this.newValue = newValue;
  }

  /**
   * Executes the edit calendar command on the manager.
   *
   * @param manager the calendar manager to operate on
   * @return success message
   * @throws IllegalArgumentException if calendar edit fails
   */
  @Override
  public String execute(CalendarManager manager) {
    manager.editCalendar(calendarName, property, newValue);
    return "Calendar '" + calendarName + "' updated: " + property + " = " + newValue + "\n\n";
  }
}
