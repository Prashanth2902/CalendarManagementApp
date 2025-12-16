package dto;

import controller.command.EventCommand;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import model.Calendar;

/**
 * Represents a parsed create event command with all extracted parameters.
 * Implements EventCommand to encapsulate execution logic.
 * Uses Builder Pattern for flexible construction with many optional parameters.
 */
public final class ParsedCreateEventCommand implements EventCommand {
  private final String subject;
  private final LocalDateTime startDateTime;
  private final LocalDateTime endDateTime;
  private final Set<DayOfWeek> weekdays;
  private final Integer repeatCount;
  private final LocalDate untilDate;
  private final boolean isAllDay;

  /**
   * Private constructor - use Builder to create instances.
   *
   * @param builder the builder containing all parameters
   */
  private ParsedCreateEventCommand(Builder builder) {
    this.subject = builder.subject;
    this.startDateTime = builder.startDateTime;
    this.endDateTime = builder.endDateTime;
    this.weekdays = builder.weekdays;
    this.repeatCount = builder.repeatCount;
    this.untilDate = builder.untilDate;
    this.isAllDay = builder.isAllDay;
  }

  /**
   * Executes the create command on the model and returns a success message.
   *
   * @param model the calendar model to operate on
   * @return a message describing the result of the operation
   * @throws IllegalArgumentException if the command cannot be executed
   */
  @Override
  public String execute(Calendar model) {
    if (isSingleEvent()) {
      return executeSingleEvent(model);
    } else if (isRepeatN()) {
      return executeRepeatN(model);
    } else {
      return executeRepeatUntil(model);
    }
  }

  /**
   * Executes a single event creation.
   *
   * @param model the calendar model
   * @return success message
   */
  private String executeSingleEvent(Calendar model) {
    if (isAllDay) {
      model.createAllDayEvent(subject, startDateTime.toLocalDate());
      return "All-day event created: " + subject + "\n\n";
    } else {
      model.createEvent(subject, startDateTime, endDateTime);
      return "Event created: " + subject + "\n\n";
    }
  }

  /**
   * Executes an event series with N repetitions.
   *
   * @param model the calendar model
   * @return success message
   */
  private String executeRepeatN(Calendar model) {
    if (isAllDay) {
      model.createAllDayEventSeriesRepeatTimesN(
          subject,
          startDateTime.toLocalDate(),
          weekdays,
          repeatCount);
    } else {
      model.createEventSeriesRepeatTimesN(
          subject,
          startDateTime,
          endDateTime,
          weekdays,
          repeatCount);
    }
    return "Event series created: " + subject + " ("
        + repeatCount + " occurrences)\n\n";
  }

  /**
   * Executes an event series that repeats until a date.
   *
   * @param model the calendar model
   * @return success message
   */
  private String executeRepeatUntil(Calendar model) {
    if (isAllDay) {
      model.createAllDayEventSeriesUntilDate(
          subject,
          startDateTime.toLocalDate(),
          weekdays,
          untilDate);
    } else {
      model.createEventSeriesUntilDate(
          subject,
          startDateTime,
          endDateTime,
          weekdays,
          untilDate);
    }
    return "Event series created: " + subject + " (until "
        + untilDate + ")\n\n";
  }

  /**
   * Checks if this is a single event (not a series).
   *
   * @return true if single event, false if series
   */
  public boolean isSingleEvent() {
    return weekdays == null || weekdays.isEmpty();
  }

  /**
   * Checks if this is an event series.
   *
   * @return true if series, false if single event
   */
  public boolean isSeries() {
    return !isSingleEvent();
  }

  /**
   * Checks if this series repeats N times.
   *
   * @return true if repeat N format, false otherwise
   */
  public boolean isRepeatN() {
    return repeatCount != null;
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

  public Set<DayOfWeek> getWeekdays() {
    return weekdays;
  }

  public Integer getRepeatCount() {
    return repeatCount;
  }

  public LocalDate getUntilDate() {
    return untilDate;
  }

  public boolean isAllDay() {
    return isAllDay;
  }

  /**
   * Builder class for creating ParsedCreateEventCommand instances.
   * Provides a fluent interface for setting optional parameters.
   */
  public static class Builder {
    private final String subject;
    private final LocalDateTime startDateTime;
    private final LocalDateTime endDateTime;
    private Set<DayOfWeek> weekdays = null;
    private Integer repeatCount = null;
    private LocalDate untilDate = null;
    private boolean isAllDay = false;

    /**
     * Creates a builder with required parameters.
     *
     * @param subject       the event subject (required)
     * @param startDateTime the start date and time (required)
     * @param endDateTime   the end date and time (required)
     */
    public Builder(String subject, LocalDateTime startDateTime, LocalDateTime endDateTime) {
      this.subject = subject;
      this.startDateTime = startDateTime;
      this.endDateTime = endDateTime;
    }

    /**
     * Sets the weekdays for a recurring event series.
     *
     * @param weekdays set of weekdays to repeat on
     * @return this builder for method chaining
     */
    public Builder weekdays(Set<DayOfWeek> weekdays) {
      this.weekdays = weekdays;
      return this;
    }

    /**
     * Sets the repeat count for a series (N times).
     *
     * @param repeatCount number of occurrences
     * @return this builder for method chaining
     */
    public Builder repeatCount(Integer repeatCount) {
      this.repeatCount = repeatCount;
      return this;
    }

    /**
     * Sets the until date for a series (repeat until date).
     *
     * @param untilDate the end date for the series
     * @return this builder for method chaining
     */
    public Builder untilDate(LocalDate untilDate) {
      this.untilDate = untilDate;
      return this;
    }

    /**
     * Marks this event as an all-day event.
     *
     * @param isAllDay true if all-day event
     * @return this builder for method chaining
     */
    public Builder isAllDay(boolean isAllDay) {
      this.isAllDay = isAllDay;
      return this;
    }

    /**
     * Builds and returns the ParsedCreateEventCommand.
     *
     * @return a new ParsedCreateEventCommand instance
     */
    public ParsedCreateEventCommand build() {
      return new ParsedCreateEventCommand(this);
    }
  }
}
