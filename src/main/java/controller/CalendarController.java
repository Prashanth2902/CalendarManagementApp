package controller;

import java.io.InputStream;

/**
 * Controller interface for the Calendar application following the MVC pattern.
 * Responsible for handling user input, coordinating between the model and view,
 * and managing the application's command-processing loop.
 */
public interface CalendarController {

  /**
   * Starts the controller's main processing loop.
   * Reads commands from the provided input stream, processes each command,
   * and delegates to the model and view as appropriate.
   * The loop continues until an 'exit' command is received.
   *
   * @param in the input stream to read commands from
   */
  void go(InputStream in);
}
