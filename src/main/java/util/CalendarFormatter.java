package util;

import java.util.List;
import model.Event;

/**
 * Interface for formatting calendar events into various export formats.
 * Implementations include CSV and iCalendar (iCal/ics) formats.
 * Each formatter is responsible for converting a list of events into
 * a properly formatted string representation for that format.
 */
public interface CalendarFormatter {

  /**
   * Formats a list of events into a string representation.
   * The specific format depends on the implementation (CSV, iCal, etc.).
   *
   * @param events the list of events to format (cannot be null)
   * @return a formatted string ready to be written to a file
   * @throws IllegalArgumentException if events list is null
   */
  String format(List<Event> events);
}
