package dto;

import controller.command.EventCommand;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import model.Calendar;
import model.Event;

/**
 * Represents a parsed print events query command.
 * Implements CalendarCommand to encapsulate execution logic.
 */
public final class ParsedQueryCommand implements EventCommand {
  private final LocalDate date;
  private final LocalDateTime startDateTime;
  private final LocalDateTime endDateTime;

  /**
   * Creates a parsed query command.
   *
   * @param date          date for date query (null if range query)
   * @param startDateTime start datetime for range query
   * @param endDateTime   end datetime for range query
   */
  public ParsedQueryCommand(LocalDate date, LocalDateTime startDateTime,
                            LocalDateTime endDateTime) {
    this.date = date;
    this.startDateTime = startDateTime;
    this.endDateTime = endDateTime;
  }

  public LocalDate getDate() {
    return date;
  }

  public LocalDateTime getStartDateTime() {
    return startDateTime;
  }

  public LocalDateTime getEndDateTime() {
    return endDateTime;
  }

  /**
   * Executes the query command and returns formatted results.
   *
   * @param model the calendar model to operate on
   * @return formatted string of events or "no events" message
   * @throws IllegalArgumentException if the command cannot be executed
   */
  @Override
  public String execute(Calendar model) {
    if (isDateQuery()) {
      return executeDateQuery(model);
    } else if (isRangeQuery()) {
      return executeRangeQuery(model);
    }
    throw new IllegalArgumentException("Invalid query type");
  }

  /**
   * Executes a date query and formats the results.
   *
   * @param model the calendar model
   * @return formatted event list
   */
  private String executeDateQuery(Calendar model) {
    List<Event> events = model.getEventsOnDate(date);

    if (events.isEmpty()) {
      return "No events on this date.\n\n";
    }

    StringBuilder output = new StringBuilder();
    for (Event event : events) {
      output.append("- ").append(event.getSubject())
          .append(" from ").append(event.getStartTime())
          .append(" to ").append(event.getEndTime());

      if (event.getLocation() != null) {
        output.append(" at ").append(event.getLocation());
      }
      output.append("\n");
    }
    output.append("\n");

    return output.toString();
  }

  /**
   * Executes a range query and formats the results.
   *
   * @param model the calendar model
   * @return formatted event list
   */
  private String executeRangeQuery(Calendar model) {
    List<Event> events = model.getEventsInRange(startDateTime, endDateTime);

    if (events.isEmpty()) {
      return "No events in this range.\n\n";
    }

    StringBuilder output = new StringBuilder();
    for (Event event : events) {
      output.append("- ").append(event.getSubject())
          .append(" starting on ").append(event.getStartDate())
          .append(" at ").append(event.getStartTime())
          .append(", ending on ").append(event.getEndDate())
          .append(" at ").append(event.getEndTime());

      if (event.getLocation() != null) {
        output.append(" at ").append(event.getLocation());
      }
      output.append("\n");
    }
    output.append("\n");

    return output.toString();
  }

  /**
   * Checks if this is a date query.
   *
   * @return true if querying events on a specific date
   */
  public boolean isDateQuery() {
    return date != null;
  }

  /**
   * Checks if this is a range query.
   *
   * @return true if querying events in a range
   */
  public boolean isRangeQuery() {
    return startDateTime != null && endDateTime != null;
  }
}
