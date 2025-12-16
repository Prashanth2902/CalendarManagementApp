package dto;

import controller.command.EventCommand;
import java.time.LocalDateTime;
import model.Calendar;

/**
 * Represents a parsed show status command.
 * Implements CalendarCommand to encapsulate execution logic.
 */
public final class ParsedShowCommand implements EventCommand {
  public LocalDateTime getDateTime() {
    return dateTime;
  }

  private final LocalDateTime dateTime;

  /**
   * Creates a parsed show command.
   *
   * @param dateTime the datetime to check status for
   */
  public ParsedShowCommand(LocalDateTime dateTime) {
    this.dateTime = dateTime;
  }

  /**
   * Executes the show status command and returns the availability status.
   *
   * @param model the calendar model to operate on
   * @return "BUSY" or "AVAILABLE" message
   * @throws IllegalArgumentException if the command cannot be executed
   */
  @Override
  public String execute(Calendar model) {
    boolean busy = model.isBusy(dateTime);
    return busy ? "BUSY\n\n" : "AVAILABLE\n\n";
  }
}
