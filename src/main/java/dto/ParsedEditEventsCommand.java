package dto;

import controller.command.EventCommand;
import java.time.LocalDateTime;
import model.Calendar;

/**
 * Represents a parsed edit command for FORWARD editing (edit events).
 * Edits the specified event and all future events in its series.
 * Only requires start datetime (not end) to identify the event.
 * Implements the command pattern with execute().
 */
public final class ParsedEditEventsCommand implements EventCommand {
  private final String property;
  private final String subject;
  private final LocalDateTime startDateTime;
  private final String newValue;

  /**
   * Creates a parsed edit events command for forward editing.
   *
   * @param property      property to edit
   * @param subject       event subject
   * @param startDateTime start datetime for identification
   * @param newValue      new value for the property
   */
  public ParsedEditEventsCommand(String property, String subject,
                                 LocalDateTime startDateTime, String newValue) {
    this.property = property;
    this.subject = subject;
    this.startDateTime = startDateTime;
    this.newValue = newValue;
  }

  /**
   * Executes the forward edit command on the calendar model.
   * Edits the specified event and all future events in its series.
   *
   * @param model the calendar model to operate on
   * @return a message describing the result of the operation
   * @throws IllegalArgumentException if the command cannot be executed
   */
  @Override
  public String execute(Calendar model) {
    model.editEventsForward(subject, startDateTime, property, newValue);
    return "Events edited successfully (forward).\n\n";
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
}
