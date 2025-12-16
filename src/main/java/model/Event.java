package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Represents a calendar event with a subject, start/end times, and optional properties.
 * Events are immutable and can be compared/sorted by start time, end time, and subject.
 * Each event has a unique ID and supports properties like description, location, and status.
 * Events are considered equal if they have the same subject, start time, and end time.
 */
public interface Event {

  /**
   * Gets the start date and time of the event.
   *
   * @return the start date and time
   */
  LocalDateTime getStartDateTime();

  /**
   * Gets the end date and time of the event.
   *
   * @return the end date and time
   */
  LocalDateTime getEndDateTime();

  /**
   * Gets the unique identifier of this event.
   * The ID is automatically generated when the event is created.
   *
   * @return the unique event ID
   */
  String getEventId();

  /**
   * Gets the start date (without time) of the event.
   *
   * @return the start date
   */
  LocalDate getStartDate();

  /**
   * Gets the end date (without time) of the event.
   *
   * @return the end date
   */
  LocalDate getEndDate();

  /**
   * Gets the end time (without date) of the event.
   *
   * @return the end time
   */
  LocalTime getEndTime();

  /**
   * Gets the start time (without date) of the event.
   *
   * @return the start time
   */
  LocalTime getStartTime();

  /**
   * Gets the subject (title) of the event.
   *
   * @return the event subject
   */
  String getSubject();

  /**
   * Gets the description of the event.
   *
   * @return the event description, or null if not set
   */
  String getDescription();

  /**
   * Gets the location of the event.
   *
   * @return the event location, or null if not set
   */
  String getLocation();

  /**
   * Gets the status of the event.
   *
   * @return the event status, or null if not set
   */
  EventStatus getStatus();

  /**
   * Checks if this is an all-day event.
   * An event is considered all-day if it runs from 8:00 AM to 5:00 PM on a single day.
   *
   * @return true if this is an all-day event, false otherwise
   */
  boolean isAllDay();

  /**
   * Creates a copy of this event with new start and end times.
   * All other properties (subject, description, location, status) are preserved.
   * Follows the immutable pattern - returns a new Event instance.
   *
   * @param newStartDateTime the new start date and time
   * @param newEndDateTime   the new end date and time
   * @return a new Event with updated times and all other properties copied
   * @throws IllegalArgumentException if times are null or start is after end
   */
  Event withNewTimes(LocalDateTime newStartDateTime, LocalDateTime newEndDateTime);

  /**
   * Creates a new event with a single property updated.
   * The original event remains unchanged (immutable pattern).
   *
   * @param eventProperty the property to update
   * @param value         the new value for the property
   * @return a new Event with the updated property
   * @throws IllegalArgumentException if the property or value is invalid
   */
  Event updateProperty(EventProperty eventProperty, String value);
}
