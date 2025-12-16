package dto;

import controller.command.CalendarManagementCommand;
import model.Calendar;
import model.CalendarManager;
import model.TimezoneCalendar;

/**
 * Represents a parsed use calendar command with extracted parameters.
 * Implements CalendarManagementCommand to encapsulate execution logic.
 * Note: This command provides access to the TimezoneCalendar object
 * for the dispatcher to switch the active model. The TimezoneCalendar
 * can be used as a Calendar (backward compatible) since it extends it.
 */
public final class ParsedUseCalendarCommand implements CalendarManagementCommand {
  private final String calendarName;
  private TimezoneCalendar calendarModel;

  /**
   * Creates a parsed use calendar command.
   *
   * @param calendarName the name of the calendar to switch to
   */
  public ParsedUseCalendarCommand(String calendarName) {
    this.calendarName = calendarName;
  }

  public String getCalendarName() {
    return calendarName;
  }

  /**
   * Gets the calendar model after execution.
   * Returns TimezoneCalendar but can be assigned to Calendar variable.
   * This allows the dispatcher to switch the active model.
   *
   * @return the TimezoneCalendar object (which is also a Calendar)
   */
  public Calendar getCalendarModel() {
    return calendarModel;
  }

  /**
   * Executes the use calendar command on the manager.
   * Retrieves the calendar and caches it for later access.
   *
   * @param manager the calendar manager to operate on
   * @return success message with calendar name and timezone
   * @throws IllegalArgumentException if calendar doesn't exist
   */
  @Override
  public String execute(CalendarManager manager) {
    this.calendarModel = manager.useCalendar(calendarName);
    return "Now using calendar: " + calendarModel.getName()
        + " (timezone: " + calendarModel.getZoneId() + ")\n\n";
  }
}
