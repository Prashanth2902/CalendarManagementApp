package controller.testing;

import controller.CalendarFeatures;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import viewmodel.EventViewModel;

/**
 * Mock GUI Controller for testing view classes.
 * Logs all method calls and allows injection of return values.
 * Follows the same pattern as MockCalendarImpl and MockCalendarManagerImpl.
 */
public class MockCalendarGuiController implements CalendarFeatures {
  private final Appendable log;

  /**
   * Constructor for MockCalendarGuiController.
   *
   * @param log Appendable to log method calls for verification in tests
   */
  public MockCalendarGuiController(Appendable log) {
    this.log = Objects.requireNonNull(log);
  }


  @Override
  public void createEvent(String subject, LocalDateTime start, LocalDateTime end) {
    try {
      log.append("createEvent(").append(subject).append(", ")
          .append(start.toString()).append(", ")
          .append(end.toString()).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void createAllDayEvent(String subject, LocalDate date) {
    try {
      log.append("createAllDayEvent(").append(subject)
          .append(", ").append(date.toString()).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void createRecurringEventByCount(String subject, LocalDateTime start,
                                          LocalDateTime end, Set<DayOfWeek> repeatDays,
                                          int count) {
    try {
      log.append("createRecurringEventByCount(").append(subject)
          .append(", ").append(start.toString())
          .append(", ").append(end.toString())
          .append(", ").append(repeatDays.toString())
          .append(", count=").append(String.valueOf(count)).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void createRecurringEventUntilDate(String subject, LocalDateTime start,
                                            LocalDateTime end, Set<DayOfWeek> repeatDays,
                                            LocalDate untilDate) {
    try {
      log.append("createRecurringEventUntilDate(").append(subject)
          .append(", ").append(start.toString())
          .append(", ").append(end.toString())
          .append(", ").append(repeatDays.toString())
          .append(", until=").append(untilDate.toString()).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void createAllDayRecurringEventByCount(String subject, LocalDate date,
                                                Set<DayOfWeek> repeatDays, int count) {
    try {
      log.append("createAllDayRecurringEventByCount(").append(subject)
          .append(", ").append(date.toString())
          .append(", ").append(repeatDays.toString())
          .append(", count=").append(String.valueOf(count)).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void createAllDayRecurringEventUntilDate(String subject, LocalDate date,
                                                  Set<DayOfWeek> repeatDays,
                                                  LocalDate untilDate) {
    try {
      log.append("createAllDayRecurringEventUntilDate(").append(subject)
          .append(", ").append(date.toString())
          .append(", ").append(repeatDays.toString())
          .append(", until=").append(untilDate.toString()).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void editSingleEvent(String subject, LocalDateTime start, LocalDateTime end,
                              String property, String newValue) {
    try {
      log.append("editSingleEvent(").append(subject).append(", ")
          .append(start.toString()).append(", ")
          .append(end.toString()).append(", ")
          .append(property).append("=").append(newValue).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void editEventsForward(String subject, LocalDateTime start,
                                String property, String newValue) {
    try {
      log.append("editEventsForward(").append(subject).append(", ")
          .append(start.toString()).append(", ")
          .append(property).append("=").append(newValue).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void editEntireSeries(String subject, LocalDateTime start,
                               String property, String newValue) {
    try {
      log.append("editEntireSeries(").append(subject).append(", ")
          .append(start.toString()).append(", ")
          .append(property).append("=").append(newValue).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public List<EventViewModel> getEventsOnDate(LocalDate date) {
    try {
      log.append("getEventsOnDate(").append(date.toString()).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
    return List.of();
  }

  @Override
  public List<EventViewModel> getEventsInRange(LocalDateTime start, LocalDateTime end) {
    try {
      log.append("getEventsInRange(").append(start.toString())
          .append(", ").append(end.toString()).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
    return List.of();
  }

  @Override
  public void createCalendar(String name, String timezone) {
    try {
      log.append("createCalendar(").append(name)
          .append(", ").append(timezone).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void switchToCalendar(String name) {
    try {
      log.append("switchToCalendar(").append(name).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public List<String> getAllCalendarNames() {
    try {
      log.append("getAllCalendarNames()");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
    return List.of();
  }

  @Override
  public String getActiveCalendarName() {
    try {
      log.append("getActiveCalendarName()");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
    return "";
  }

  @Override
  public String getActiveCalendarTimezone() {
    try {
      log.append("getActiveCalendarTimezone()");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
    return "";
  }

  @Override
  public List<EventViewModel> searchEvents(String searchQuery) {
    try {
      log.append("searchEvents(").append(searchQuery).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
    return List.of();
  }
}
