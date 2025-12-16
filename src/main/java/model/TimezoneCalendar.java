package model;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.NavigableSet;

/**
 * Each calendar has a unique name and timezone, and maintains its own collection of events.
 */
public interface TimezoneCalendar extends Calendar {

  /**
   * Gets the name of this calendar.
   *
   * @return the calendar name
   */
  String getName();

  /**
   * Sets the name of this calendar.
   *
   * @param name the new calendar name
   * @throws IllegalArgumentException if name is null or empty
   */
  void setName(String name);

  /**
   * Gets the timezone of this calendar.
   *
   * @return the timezone
   */
  ZoneId getZoneId();

  /**
   * Sets the timezone for this calendar and converts all event times.
   * Converts absolute times: 2pm EST becomes 11am PST (same moment in time).
   * Validates that no event series would span multiple days after conversion.
   *
   * @param zoneId the new timezone
   * @throws IllegalArgumentException if zoneId is null or if any event would span multiple days
   */
  void setZoneId(ZoneId zoneId);

  /**
   * Adds a pre-constructed Event to the calendar.
   * Useful for copying events with all their properties.
   *
   * @param event the event to add
   * @throws IllegalArgumentException if event is null or already exists
   */
  void addEvent(Event event) throws IllegalArgumentException;

  /**
   * Gets all events that match the given subject and start datetime.
   * Used to uniquely identify events for operations like copy and edit.
   *
   * @param subject       the event subject
   * @param startDateTime the start datetime
   * @return list of matching events (should be 0, 1, or multiple)
   * @throws IllegalArgumentException if subject or startDateTime is null
   */
  List<Event> computeEvents(String subject, LocalDateTime startDateTime)
      throws IllegalArgumentException;

  /**
   * Gets the ID of the event series that an event belongs to.
   *
   * @param eventId the event ID
   * @return the event series ID
   */
  String getSeriesId(String eventId);

  /**
   * Adds a list of events as a series to the calendar.
   * For operations like copying partial event series.
   *
   * @param eventSeries the list of events to add as a series
   * @throws IllegalArgumentException if any event already exists
   */
  void addEventSeries(List<Event> eventSeries);

  /**
   * Gets all events in the calendar.
   *
   * @return list of all events.
   */
  NavigableSet<Event> getAllSortedEvents();
}
