package controller.command;

import model.Calendar;

/**
 * Represents an executable event command.
 * Commands encapsulate the logic for executing operations on the calendar model
 * and return a result message to be displayed by the controller.
 */
public interface EventCommand {

  /**
   * Executes this command using the provided model.
   *
   * @param model the calendar model to operate on
   * @return a message describing the result of the operation
   * @throws IllegalArgumentException if the command cannot be executed
   */
  String execute(Calendar model);
}
