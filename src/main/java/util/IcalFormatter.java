package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import model.Event;

/**
 * Utility class for formatting calendar events into iCalendar (iCal/ics) format.
 * Implements the RFC 5545 specification for iCalendar format.
 * Handles proper date/time formatting, text escaping, and iCal structure generation.
 * Compatible with Google Calendar and other iCalendar-compliant applications.
 * Extends AbstractCalendarFormatter for common functionality.
 */
public class IcalFormatter extends AbstractCalendarFormatter {

  private static final DateTimeFormatter ICAL_DATETIME_FORMAT =
      DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
  private static final DateTimeFormatter ICAL_DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyyMMdd");
  private static final String LINE_BREAK = "\r\n";

  @Override
  protected void appendHeader(StringBuilder output) {
    output.append("BEGIN:VCALENDAR").append(LINE_BREAK);
    output.append("VERSION:2.0").append(LINE_BREAK);
    output.append("PRODID:-//Calendar Application//EN").append(LINE_BREAK);
    output.append("CALSCALE:GREGORIAN").append(LINE_BREAK);
    output.append("METHOD:PUBLISH").append(LINE_BREAK);
  }

  @Override
  protected void appendEvents(StringBuilder output, List<Event> events) {
    for (Event event : events) {
      output.append(formatEvent(event));
    }
  }

  @Override
  protected void appendFooter(StringBuilder output) {
    output.append("END:VCALENDAR").append(LINE_BREAK);
  }

  @Override
  protected String formatEvent(Event event) {
    validateEvent(event);

    StringBuilder vevent = new StringBuilder();

    vevent.append("BEGIN:VEVENT").append(LINE_BREAK);

    vevent.append("UID:").append(event.getEventId()).append(LINE_BREAK);

    vevent.append("DTSTAMP:").append(formatDateTimeUtc(LocalDateTime.now()))
        .append(LINE_BREAK);

    if (event.isAllDay()) {
      vevent.append("DTSTART;VALUE=DATE:")
          .append(formatDate(event.getStartDate()))
          .append(LINE_BREAK);
      vevent.append("DTEND;VALUE=DATE:")
          .append(formatDate(event.getEndDate().plusDays(1)))
          .append(LINE_BREAK);
    } else {
      vevent.append("DTSTART:").append(formatDateTime(event.getStartDateTime()))
          .append(LINE_BREAK);
      vevent.append("DTEND:").append(formatDateTime(event.getEndDateTime()))
          .append(LINE_BREAK);
    }

    vevent.append("SUMMARY:").append(escapeText(event.getSubject()))
        .append(LINE_BREAK);

    if (!isNullOrEmpty(event.getDescription())) {
      vevent.append("DESCRIPTION:").append(escapeText(event.getDescription()))
          .append(LINE_BREAK);
    }

    if (!isNullOrEmpty(event.getLocation())) {
      vevent.append("LOCATION:").append(escapeText(event.getLocation()))
          .append(LINE_BREAK);
    }

    if (event.getStatus() != null) {
      vevent.append("STATUS:").append(event.getStatus().getStatusName().toUpperCase())
          .append(LINE_BREAK);
    }

    vevent.append("END:VEVENT").append(LINE_BREAK);

    return vevent.toString();
  }

  /**
   * Formats a LocalDateTime to iCalendar DATETIME format (YYYYMMDDTHHmmss).
   *
   * @param dateTime the datetime to format
   * @return formatted datetime string
   */
  private String formatDateTime(LocalDateTime dateTime) {
    return dateTime.format(ICAL_DATETIME_FORMAT);
  }

  /**
   * Formats a LocalDateTime to iCalendar UTC DATETIME format.
   * Used for DTSTAMP field.
   *
   * @param dateTime the datetime to format
   * @return formatted datetime string with Z suffix
   */
  private String formatDateTimeUtc(LocalDateTime dateTime) {
    return dateTime.format(ICAL_DATETIME_FORMAT) + "Z";
  }

  /**
   * Formats a LocalDate to iCalendar DATE format (YYYYMMDD).
   *
   * @param date the date to format
   * @return formatted date string
   */
  private String formatDate(java.time.LocalDate date) {
    return date.format(ICAL_DATE_FORMAT);
  }

  /**
   * Escapes text for iCalendar format.
   * Escapes special characters according to RFC 5545.
   *
   * @param text the text to escape
   * @return escaped text safe for iCalendar format
   */
  private String escapeText(String text) {
    if (isNullOrEmpty(text)) {
      return "";
    }

    return text
        .replace("\\", "\\\\")
        .replace(";", "\\;")
        .replace(",", "\\,")
        .replace("\r\n", "\\n")
        .replace("\n", "\\n")
        .replace("\r", "");
  }
}
