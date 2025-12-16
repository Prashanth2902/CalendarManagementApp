package util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import model.Event;

/**
 * Utility class for formatting calendar events into CSV format compatible with Google Calendar.
 * Handles date/time formatting, field escaping, and proper CSV structure generation.
 * Extends AbstractCalendarFormatter for common functionality.
 */
public class CsvFormatter extends AbstractCalendarFormatter {

  @Override
  protected void appendHeader(StringBuilder output) {
    output.append("Subject,Start Date,Start Time,End Date,End Time,")
        .append("All Day Event,Description,Location,Private")
        .append("\n");
  }

  @Override
  protected void appendEvents(StringBuilder output, List<Event> events) {
    for (Event event : events) {
      output.append(formatEvent(event)).append("\n");
    }
  }

  @Override
  protected String formatEvent(Event event) {
    validateEvent(event);

    StringBuilder row = new StringBuilder();

    row.append(escapeField(event.getSubject())).append(",");
    row.append(formatDate(event.getStartDate())).append(",");

    if (event.isAllDay()) {
      row.append(",");
    } else {
      row.append(formatTime(event.getStartTime())).append(",");
    }

    row.append(formatDate(event.getEndDate())).append(",");

    if (event.isAllDay()) {
      row.append(",");
    } else {
      row.append(formatTime(event.getEndTime())).append(",");
    }

    row.append(event.isAllDay() ? "True" : "False").append(",");
    row.append(escapeField(event.getDescription())).append(",");
    row.append(escapeField(event.getLocation())).append(",");
    row.append(event.getStatus() != null ? event.getStatus().getStatusName() : "");

    return row.toString();
  }

  /**
   * Formats a LocalDate into MM/DD/YYYY format for CSV output.
   *
   * @param date the date to format
   * @return formatted date string
   */
  private String formatDate(LocalDate date) {
    return String.format("%02d/%02d/%04d",
        date.getMonthValue(),
        date.getDayOfMonth(),
        date.getYear());
  }

  /**
   * Formats a LocalTime into 12-hour format with AM/PM for CSV output.
   * Handles special cases like midnight (12:00 AM) and noon (12:00 PM).
   *
   * @param time the time to format
   * @return formatted time string in hh:mm AM/PM format
   */
  private String formatTime(LocalTime time) {
    int hour24 = time.getHour();
    int minute = time.getMinute();

    String amPm = hour24 >= 12 ? "PM" : "AM";

    int hour12 = hour24 % 12;
    if (hour12 == 0) {
      hour12 = 12;
    }

    return String.format("%02d:%02d %s", hour12, minute, amPm);
  }

  /**
   * Escapes a field value for CSV format.
   * Wraps the field in quotes if it contains special characters.
   * Doubles any quotes within the field value for proper CSV escaping.
   *
   * @param field the field value to escape (can be null or empty)
   * @return escaped and quoted field if needed, or empty string if null/empty
   */
  private String escapeField(String field) {
    if (isNullOrEmpty(field)) {
      return "";
    }

    boolean needsQuotes = field.contains(",")
        || field.contains("\"")
        || field.contains("\n")
        || field.contains("\r");

    if (!needsQuotes) {
      return field;
    }

    String escaped = field.replace("\"", "\"\"");
    return "\"" + escaped + "\"";
  }
}
