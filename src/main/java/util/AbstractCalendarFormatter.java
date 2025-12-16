package util;

import java.util.List;
import model.Event;

/**
 * Abstract base class for calendar formatters.
 * Provides common functionality for formatting events and handling null/empty values.
 * Uses Template Method pattern - subclasses implement format-specific details.
 */
public abstract class AbstractCalendarFormatter implements CalendarFormatter {

  @Override
  public String format(List<Event> events) {
    validateEventsList(events);

    StringBuilder output = new StringBuilder();

    appendHeader(output);
    appendEvents(output, events);
    appendFooter(output);

    return output.toString();
  }

  /**
   * Validates that the events list is not null.
   *
   * @param events the events list to validate
   * @throws IllegalArgumentException if events is null
   */
  protected void validateEventsList(List<Event> events) {
    if (events == null) {
      throw new IllegalArgumentException("Events list cannot be null");
    }
  }

  /**
   * Validates that an individual event is not null.
   *
   * @param event the event to validate
   * @throws IllegalArgumentException if event is null
   */
  protected void validateEvent(Event event) {
    if (event == null) {
      throw new IllegalArgumentException("Event cannot be null");
    }
  }

  /**
   * Checks if a string is null or empty.
   *
   * @param text the text to check
   * @return true if null or empty, false otherwise
   */
  protected boolean isNullOrEmpty(String text) {
    return text == null || text.isEmpty();
  }

  /**
   * Appends the header/preamble for this format.
   * For CSV: column headers
   * For iCal: VCALENDAR BEGIN and metadata
   *
   * @param output the StringBuilder to append to
   */
  protected abstract void appendHeader(StringBuilder output);

  /**
   * Appends all events in the format-specific representation.
   * For CSV: rows
   * For iCal: VEVENT blocks
   *
   * @param output the StringBuilder to append to
   * @param events the list of events to format
   */
  protected abstract void appendEvents(StringBuilder output, List<Event> events);

  /**
   * Appends the footer/closing for this format.
   * This is a hook method with a default empty implementation.
   * Override this method only if your format requires a footer.
   * For CSV: no footer needed (uses default)
   * For iCal: END:VCALENDAR (overridden)
   *
   * @param output the StringBuilder to append to
   */
  protected void appendFooter(StringBuilder output) {

  }

  /**
   * Formats a single event in the format-specific representation.
   * This is called by appendEvents() for each event.
   *
   * @param event the event to format
   * @return formatted string representation of the event
   */
  protected abstract String formatEvent(Event event);
}
