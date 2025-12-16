package dto;

import controller.command.CopyCommand;
import java.time.LocalDate;
import model.CalendarManager;

/**
 * Represents a parsed command for copying events in a date range.
 * Implements CopyCommand to encapsulate copy operation logic.
 */
public final class ParsedCopyEventsBetweenCommand implements CopyCommand {
  private final LocalDate sourceStartDate;
  private final LocalDate sourceEndDate;
  private final String targetCalendarName;
  private final LocalDate targetStartDate;

  /**
   * Creates a parsed copy events between dates command.
   *
   * @param sourceStartDate    the start date of the range
   * @param sourceEndDate      the end date of the range (inclusive)
   * @param targetCalendarName the target calendar name
   * @param targetStartDate    the target start date
   */
  public ParsedCopyEventsBetweenCommand(LocalDate sourceStartDate, LocalDate sourceEndDate,
                                        String targetCalendarName, LocalDate targetStartDate) {
    this.sourceStartDate = sourceStartDate;
    this.sourceEndDate = sourceEndDate;
    this.targetCalendarName = targetCalendarName;
    this.targetStartDate = targetStartDate;
  }

  /**
   * Executes the copy events between dates command.
   *
   * @param manager            the calendar manager
   * @param sourceCalendarName the name of the source calendar
   * @return a message describing the result
   * @throws IllegalArgumentException if the command cannot be executed
   */
  @Override
  public String execute(CalendarManager manager, String sourceCalendarName) {
    int copiedCount = manager.copyEventsBetweenDates(sourceCalendarName,
        sourceStartDate, sourceEndDate, targetCalendarName, targetStartDate);
    return copiedCount + " event(s) copied successfully.\n\n";
  }
}
