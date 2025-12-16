package viewmodel;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Concrete implementation of EventViewModel.
 * Contains only essential data needed for display and editing - no business logic.
 * Immutable to prevent accidental modifications from the view layer.
 * This class acts as a Data Transfer Object (DTO) between Controller and View.
 * Uses the Builder pattern exclusively for object construction.
 */
public class EventViewModelImpl implements EventViewModel {

  private final String subject;
  private final LocalDateTime start;
  private final LocalDateTime end;
  private final boolean isAllDay;

  private final String description;
  private final String location;
  private final String status;

  /**
   * Private constructor - use Builder to create instances.
   *
   * @param builder the builder containing all field values
   */
  private EventViewModelImpl(Builder builder) {
    this.subject = builder.subject;
    this.start = builder.start;
    this.end = builder.end;
    this.isAllDay = builder.isAllDay;
    this.description = builder.description;
    this.location = builder.location;
    this.status = builder.status;
  }

  /**
   * Creates a new Builder for constructing EventViewModelImpl instances.
   *
   * @return a new Builder instance
   */
  public static Builder builder() {
    return new Builder();
  }

  @Override
  public String getSubject() {
    return subject;
  }

  @Override
  public LocalDateTime getStart() {
    return start;
  }

  @Override
  public LocalDateTime getEnd() {
    return end;
  }

  @Override
  public LocalDate getDate() {
    return start.toLocalDate();
  }

  @Override
  public LocalTime getStartTime() {
    return start.toLocalTime();
  }

  @Override
  public LocalTime getEndTime() {
    return end.toLocalTime();
  }

  @Override
  public boolean isAllDay() {
    return isAllDay;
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
  public String getStatus() {
    return status;
  }

  @Override
  public String getSeriesId() {
    return null;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof EventViewModelImpl)) {
      return false;
    }
    EventViewModelImpl that = (EventViewModelImpl) o;
    return isAllDay == that.isAllDay
        && Objects.equals(subject, that.subject)
        && Objects.equals(start, that.start)
        && Objects.equals(end, that.end);
  }

  @Override
  public int hashCode() {
    return Objects.hash(subject, start, end, isAllDay);
  }

  @Override
  public String toString() {
    if (isAllDay) {
      return String.format("%s (All Day)", subject);
    } else {
      return String.format("%s: %s - %s", subject,
          start.toLocalTime(), end.toLocalTime());
    }
  }

  /**
   * Builder class for constructing EventViewModelImpl instances.
   * Provides a fluent API for setting optional fields.
   */
  public static class Builder {
    private String subject;
    private LocalDateTime start;
    private LocalDateTime end;
    private boolean isAllDay = false;

    private String description;
    private String location;
    private String status = "PUBLIC";

    /**
     * Private constructor - use EventViewModelImpl.builder() to create.
     */
    private Builder() {}

    /**
     * Sets the event subject (required).
     *
     * @param subject the event subject/title
     * @return this builder for chaining
     */
    public Builder subject(String subject) {
      this.subject = subject;
      return this;
    }

    /**
     * Sets the start date/time (required).
     *
     * @param start the start date/time
     * @return this builder for chaining
     */
    public Builder start(LocalDateTime start) {
      this.start = start;
      return this;
    }

    /**
     * Sets the end date/time (required).
     *
     * @param end the end date/time
     * @return this builder for chaining
     */
    public Builder end(LocalDateTime end) {
      this.end = end;
      return this;
    }

    /**
     * Sets whether this is an all-day event.
     *
     * @param isAllDay true if all-day event
     * @return this builder for chaining
     */
    public Builder isAllDay(boolean isAllDay) {
      this.isAllDay = isAllDay;
      return this;
    }

    /**
     * Sets the event description (optional).
     *
     * @param description the event description
     * @return this builder for chaining
     */
    public Builder description(String description) {
      this.description = description;
      return this;
    }

    /**
     * Sets the event location (optional).
     *
     * @param location the event location
     * @return this builder for chaining
     */
    public Builder location(String location) {
      this.location = location;
      return this;
    }

    /**
     * Sets the event status (optional).
     * Defaults to "PUBLIC" if not set.
     *
     * @param status the event status (e.g., "PUBLIC", "PRIVATE")
     * @return this builder for chaining
     */
    public Builder status(String status) {
      this.status = status;
      return this;
    }

    /**
     * Builds and returns the EventViewModelImpl instance.
     * Validates that all required fields are set.
     *
     * @return the constructed EventViewModel
     * @throws IllegalStateException if required fields are not set
     */
    public EventViewModelImpl build() {
      if (subject == null) {
        throw new IllegalStateException("Subject is required");
      }
      if (start == null) {
        throw new IllegalStateException("Start date/time is required");
      }
      if (end == null) {
        throw new IllegalStateException("End date/time is required");
      }

      return new EventViewModelImpl(this);
    }
  }
}
