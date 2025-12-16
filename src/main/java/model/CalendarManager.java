package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NavigableSet;

/**
 * Interface for managing multiple calendars.
 * Provides operations for creating, editing, and retrieving calendars.
 * Works with TimezoneCalendar which includes name and timezone metadata.
 */
public interface CalendarManager {

  /**
   * Creates a new calendar with the specified name and timezone.
   *
   * @param name     the unique name for the calendar
   * @param timezone the timezone in IANA format (e.g., "America/New_York")
   * @throws IllegalArgumentException if name is not unique, or timezone is invalid,
   *                                  or arguments are null/empty
   */
  void createCalendar(String name, String timezone) throws IllegalArgumentException;

  /**
   * Edits a property of an existing calendar.
   *
   * @param name     the name of the calendar to edit
   * @param property the property to edit ("name" or "timezone")
   * @param newValue the new value for the property
   * @throws IllegalArgumentException if calendar doesn't exist, property is invalid,
   *                                  or new value is invalid
   */
  void editCalendar(String name, String property, String newValue) throws IllegalArgumentException;

  /**
   * Sets the active calendar model by name.
   * Returns TimezoneCalendar which includes name and timezone.
   *
   * @param name the calendar name
   * @return the TimezoneCalendar object
   * @throws IllegalArgumentException if calendar doesn't exist
   */
  TimezoneCalendar useCalendar(String name) throws IllegalArgumentException;

  /**
   * Copies a single event from source calendar to target calendar.
   * The event is identified by subject and start datetime in the source calendar.
   * The target datetime is in the target calendar's timezone.
   *
   * @param sourceCalendarName the source calendar name
   * @param eventSubject       the subject of the event to copy
   * @param sourceDateTime     the start datetime of the event in source calendar
   * @param targetCalendarName the target calendar name
   * @param targetDateTime     the target start datetime in target timezone
   * @throws IllegalArgumentException if calendars don't exist or event not found
   */
  void copyEvent(String sourceCalendarName, String eventSubject,
                 LocalDateTime sourceDateTime, String targetCalendarName,
                 LocalDateTime targetDateTime) throws IllegalArgumentException;

  /**
   * Copies all events on a specific date from source to target calendar.
   * Times remain the same but are converted to target calendar's timezone.
   *
   * @param sourceCalendarName the source calendar name
   * @param sourceDate         the date to copy events from
   * @param targetCalendarName the target calendar name
   * @param targetDate         the target date
   * @return the number of events copied
   * @throws IllegalArgumentException if calendars don't exist or dates are invalid
   */
  int copyEventsOnDate(String sourceCalendarName, LocalDate sourceDate,
                       String targetCalendarName, LocalDate targetDate)
      throws IllegalArgumentException;

  /**
   * Copies all events in a date range from source to target calendar.
   * Only events that overlap with the specified range are copied.
   * The range endpoints are inclusive.
   *
   * @param sourceCalendarName the source calendar name
   * @param sourceStartDate    the start date of the range
   * @param sourceEndDate      the end date of the range (inclusive)
   * @param targetCalendarName the target calendar name
   * @param targetStartDate    the target start date
   * @return the number of events copied
   * @throws IllegalArgumentException if calendars don't exist or dates are invalid
   */
  int copyEventsBetweenDates(String sourceCalendarName, LocalDate sourceStartDate,
                             LocalDate sourceEndDate, String targetCalendarName,
                             LocalDate targetStartDate) throws IllegalArgumentException;

  /**
   * Gets all events in a calendar with the given name.
   *
   * @param calendarName the name of the calendar to get events from.
   * @return a list of events.
   * @throws IllegalArgumentException if calendarName is null or invalid.
   */
  NavigableSet<Event> getAllSortedEvents(String calendarName);

  /**
   * Gets all calendar names that have been created.
   * Returns an empty list if no calendars exist.
   * Useful for populating calendar selector dropdowns in the GUI.
   *
   * @return list of all calendar names
   */
  List<String> getAllCalendarNames();
}
