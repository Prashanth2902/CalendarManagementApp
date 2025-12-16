package model.testing;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import model.Calendar;
import model.Event;

/**
 * Mock Calendar Model class to test controller converage.
 */
public class MockCalendarImpl implements Calendar {
  private final Appendable log;
  private List<Event> eventsToReturn = List.of();
  private List<Event> eventsToRange = List.of();

  /**
   * Mock calendar constructor.
   *
   * @param log Appendable to add logs to verify in tests.
   */
  public MockCalendarImpl(Appendable log) {
    this.log = Objects.requireNonNull(log);
  }

  public void setEventsToReturn(List<Event> events) {
    this.eventsToReturn = events;
  }

  public void setEventsToRange(List<Event> events) {
    this.eventsToRange = events;
  }

  @Override
  public List<Event> getAllEvents() {
    try {
      log.append("getAllEvents()");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
    return eventsToReturn;
  }

  @Override
  public int getEventCount() {
    try {
      log.append("getEventCount()").append(System.lineSeparator(), 1, 1);
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
    return 0;
  }

  @Override
  public void createEvent(String subject, LocalDateTime startDateTime, LocalDateTime endDateTime) {
    try {
      log.append("createEvent(").append(subject).append(", ").append(startDateTime.toString())
          .append(", ").append(endDateTime.toString()).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void createAllDayEvent(String subject, LocalDate date) {
    try {
      log.append("createAllDayEvent(").append(subject).append(", ").append(date.toString())
          .append(")").append(System.lineSeparator());
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void createEventSeriesRepeatTimesN(String subject, LocalDateTime startDateTime,
                                            LocalDateTime endDateTime, Set<DayOfWeek> repeatDays,
                                            int repeatN) {
    try {
      log.append("createEventSeriesRepeatTimesN(").append(subject).append(", ")
          .append(startDateTime.toString()).append(", ").append(endDateTime.toString()).append(", ")
          .append(repeatDays.toString()).append(", ").append(Integer.toString(repeatN)).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void createAllDayEventSeriesRepeatTimesN(String subject, LocalDate date,
                                                  Set<DayOfWeek> repeatDays, int repeatN) {
    try {
      log.append("createAllDayEventSeriesRepeatTimesN(").append(subject).append(", ")
          .append(date.toString()).append(", ").append(repeatDays.toString()).append(", ")
          .append(Integer.toString(repeatN)).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void createEventSeriesUntilDate(String subject, LocalDateTime startDateTime,
                                         LocalDateTime endDateTime, Set<DayOfWeek> repeatDays,
                                         LocalDate untilDate) {
    try {
      log.append("createEventSeriesUntilDate(").append(subject).append(", ")
          .append(startDateTime.toString()).append(", ").append(endDateTime.toString()).append(", ")
          .append(repeatDays.toString()).append(", ").append(untilDate.toString()).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void createAllDayEventSeriesUntilDate(String subject, LocalDate date,
                                               Set<DayOfWeek> repeatDays, LocalDate untilDate) {
    try {
      log.append("createAllDayEventSeriesUntilDate(").append(subject).append(", ")
          .append(date.toString()).append(", ").append(repeatDays.toString()).append(", ")
          .append(untilDate.toString()).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public List<Event> getEventsOnDate(LocalDate date) {
    try {
      log.append("getEventsOnDate(").append(date.toString()).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
    return eventsToReturn;
  }

  @Override
  public List<Event> getEventsInRange(LocalDateTime startDateTime, LocalDateTime endDateTime) {
    try {
      log.append("getEventsInRange(").append(startDateTime.toString()).append(", ")
          .append(endDateTime.toString()).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
    return eventsToRange;
  }

  @Override
  public boolean isBusy(LocalDateTime dateTime) {
    try {
      log.append("isBusy(").append(dateTime.toString()).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
    return false;
  }

  @Override
  public void editEvent(String subject, LocalDateTime startDateTime, LocalDateTime endDateTime,
                        String property, String newValue) {
    try {
      log.append("editEvent(").append(subject).append(", ").append(startDateTime.toString())
          .append(", ").append(endDateTime.toString()).append(", ").append(property).append(", ")
          .append(newValue).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void editEventsForward(String subject, LocalDateTime startDateTime, String property,
                                String newValue) {
    try {
      log.append("editEventsForward(").append(subject).append(", ").append(startDateTime.toString())
          .append(", ").append(property).append(", ").append(newValue).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  @Override
  public void editEntireSeries(String subject, LocalDateTime startDateTime, String property,
                               String newValue) {
    try {
      log.append("editEntireSeries(").append(subject).append(", ").append(startDateTime.toString())
          .append(", ").append(property).append(", ").append(newValue).append(")");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }
}
