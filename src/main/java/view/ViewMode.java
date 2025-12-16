package view;

/**
 * Enumeration representing the different view modes available in the calendar GUI.
 * Each mode provides a different perspective on the calendar data.
 */
public enum ViewMode {
  /**
   * Month view - displays a full month grid showing all days.
   * Users can see the entire month at a glance with event indicators on each day.
   */
  MONTH,

  /**
   * Week view - displays a 7-day week with hourly time slots.
   * Users can see detailed scheduling across a week with precise timing.
   */
  WEEK,

  /**
   * Day view - displays a single day with detailed hourly time slots.
   * Users can see all events for one day with full details and precise timing.
   */
  DAY
}
