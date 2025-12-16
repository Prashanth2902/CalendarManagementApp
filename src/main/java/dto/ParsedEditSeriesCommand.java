package dto;

import controller.command.EventCommand;
import java.time.LocalDateTime;
import model.Calendar;

/**
 * Represents a parsed edit command for ENTIRE SERIES editing (edit series).
 * Edits all events in the entire series, not just forward.
 * Only requires start datetime (not end) to identify the event.
 * Implements the command pattern with execute().
 */
public final class ParsedEditSeriesCommand implements EventCommand {
  private final String property;
  private final String subject;
  private final LocalDateTime startDateTime;
  private final String newValue;

  /**
   * Creates a parsed edit series command for editing an entire series.
   *
   * @param property      property to edit
   * @param subject       event subject
   * @param startDateTime start datetime of any event in the series
   * @param newValue      new value for the property
   */
  public ParsedEditSeriesCommand(String property, String subject,
                                 LocalDateTime startDateTime, String newValue) {
    this.property = property;
    this.subject = subject;
    this.startDateTime = startDateTime;
    this.newValue = newValue;
  }

  /**
   * Executes the entire series edit command on the calendar model.
   * Edits all events in the series.
   *
   * @param model the calendar model to operate on
   * @return a message describing the result of the operation
   * @throws IllegalArgumentException if the command cannot be executed
   */
  @Override
  public String execute(Calendar model) {
    model.editEntireSeries(subject, startDateTime, property, newValue);
    return "Series edited successfully (entire series).\n\n";
  }

  public String getProperty() {
    return property;
  }

  public String getSubject() {
    return subject;
  }
}
