package view;

import java.io.IOException;

/**
 * Implementation of the CalendarView interface that outputs messages to an Appendable.
 * Provides a flexible output mechanism that can write to various destinations
 * such as System.out, StringBuilder, or file writers.
 */
public class CalendarViewImpl implements CalendarView {
  private final Appendable out;

  /**
   * Constructs a new CalendarViewImpl with the specified output destination.
   *
   * @param out the Appendable to write output to (e.g., System.out, StringBuilder)
   * @throws IllegalArgumentException if out is null
   */
  public CalendarViewImpl(Appendable out) {
    if (out == null) {
      throw new IllegalArgumentException("View cannot be null or print stream cannot be null.");
    }
    this.out = out;
  }

  private void write(String message) {
    try {
      out.append(message);
    } catch (IOException e) {
      throw new IllegalStateException("Cannot write to output stream.", e);
    }
  }

  @Override
  public void renderMessage(String message) {
    write(message);
  }
}
