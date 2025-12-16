package dto;

import controller.command.EventCommand;
import java.io.IOException;
import java.util.List;
import model.Calendar;
import model.Event;
import util.CalendarExporter;

/**
 * Represents a parsed export command with extracted filename.
 * Implements EventCommand to encapsulate execution logic.
 * Handles the export operation by retrieving events from the model
 * and delegating to CalendarExporter utility for file I/O.
 * This keeps I/O operations out of the model layer.
 */
public final class ParsedExportCommand implements EventCommand {
  private final String filename;
  private final CalendarExporter exporter;

  /**
   * Creates a parsed export command.
   *
   * @param filename the filename to export to (supports .csv, .ics, .ical)
   */
  public ParsedExportCommand(String filename) {
    this.filename = filename;
    this.exporter = new CalendarExporter();
  }

  /**
   * Executes the export command and returns the absolute path of the exported file.
   * Gets events from the model and uses CalendarExporter for file I/O.
   *
   * @param model the calendar model to operate on
   * @return message with the absolute path of the exported file
   * @throws IllegalArgumentException if the command cannot be executed
   */
  @Override
  public String execute(Calendar model) {
    try {
      String warningMessage = "";
      if (model.getEventCount() == 0) {
        warningMessage = "Warning: Calendar is empty, creating empty file.\n";
      }

      // Get events from model (read-only operation, appropriate for model)
      List<Event> events = model.getAllEvents();

      // Use exporter utility for I/O operation (keeps I/O out of model)
      String absolutePath = exporter.export(events, filename);

      return warningMessage + "Calendar exported to: " + absolutePath + "\n\n";
    } catch (IOException e) {
      throw new IllegalArgumentException("Failed to export calendar: " + e.getMessage(), e);
    }
  }

  public String getFilename() {
    return filename;
  }
}
