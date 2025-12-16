package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Interface representing a calendar that manages events and event series.
 * Provides operations for creating, editing, querying, and exporting calendar events.
 * Supports both single events and recurring event series with various repeat patterns.
 */
public interface Calendar {

  /**
   * Gets all events in the calendar.
   * Returns a list of all events for operations like export or analysis.
   *
   * @return a list of all events in the calendar
   */
  List<Event> getAllEvents();

  /**
   * Gets the total count of unique events in the calendar.
   *
   * @return the number of events
   */
  int getEventCount();

  /**
   * Creates a single event with specific start and end times.
   *
   * @param subject       event subject
   * @param startDateTime start date and time
   * @param endDateTime   end date and time
   * @throws IllegalArgumentException if args are null or start is after end or event already exists
   */
  void createEvent(String subject, LocalDateTime startDateTime,
                   LocalDateTime endDateTime) throws IllegalArgumentException;

  /**
   * Creates an all-day event (8:00 AM - 5:00 PM).
   *
   * @param subject event subject
   * @param date    the date for the all-day event
   * @throws IllegalArgumentException if args are null or event already exists
   */
  void createAllDayEvent(String subject, LocalDate date) throws IllegalArgumentException;

  /**
   * Creates an event series that repeats N times on specific weekdays.
   *
   * @param subject       event subject
   * @param startDateTime start date and time
   * @param endDateTime   end date and time
   * @param repeatDays    days of week to repeat on
   * @param repeatN       number of occurrences
   * @throws IllegalArgumentException if subject or start or end date times or repeatDays are null
   *                                  or start is after end or start date and end date days do not
   *                                  match or any event in series already exists
   */
  void createEventSeriesRepeatTimesN(String subject,
                                     LocalDateTime startDateTime,
                                     LocalDateTime endDateTime,
                                     Set<DayOfWeek> repeatDays,
                                     int repeatN) throws IllegalArgumentException;

  /**
   * Creates an all-day event series that repeats N times.
   *
   * @param subject    event subject
   * @param date       start date
   * @param repeatDays days of week to repeat on
   * @param repeatN    number of occurrences
   * @throws IllegalArgumentException if subject or date or repeatDays are null or any event
   *                                  in series already exists
   */
  void createAllDayEventSeriesRepeatTimesN(String subject, LocalDate date,
                                           Set<DayOfWeek> repeatDays,
                                           int repeatN) throws IllegalArgumentException;

  /**
   * Creates an event series that repeats until a specific date.
   *
   * @param subject       event subject
   * @param startDateTime start date and time
   * @param endDateTime   end date and time
   * @param repeatDays    days of week to repeat on
   * @param untilDate     repeat until this date (inclusive)
   * @throws IllegalArgumentException if subject or start or end date times or repeatDays or until
   *                                  date are null or start is after end or start date and
   *                                  end date days do not match or any event in series already
   *                                  exists
   */
  void createEventSeriesUntilDate(String subject,
                                  LocalDateTime startDateTime,
                                  LocalDateTime endDateTime,
                                  Set<DayOfWeek> repeatDays,
                                  LocalDate untilDate) throws IllegalArgumentException;

  /**
   * Creates an all-day event series that repeats until a date.
   *
   * @param subject    event subject
   * @param date       start date
   * @param repeatDays days of week to repeat on
   * @param untilDate  repeat until this date (inclusive)
   * @throws IllegalArgumentException if subject or date or repeatDays or until date are null or
   *                                  any event in series already exists
   */
  void createAllDayEventSeriesUntilDate(String subject, LocalDate date,
                                        Set<DayOfWeek> repeatDays,
                                        LocalDate untilDate) throws IllegalArgumentException;

  /**
   * Gets all events on a specific date.
   *
   * @param date the date to query
   * @return list of events on that date
   * @throws IllegalArgumentException if date is null
   */
  List<Event> getEventsOnDate(LocalDate date) throws IllegalArgumentException;

  /**
   * Gets all events in a date/time range.
   *
   * @param startDateTime range start
   * @param endDateTime   range end
   * @return list of events that overlap with the range
   * @throws IllegalArgumentException if start or end date is null or start date is after end date
   */
  List<Event> getEventsInRange(LocalDateTime startDateTime,
                               LocalDateTime endDateTime) throws IllegalArgumentException;

  /**
   * Checks if user is busy at a specific date and time.
   *
   * @param dateTime the datetime to check
   * @return true if busy, false if available
   * @throws IllegalArgumentException if datetime is null
   */
  boolean isBusy(LocalDateTime dateTime) throws IllegalArgumentException;

  /**
   * Edits a single event identified by subject, start, and end.
   *
   * @param subject       event subject
   * @param startDateTime start datetime
   * @param endDateTime   end datetime
   * @param property      property to edit
   * @param newValue      new value for property
   * @throws IllegalArgumentException if subject, start or end or property or new value is null or
   *                                  if event does not exist or edited event already exists
   */
  void editEvent(String subject, LocalDateTime startDateTime,
                 LocalDateTime endDateTime, String property,
                 String newValue) throws IllegalArgumentException;

  /**
   * Edits an event and all future events in its series.
   *
   * @param subject       event subject
   * @param startDateTime start datetime of event to edit
   * @param property      property to edit
   * @param newValue      new value for property
   * @throws IllegalArgumentException if subject or start or property or newValue is null or if
   *                                  edits would create duplicates or if event does not exist
   */
  void editEventsForward(String subject, LocalDateTime startDateTime,
                         String property, String newValue) throws IllegalArgumentException;

  /**
   * Edits all events in a series.
   *
   * @param subject       event subject
   * @param startDateTime start datetime of any event in series
   * @param property      property to edit
   * @param newValue      new value for property
   * @throws IllegalArgumentException if subject or start or property or newValue is null or if
   *                                  edits would create duplicates or if event does not exist
   */
  void editEntireSeries(String subject, LocalDateTime startDateTime,
                        String property, String newValue) throws IllegalArgumentException;
}
