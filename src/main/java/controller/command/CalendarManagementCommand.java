package controller.command;

import model.CalendarManager;

/**
 * Interface for calendar management command operations following the Command Pattern.
 * Each command encapsulates the logic for executing a specific calendar management operation.
 * Similar to CalendarCommand but works with CalendarManager instead of Calendar.
 */
public interface CalendarManagementCommand {

  /**
   * Executes the command on the calendar manager and returns a result message.
   *
   * @param manager the calendar manager to operate on
   * @return a message describing the result of the operation
   * @throws IllegalArgumentException if the command cannot be executed
   */
  String execute(CalendarManager manager);
}
