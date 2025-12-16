package viewmodel;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * View Model interface for displaying event information in the GUI.
 * Contains only essential data needed for display and editing - no business logic.
 * This interface acts as a Data Transfer Object (DTO) between Controller and View.
 */
public interface EventViewModel {

  /**
   * Gets the event subject/title.
   *
   * @return the subject
   */
  String getSubject();

  /**
   * Gets the start date/time.
   *
   * @return the start date/time
   */
  LocalDateTime getStart();

  /**
   * Gets the end date/time.
   *
   * @return the end date/time
   */
  LocalDateTime getEnd();

  /**
   * Gets the event date.
   *
   * @return the date
   */
  LocalDate getDate();

  /**
   * Gets the start time.
   *
   * @return the start time
   */
  LocalTime getStartTime();

  /**
   * Gets the end time.
   *
   * @return the end time
   */
  LocalTime getEndTime();

  /**
   * Checks if this is an all-day event.
   *
   * @return true if all-day, false otherwise
   */
  boolean isAllDay();

  /**
   * Gets the event description.
   *
   * @return the description, or null if not set
   */
  String getDescription();

  /**
   * Gets the event location.
   *
   * @return the location, or null if not set
   */
  String getLocation();

  /**
   * Gets the event status.
   *
   * @return the status, or null if not set
   */
  String getStatus();

  /**
   * Gets a series identifier. For now, returns null as series tracking
   * is handled by the model/controller layer.
   *
   * @return null (series management is internal to model)
   */
  String getSeriesId();
}
