package dto;

import controller.command.CopyCommand;
import java.time.LocalDate;
import model.CalendarManager;

/**
 * Represents a parsed command for copying all events on a specific date.
 * Implements CopyCommand to encapsulate copy operation logic.
 */
public final class ParsedCopyEventsOnCommand implements CopyCommand {
  private final LocalDate sourceDate;
  private final String targetCalendarName;
  private final LocalDate targetDate;

  /**
   * Creates a parsed copy events on date command.
   *
   * @param sourceDate         the date to copy events from
   * @param targetCalendarName the target calendar name
   * @param targetDate         the target date
   */
  public ParsedCopyEventsOnCommand(LocalDate sourceDate, String targetCalendarName,
                                   LocalDate targetDate) {
    this.sourceDate = sourceDate;
    this.targetCalendarName = targetCalendarName;
    this.targetDate = targetDate;
  }

  /**
   * Executes the copy events on date command.
   *
   * @param manager            the calendar manager
   * @param sourceCalendarName the name of the source calendar
   * @return a message describing the result
   * @throws IllegalArgumentException if the command cannot be executed
   */
  @Override
  public String execute(CalendarManager manager, String sourceCalendarName) {
    int copiedCount = manager.copyEventsOnDate(sourceCalendarName, sourceDate,
        targetCalendarName, targetDate);
    return copiedCount + " event(s) copied successfully.\n\n";
  }
}
