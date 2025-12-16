package controller;

import java.io.InputStream;
import java.util.Scanner;
import model.Calendar;
import view.CalendarView;

/**
 * Controller implementation for the Calendar application.
 * Follows the MVC pattern and delegates command processing to CommandDispatcher.
 * Responsible for managing the view and rendering all output messages.
 */
public class CalendarControllerImpl implements CalendarController {
  private final CalendarView calendarView;
  private final CommandDispatcher commandDispatcher;

  /**
   * Constructor for CalendarControllerImpl.
   *
   * @param calendarView the calendar view
   */
  public CalendarControllerImpl(CalendarView calendarView) {
    this.calendarView = calendarView;
    this.commandDispatcher = new CommandDispatcher();
  }

  /**
   * Old constructor for CalendarControllerImpl.
   */
  public CalendarControllerImpl(Calendar calendarModel, CalendarView calendarView) {
    this.calendarView = calendarView;
    this.commandDispatcher = new CommandDispatcher(calendarModel);
  }

  @Override
  public void go(InputStream in) {
    Scanner scanner = new Scanner(in);
    calendarView.renderMessage("Calendar Application Started.\n");
    calendarView.renderMessage("Type 'exit' to quit.\n\n");

    boolean exitCalled = false;

    while (scanner.hasNextLine()) {
      String command = scanner.nextLine().trim();

      if (command.isEmpty()) {
        continue;
      }

      calendarView.renderMessage("> " + command + "\n");

      if (command.equalsIgnoreCase("exit")) {
        calendarView.renderMessage("Exiting.\n");
        exitCalled = true;
        break;
      }

      try {
        processCommand(command);
      } catch (Exception e) {
        calendarView.renderMessage("Error: " + e.getMessage() + "\n\n");
      }

    }

    if (!exitCalled) {
      calendarView.renderMessage("Error: File ended without exit "
          + "command.\n");
    }

    scanner.close();
  }

  /**
   * Processes a command by delegating to the CommandDispatcher
   * and rendering the result message via the view.
   *
   * @param command the command string to process
   */
  private void processCommand(String command) {
    String resultMessage = commandDispatcher.dispatch(command);
    calendarView.renderMessage(resultMessage);
  }
}
