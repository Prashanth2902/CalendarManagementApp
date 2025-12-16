package dto;

import controller.command.EventCommand;
import java.time.LocalDateTime;
import model.Calendar;

/**
 * Represents a parsed edit command for a SINGLE event.
 * Requires both start and end datetime to uniquely identify the event.
 * Implements the command pattern with execute().
 */
public final class ParsedEditEventCommand implements EventCommand {
  private final String property;
  private final String subject;
  private final LocalDateTime startDateTime;
  private final LocalDateTime endDateTime;
  private final String newValue;

  /**
   * Creates a parsed edit command for a single event.
   *
   * @param property      property to edit
   * @param subject       event subject
   * @param startDateTime start datetime for identification
   * @param endDateTime   end datetime for identification (must not be null)
   * @param newValue      new value for the property
   * @throws IllegalArgumentException if endDateTime is null
   */
  public ParsedEditEventCommand(String property, String subject,
                                LocalDateTime startDateTime,
                                LocalDateTime endDateTime, String newValue) {
    this.property = property;
    this.subject = subject;
    this.startDateTime = startDateTime;
    this.endDateTime = endDateTime;
    this.newValue = newValue;
  }

  /**
   * Executes the edit command on a single event.
   *
   * @param model the calendar model to operate on
   * @return a message describing the result of the operation
   * @throws IllegalArgumentException if the command cannot be executed
   */
  @Override
  public String execute(Calendar model) {
    model.editEvent(subject, startDateTime, endDateTime, property, newValue);
    return "Event edited successfully.\n\n";
  }

  public String getProperty() {
    return property;
  }

  public String getSubject() {
    return subject;
  }

  public LocalDateTime getStartDateTime() {
    return startDateTime;
  }

  public LocalDateTime getEndDateTime() {
    return endDateTime;
  }

  public String getNewValue() {
    return newValue;
  }
}
