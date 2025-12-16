package util;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Event;

/**
 * Utility class responsible for exporting calendar events to various file formats.
 * Handles format detection based on file extension and delegates to appropriate formatters.
 * Supports CSV and iCalendar (iCal) formats.
 */
public class CalendarExporter {
  private final Map<String, CalendarFormatter> formatters;
  private final FileSystemUtils fileSystemUtils;

  /**
   * Creates a new CalendarExporter with all supported formatters.
   */
  public CalendarExporter() {
    this.formatters = new HashMap<>();
    this.fileSystemUtils = new FileSystemUtils();

    formatters.put("csv", new CsvFormatter());
    formatters.put("ics", new IcalFormatter());
    formatters.put("ical", new IcalFormatter());
  }

  /**
   * Exports calendar events to a file in the format determined by file extension.
   * Supported formats: .csv, .ics, .ical
   *
   * @param events   the list of events to export
   * @param filename the filename with extension
   * @return the absolute file path where the calendar was exported
   * @throws IOException              if the file cannot be written
   * @throws IllegalArgumentException if filename is invalid or format unsupported
   */
  public String export(List<Event> events, String filename) throws IOException {
    if (filename == null || filename.trim().isEmpty()) {
      throw new IllegalArgumentException("Filename cannot be null or empty");
    }
    if (events == null) {
      throw new IllegalArgumentException("Events list cannot be null");
    }

    String extension = getFileExtension(filename);
    if (extension == null) {
      throw new IllegalArgumentException("Filename must have an extension (.csv, .ics, or .ical)");
    }

    CalendarFormatter formatter = formatters.get(extension.toLowerCase());
    if (formatter == null) {
      throw new IllegalArgumentException("Unsupported file format: ." + extension
          + ". Supported formats: .csv, .ics, .ical");
    }

    String content = formatter.format(events);
    return fileSystemUtils.writeToFile(filename, content);
  }

  /**
   * Extracts the file extension from a filename.
   *
   * @param filename the filename
   * @return the extension without the dot, or null if no extension
   */
  private String getFileExtension(String filename) {
    int lastDot = filename.lastIndexOf('.');
    if (lastDot > 0 && lastDot < filename.length() - 1) {
      return filename.substring(lastDot + 1);
    }
    return null;
  }
}
