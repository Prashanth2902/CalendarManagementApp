package model.testing;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.NavigableSet;
import java.util.Objects;
import model.CalendarManager;
import model.Event;
import model.TimezoneCalendar;
import model.TimezoneCalendarImpl;

/**
 * Mock Calendar Manager class created for testing.
 */
public class MockCalendarManagerImpl implements CalendarManager {
  private final Appendable log;

  /**
   * Constructor of the class.
   *
   * @param log Appendable for logging.
   */
  public MockCalendarManagerImpl(Appendable log) {
    this.log = Objects.requireNonNull(log);
  }

  @Override
  public void createCalendar(String name, String timezone) throws IllegalArgumentException {
    try {
      log.append("createCalendar()");
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  public void editCalendar(String name, String property, String newValue)
      throws IllegalArgumentException {
    try {
      log.append("editCalendar()");
    } catch (IOException e) {
      throw new IllegalStateException();
    }
  }

  @Override
  public TimezoneCalendar useCalendar(String name) throws IllegalArgumentException {
    try {
      log.append("useCalendar()");
    } catch (IOException e) {
      throw new IllegalStateException();
    }
    return new TimezoneCalendarImpl("Default", ZoneId.systemDefault());
  }

  @Override
  public void copyEvent(String sourceCalendarName, String eventSubject,
                        LocalDateTime sourceDateTime, String targetCalendarName,
                        LocalDateTime targetDateTime) throws IllegalArgumentException {
    try {
      log.append("copyEvent()");
    } catch (IOException e) {
      throw new IllegalStateException();
    }
  }

  @Override
  public int copyEventsOnDate(String sourceCalendarName, LocalDate sourceDate,
                              String targetCalendarName, LocalDate targetDate)
      throws IllegalArgumentException {
    try {
      log.append("copyEventsOnDate()");
    } catch (IOException e) {
      throw new IllegalStateException();
    }
    return 0;
  }

  @Override
  public int copyEventsBetweenDates(String sourceCalendarName, LocalDate sourceStartDate,
                                    LocalDate sourceEndDate, String targetCalendarName,
                                    LocalDate targetStartDate) throws IllegalArgumentException {
    try {
      log.append("copyEventsBetweenDates()");
    } catch (IOException e) {
      throw new IllegalStateException();
    }
    return 0;
  }

  @Override
  public NavigableSet<Event> getAllSortedEvents(String calendarName) {
    return null;
  }

  @Override
  public List<String> getAllCalendarNames() {
    return List.of();
  }

}
