package controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import viewmodel.EventViewModel;

/**
 * Features interface defining all callbacks for the calendar GUI.
 * The controller implements this interface and the view uses it
 * to communicate user actions without holding a direct controller reference.
 */
public interface CalendarFeatures {

  /**
   * Creates a new single event with specific start and end times.
   * Called when user confirms event creation in CreateEventDialog.
   *
   * @param subject the event subject/title
   * @param start   the start date and time
   * @param end     the end date and time
   * @throws IllegalArgumentException if validation fails or event already exists
   * @throws IllegalStateException    if no calendar is selected
   */
  void createEvent(String subject, LocalDateTime start, LocalDateTime end);

  /**
   * Creates a new all-day event (8:00 AM - 5:00 PM).
   * Called when user selects "All-Day Event" checkbox in CreateEventDialog.
   *
   * @param subject the event subject/title
   * @param date    the date for the event
   * @throws IllegalArgumentException if validation fails or event already exists
   * @throws IllegalStateException    if no calendar is selected
   */
  void createAllDayEvent(String subject, LocalDate date);

  /**
   * Creates a recurring event series with a specific count.
   * Called when user selects "Recurring Event" with count termination.
   *
   * @param subject    the event subject/title
   * @param start      the start date and time
   * @param end        the end date and time
   * @param repeatDays the days of the week to repeat on (M, T, W, R, F, S, U)
   * @param count      the number of occurrences
   * @throws IllegalArgumentException if validation fails or any event already exists
   * @throws IllegalStateException    if no calendar is selected
   */
  void createRecurringEventByCount(String subject, LocalDateTime start,
                                   LocalDateTime end, Set<DayOfWeek> repeatDays,
                                   int count);

  /**
   * Creates a recurring event series until a specific date.
   * Called when user selects "Recurring Event" with date termination.
   *
   * @param subject    the event subject/title
   * @param start      the start date and time
   * @param end        the end date and time
   * @param repeatDays the days of the week to repeat on
   * @param untilDate  the date to repeat until (inclusive)
   * @throws IllegalArgumentException if validation fails or any event already exists
   * @throws IllegalStateException    if no calendar is selected
   */
  void createRecurringEventUntilDate(String subject, LocalDateTime start,
                                     LocalDateTime end, Set<DayOfWeek> repeatDays,
                                     LocalDate untilDate);

  /**
   * Creates an all-day recurring event series with a specific count.
   * Called when user combines "All-Day Event" and "Recurring Event" with count.
   *
   * @param subject    the event subject/title
   * @param date       the date for the first occurrence
   * @param repeatDays the days of the week to repeat on
   * @param count      the number of occurrences
   * @throws IllegalArgumentException if validation fails or any event already exists
   * @throws IllegalStateException    if no calendar is selected
   */
  void createAllDayRecurringEventByCount(String subject, LocalDate date,
                                         Set<DayOfWeek> repeatDays, int count);

  /**
   * Creates an all-day recurring event series until a specific date.
   * Called when user combines "All-Day Event" and "Recurring Event" with date.
   *
   * @param subject    the event subject/title
   * @param date       the date for the first occurrence
   * @param repeatDays the days of the week to repeat on
   * @param untilDate  the date to repeat until (inclusive)
   * @throws IllegalArgumentException if validation fails or any event already exists
   * @throws IllegalStateException    if no calendar is selected
   */
  void createAllDayRecurringEventUntilDate(String subject, LocalDate date,
                                           Set<DayOfWeek> repeatDays,
                                           LocalDate untilDate);

  /**
   * Edits a single event instance.
   * Called when user selects "Edit Event" scope in EditEventDialog.
   * Event is identified by subject, start datetime, and end datetime.
   *
   * @param subject  the event subject (for identification)
   * @param start    the event start datetime (for identification)
   * @param end      the event end datetime (for identification)
   * @param property the property to edit (e.g., "subject", "start", "end")
   * @param newValue the new value for the property
   * @throws IllegalArgumentException if event not found or validation fails
   * @throws IllegalStateException    if no calendar is selected
   */
  void editSingleEvent(String subject, LocalDateTime start, LocalDateTime end,
                       String property, String newValue);

  /**
   * Edits an event and all future events in its series.
   * Called when user selects "Forward" scope in EditEventDialog.
   * May cause series split if editing time properties.
   *
   * @param subject  the event subject
   * @param start    the event start datetime (identifies which event in series)
   * @param property the property to edit
   * @param newValue the new value
   * @throws IllegalArgumentException if event not found or validation fails
   * @throws IllegalStateException    if no calendar is selected
   */
  void editEventsForward(String subject, LocalDateTime start,
                         String property, String newValue);

  /**
   * Edits all events in a series.
   * Called when user selects "Series" scope in EditEventDialog.
   *
   * @param subject  the event subject
   * @param start    the start datetime of any event in the series
   * @param property the property to edit
   * @param newValue the new value
   * @throws IllegalArgumentException if event not found or validation fails
   * @throws IllegalStateException    if no calendar is selected
   */
  void editEntireSeries(String subject, LocalDateTime start,
                        String property, String newValue);

  /**
   * Gets all events on a specific date for display.
   * Called by EventListPanel and view panels to populate event lists.
   * Returns EventViewModels, not Event objects, to prevent model leakage.
   *
   * @param date the date to query
   * @return list of EventViewModels on that date, sorted by start time
   */
  List<EventViewModel> getEventsOnDate(LocalDate date);

  /**
   * Gets all events in a date/time range for display.
   * Called by WeekViewPanel and DayViewPanel to show events in time range.
   * Returns EventViewModels, not Event objects.
   *
   * @param start the start of the range
   * @param end   the end of the range
   * @return list of EventViewModels in the range, sorted by start time
   */
  List<EventViewModel> getEventsInRange(LocalDateTime start, LocalDateTime end);

  /**
   * Searches for events by subject in the active calendar.
   * Called when user types in search box or clicks search button.
   * Performs case-insensitive partial matching on event subjects.
   * Returns events sorted by start time.
   *
   * @param searchQuery the subject text to search for (partial match)
   * @return list of matching EventViewModels, sorted by start time
   */
  List<EventViewModel> searchEvents(String searchQuery);

  /**
   * Creates a new calendar with the given name and timezone.
   * Called when user confirms new calendar creation in CreateCalendarDialog.
   *
   * @param name     the calendar name (must be unique)
   * @param timezone the timezone in IANA format (e.g., "America/New_York")
   * @throws IllegalArgumentException if name already exists or timezone is invalid
   */
  void createCalendar(String name, String timezone);

  /**
   * Switches to a different calendar.
   * Called when user selects a calendar from CalendarSelectorPanel dropdown.
   * Sets the specified calendar as the active calendar.
   *
   * @param name the name of the calendar to switch to
   * @throws IllegalArgumentException if calendar doesn't exist
   */
  void switchToCalendar(String name);

  /**
   * Gets all calendar names.
   * Called by CalendarSelectorPanel to populate dropdown list.
   *
   * @return list of all calendar names, sorted alphabetically
   */
  List<String> getAllCalendarNames();

  /**
   * Gets the name of the currently active calendar.
   * Called by CalendarSelectorPanel to show selected calendar.
   *
   * @return the active calendar name, or null if none selected
   */
  String getActiveCalendarName();

  /**
   * Gets the timezone of the currently active calendar.
   * Called by GUI to display current timezone information.
   *
   * @return the timezone as a string (IANA format), or null if none selected
   */
  String getActiveCalendarTimezone();
}
