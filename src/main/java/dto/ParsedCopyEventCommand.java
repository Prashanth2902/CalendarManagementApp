package dto;

import controller.command.CopyCommand;
import java.time.LocalDateTime;
import model.CalendarManager;

/**
 * Represents a parsed command for copying a single event from one calendar to another.
 * Implements CopyCommand to encapsulate copy operation logic.
 */
public final class ParsedCopyEventCommand implements CopyCommand {
  private final String subject;
  private final LocalDateTime sourceDateTime;
  private final String targetCalendarName;
  private final LocalDateTime targetDateTime;

  /**
   * Creates a parsed copy event command.
   *
   * @param subject            the subject of the event to copy
   * @param sourceDateTime     the start datetime of the event to copy
   * @param targetCalendarName the target calendar name
   * @param targetDateTime     the target start datetime in target calendar's timezone
   */
  public ParsedCopyEventCommand(String subject, LocalDateTime sourceDateTime,
                                String targetCalendarName, LocalDateTime targetDateTime) {
    this.subject = subject;
    this.sourceDateTime = sourceDateTime;
    this.targetCalendarName = targetCalendarName;
    this.targetDateTime = targetDateTime;
  }

  /**
   * Executes the copy event command.
   *
   * @param manager            the calendar manager
   * @param sourceCalendarName the name of the source calendar
   * @return a message describing the result
   * @throws IllegalArgumentException if the command cannot be executed
   */
  @Override
  public String execute(CalendarManager manager, String sourceCalendarName) {
    manager.copyEvent(sourceCalendarName, subject, sourceDateTime,
        targetCalendarName, targetDateTime);
    return "Event copied successfully.\n\n";
  }
}
