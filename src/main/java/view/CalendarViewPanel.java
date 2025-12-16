package view;

import controller.CalendarFeatures;
import java.time.LocalDate;
import java.time.LocalTime;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import viewmodel.EventViewModel;

/**
 * Abstract base class for all calendar view panels (Month, Week, Day).
 * Provides common structure and defines the contract that all view panels must follow.
 * Each concrete view panel will implement its own rendering and interaction logic.
 * Uses the Features callback pattern for communication with the controller.
 */
public abstract class CalendarViewPanel extends JPanel {

  /**
   * Reference to the controller features for accessing calendar data.
   * Protected so subclasses can use it to query events and calendar information.
   * Set via addFeatures() after construction.
   */
  protected CalendarFeatures features;

  /**
   * The focus date for this view.
   * - Month view: any date in the month being displayed
   * - Week view: any date in the week being displayed
   * - Day view: shows this specific day
   */
  protected LocalDate focusDate;

  /**
   * Constructor for CalendarViewPanel.
   * Does not take features - they are provided via addFeatures().
   */
  protected CalendarViewPanel() {
    this.focusDate = LocalDate.now(); // Default to today
  }

  /**
   * Sets up feature callbacks for this panel.
   * Called by parent view after construction.
   * Subclasses should override and call super.addFeatures() first,
   * then perform any initialization that requires features.
   *
   * @param features the features callback interface
   */
  public void addFeatures(CalendarFeatures features) {
    this.features = features;
  }

  /**
   * Refreshes the view panel with current data from the controller.
   * Each view panel implements this differently based on what it displays:
   * - Month view: redraws the month grid with event indicators
   * - Week view: redraws the week grid with time-positioned events
   * - Day view: redraws the day's time slots with detailed events
   * This method should query the controller for updated event data and
   * update all UI components to reflect the current state.
   */
  public abstract void refresh();

  /**
   * Sets the focus date for this view and refreshes the display.
   * The focus date determines what time period is shown:
   * - Month view: shows the month containing this date
   * - Week view: shows the week containing this date
   * - Day view: shows this specific day
   *
   * @param date the date to focus on (must not be null)
   * @throws IllegalArgumentException if date is null
   */
  public abstract void setFocusDate(LocalDate date);

  /**
   * Gets the current focus date.
   *
   * @return the current focus date
   */
  public LocalDate getFocusDate() {
    return focusDate;
  }


  /**
   * Start hour for time grid (midnight).
   */
  protected static final int START_HOUR = 0;

  /**
   * End hour for time grid (11:59 PM).
   */
  protected static final int END_HOUR = 24;


  /**
   * Converts a time to Y pixel position based on hour height.
   * Used by time-based views (Day, Week) to position events vertically.
   *
   * @param time       the time to convert
   * @param hourHeight pixels per hour (may differ between views)
   * @return Y pixel position from top
   */
  protected int timeToPixels(LocalTime time, int hourHeight) {
    int hour = time.getHour();
    int minute = time.getMinute();
    return (hour * hourHeight) + (int) ((minute / 60.0) * hourHeight);
  }

  /**
   * Calculates height in pixels for an event duration.
   * Used to size event blocks based on start and end times.
   *
   * @param start      event start time
   * @param end        event end time
   * @param hourHeight pixels per hour
   * @return height in pixels
   */
  protected int calculateEventHeight(LocalTime start, LocalTime end, int hourHeight) {
    int startY = timeToPixels(start, hourHeight);
    int endY = timeToPixels(end, hourHeight);
    return endY - startY;
  }

  /**
   * Scrolls a scroll pane to show a specific time.
   * Centers the time in view with slight offset for better visibility.
   *
   * @param time       the time to scroll to
   * @param scrollPane the scroll pane to scroll
   * @param hourHeight pixels per hour
   */
  protected void scrollToTime(LocalTime time, JScrollPane scrollPane, int hourHeight) {
    int y = timeToPixels(time, hourHeight) - 100; // Offset to center
    scrollPane.getVerticalScrollBar().setValue(Math.max(0, y));
  }

  /**
   * Event click handler that opens the event details dialog.
   * Can be called by any subclass when an event is clicked.
   * Opens ViewEventDetailsDialog to display full event information.
   *
   * @param event      the clicked event
   * @param parentView the parent CalendarGuiView (needed to open dialog)
   */
  protected void handleEventClick(EventViewModel event, view.CalendarGuiView parentView) {
    view.swing.ViewEventDetailsDialog detailsDialog =
        new view.swing.ViewEventDetailsDialog(parentView, features, event);
    detailsDialog.setVisible(true);
  }
}
