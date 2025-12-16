package view;

/**
 * Interface for the view component of the calendar application.
 * Responsible for rendering messages and output to the user.
 * Follows the MVC pattern where the view handles all user-facing display logic.
 */
public interface CalendarView {

  /**
   * Renders a message to the output.
   * This is the primary method for displaying information to the user,
   * including command results, error messages, and status updates.
   *
   * @param message the message to display to the user
   */
  void renderMessage(String message);
}
