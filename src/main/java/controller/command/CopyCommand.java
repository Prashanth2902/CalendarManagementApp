package controller.command;

import model.CalendarManager;

/**
 * Interface for calendar copy command operations following the Command Pattern.
 * Each command encapsulates the logic for executing a specific copy operation
 * between calendars. Copy commands require both a CalendarManager and the source
 * calendar name to perform cross-calendar operations.
 */
public interface CopyCommand {

  /**
   * Executes the copy command using the calendar manager and source calendar name.
   *
   * @param manager            the calendar manager to operate on
   * @param sourceCalendarName the name of the source calendar
   * @return a message describing the result of the operation
   * @throws IllegalArgumentException if the command cannot be executed
   */
  String execute(CalendarManager manager, String sourceCalendarName);
}
