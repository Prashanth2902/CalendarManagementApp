package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a calendar event with a subject, start/end times, and optional properties.
 * Events are immutable and can be compared/sorted by start time, end time, and subject.
 * Each event has a unique ID and supports properties like description, location, and status.
 * Events are considered equal if they have the same subject, start time, and end time.
 */
public class EventImpl implements Event, Comparable<Event> {
  private final String eventId;
  private final String subject;
  private final LocalDateTime startDateTime;
  private final LocalDateTime endDateTime;
  private final String description;
  private final String location;
  private final EventStatus status;

  /**
   * Private constructor used by EventBuilder to create Event instances.
   *
   * @param builder the builder containing all event properties
   */
  private EventImpl(EventBuilder builder) {
    this.eventId = UUID.randomUUID().toString();
    this.subject = builder.subject;
    this.startDateTime = builder.startDateTime;
    this.endDateTime = builder.endDateTime;
    this.description = builder.description;
    this.location = builder.location;
    this.status = builder.status;
  }

  @Override
  public LocalDateTime getStartDateTime() {
    return startDateTime;
  }

  @Override
  public LocalDateTime getEndDateTime() {
    return endDateTime;
  }

  @Override
  public String getEventId() {
    return eventId;
  }

  @Override
  public LocalDate getStartDate() {
    return startDateTime.toLocalDate();
  }

  @Override
  public LocalDate getEndDate() {
    return endDateTime.toLocalDate();
  }

  @Override
  public LocalTime getEndTime() {
    return endDateTime.toLocalTime();
  }

  @Override
  public LocalTime getStartTime() {
    return startDateTime.toLocalTime();
  }

  @Override
  public String getSubject() {
    return subject;
  }

  @Override
  public String getDescription() {
    return description;
  }

  @Override
  public String getLocation() {
    return location;
  }

  @Override
  public EventStatus getStatus() {
    return status;
  }

  @Override
  public boolean isAllDay() {
    LocalTime start = startDateTime.toLocalTime();
    LocalTime end = endDateTime.toLocalTime();
    return start.equals(LocalTime.of(8, 0))
        && end.equals(LocalTime.of(17, 0))
        && startDateTime.toLocalDate().equals(endDateTime.toLocalDate());
  }

  private EventBuilder toBuilder() {
    return new EventBuilder(subject, startDateTime, endDateTime).description(description)
        .location(location).status(status);
  }

  @Override
  public Event withNewTimes(LocalDateTime newStartDateTime, LocalDateTime newEndDateTime) {
    return new EventBuilder(subject, newStartDateTime, newEndDateTime)
        .description(description)
        .location(location)
        .status(status)
        .build();
  }

  @Override
  public Event updateProperty(EventProperty eventProperty, String value) {
    EventBuilder builder = this.toBuilder();
    switch (eventProperty) {
      case SUBJECT:
        return new EventBuilder(value, startDateTime, endDateTime)
            .description(description)
            .location(location)
            .status(status)
            .build();
      case START_DATE_TIME:
        LocalDateTime newStartDateTime = LocalDateTime.parse(value);
        return new EventBuilder(subject, newStartDateTime, endDateTime)
            .description(description)
            .location(location)
            .status(status)
            .build();
      case END_DATE_TIME:
        LocalDateTime newEndDateTime = LocalDateTime.parse(value);
        return new EventBuilder(subject, startDateTime, newEndDateTime)
            .description(description)
            .location(location)
            .status(status)
            .build();
      case DESCRIPTION:
        return builder.description(value).build();
      case LOCATION:
        return builder.location(value).build();
      case STATUS:
        return builder.status(EventStatus.fromString(value)).build();
      default:
        throw new IllegalArgumentException("Invalid event property");
    }
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Event)) {
      return false;
    }
    Event event = (Event) o;
    return checkKeyValuesEquals(event);
  }

  private boolean checkKeyValuesEquals(Event other) {
    return Objects.equals(subject, other.getSubject())
        && Objects.equals(startDateTime, other.getStartDateTime())
        && Objects.equals(endDateTime, other.getEndDateTime());
  }

  @Override
  public int hashCode() {
    return Objects.hash(subject, startDateTime, endDateTime);
  }

  @Override
  public int compareTo(Event other) {
    int startCompare = this.startDateTime.compareTo(other.getStartDateTime());
    if (startCompare != 0) {
      return startCompare;
    }
    int endCompare = this.endDateTime.compareTo(other.getEndDateTime());
    if (endCompare != 0) {
      return endCompare;
    }
    return this.subject.compareTo(other.getSubject());
  }

  /**
   * Builder class for creating Event instances with optional properties.
   * Uses the Builder pattern to allow flexible event construction.
   */
  public static class EventBuilder {
    private final String subject;
    private final LocalDateTime startDateTime;
    private final LocalDateTime endDateTime;
    private String description;
    private String location;
    private EventStatus status;

    /**
     * Creates a new EventBuilder with required fields.
     *
     * @param subject       the event subject (required, cannot be null)
     * @param startDateTime the start date and time (required, cannot be null)
     * @param endDateTime   the end date and time (required, cannot be null)
     * @throws IllegalArgumentException if any parameter is null or start is after end
     */
    public EventBuilder(String subject, LocalDateTime startDateTime, LocalDateTime endDateTime) {
      if (subject == null || startDateTime == null || endDateTime == null) {
        throw new IllegalArgumentException("subject, startDateTime or endDateTime cannot be null");
      }
      if (startDateTime.isAfter(endDateTime)) {
        throw new IllegalArgumentException("startDateTime cannot be after endDateTime");
      }
      this.subject = subject;
      this.startDateTime = startDateTime;
      this.endDateTime = endDateTime;
    }

    /**
     * Sets the description for the event being built.
     *
     * @param description the event description (can be null)
     * @return this builder for method chaining
     */
    public EventBuilder description(String description) {
      this.description = description;
      return this;
    }

    /**
     * Sets the location for the event being built.
     *
     * @param location the event location (can be null)
     * @return this builder for method chaining
     */
    public EventBuilder location(String location) {
      this.location = location;
      return this;
    }

    /**
     * Sets the status for the event being built.
     *
     * @param status the event status (can be null)
     * @return this builder for method chaining
     */
    public EventBuilder status(EventStatus status) {
      this.status = status;
      return this;
    }

    /**
     * Builds and returns the Event with all configured properties.
     *
     * @return a new Event instance
     */
    public Event build() {
      return new EventImpl(this);
    }
  }
}
