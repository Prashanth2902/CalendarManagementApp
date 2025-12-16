package model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.time.zone.ZoneRulesException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;

/**
 * Implementation of CalendarManager that manages multiple calendars.
 * Stores TimezoneCalendar instances which have name, timezone, and events.
 */
public class CalendarManagerImpl implements CalendarManager {
  protected final Map<String, TimezoneCalendar> calendars;

  /**
   * Creates a new CalendarManager with no calendars.
   */
  public CalendarManagerImpl() {
    this.calendars = new HashMap<>();
  }

  @Override
  public void createCalendar(String name, String timezone)
      throws IllegalArgumentException {
    if (name == null || name.trim().isEmpty() || timezone == null || timezone.trim().isEmpty()) {
      throw new IllegalArgumentException("Args cannot be null or empty");
    }

    if (calendars.containsKey(name)) {
      throw new IllegalArgumentException("Calendar with name '" + name + "' already exists");
    }

    ZoneId zoneId;
    try {
      zoneId = ZoneId.of(timezone);
    } catch (ZoneRulesException e) {
      throw new IllegalArgumentException("Invalid timezone: '" + timezone
          + "'. Use IANA format (e.g., America/New_York)");
    }

    TimezoneCalendar calendar = new TimezoneCalendarImpl(name, zoneId);
    calendars.put(name, calendar);
  }

  @Override
  public TimezoneCalendar useCalendar(String name) throws IllegalArgumentException {
    if (!calendars.containsKey(name)) {
      throw new IllegalArgumentException("Calendar '" + name + "' does not exist");
    }
    return calendars.get(name);
  }

  @Override
  public void editCalendar(String name, String property, String newValue) {
    if (name == null || name.trim().isEmpty() || property == null || property.trim().isEmpty()
        || newValue == null || newValue.trim().isEmpty()) {
      throw new IllegalArgumentException("Args cannot be null or empty");
    }

    if (!calendars.containsKey(name)) {
      throw new IllegalArgumentException("Calendar '" + name + "' does not exist");
    }

    CalendarProperty calendarProperty = CalendarProperty.fromString(property);
    if (calendarProperty == null) {
      throw new IllegalArgumentException("Invalid property: '" + property
          + "'. Valid properties are: name, timezone");
    }

    TimezoneCalendar calendar = calendars.get(name);

    switch (calendarProperty) {
      case NAME:
        if (calendars.containsKey(newValue) && !newValue.equals(name)) {
          throw new IllegalArgumentException("Calendar with name '" + newValue
              + "' already exists");
        }
        calendars.remove(name);
        calendar.setName(newValue);
        calendars.put(newValue, calendar);
        break;

      case TIMEZONE:
        ZoneId zoneId;
        try {
          zoneId = ZoneId.of(newValue);
        } catch (ZoneRulesException e) {
          throw new IllegalArgumentException("Invalid timezone: '" + newValue
              + "'. Use IANA format (e.g., America/New_York)");
        }
        calendar.setZoneId(zoneId);
        break;

      default:
        throw new IllegalArgumentException("Invalid property: '" + property
            + "'. Valid properties are: name, timezone");
    }
  }

  @Override
  public void copyEvent(String sourceCalendarName, String eventSubject,
                        LocalDateTime sourceDateTime, String targetCalendarName,
                        LocalDateTime targetDateTime) throws IllegalArgumentException {
    if (sourceCalendarName == null || sourceCalendarName.trim().isEmpty()
        || targetCalendarName == null || targetCalendarName.trim().isEmpty()
        || eventSubject == null || eventSubject.trim().isEmpty()
        || sourceDateTime == null || targetDateTime == null) {
      throw new IllegalArgumentException(
          "Invalid arguments: all parameters must be non-null and non-empty");
    }

    if (!calendars.containsKey(sourceCalendarName)
        || !calendars.containsKey(targetCalendarName)) {
      throw new IllegalArgumentException("One or more calendars do not exist");
    }

    TimezoneCalendar sourceCalendar = calendars.get(sourceCalendarName);
    TimezoneCalendar targetCalendar = calendars.get(targetCalendarName);

    List<Event> totalEvents = sourceCalendar.computeEvents(eventSubject, sourceDateTime);
    int eventsCountVal = totalEvents.size();
    if (eventsCountVal == 0 || eventsCountVal > 1) {
      throw new IllegalArgumentException(
          "Invalid events count, cannot be 0 or more than 1 for copy event");
    }

    Event eventToCopy = totalEvents.get(0);

    long durationMinutes = Duration.between(
        eventToCopy.getStartDateTime(),
        eventToCopy.getEndDateTime()
    ).toMinutes();

    LocalDateTime targetEndDateTime = targetDateTime.plusMinutes(durationMinutes);

    Event newEvent = eventToCopy.withNewTimes(targetDateTime, targetEndDateTime);

    targetCalendar.addEvent(newEvent);
  }

  @Override
  public int copyEventsOnDate(String sourceCalendarName, LocalDate sourceDate,
                              String targetCalendarName, LocalDate targetDate)
      throws IllegalArgumentException {
    if (sourceCalendarName == null || sourceCalendarName.trim().isEmpty()
        || targetCalendarName == null || targetCalendarName.trim().isEmpty()
        || sourceDate == null || targetDate == null) {
      throw new IllegalArgumentException(
          "Invalid arguments: all parameters must be non-null and non-empty");
    }

    if (!calendars.containsKey(sourceCalendarName)
        || !calendars.containsKey(targetCalendarName)) {
      throw new IllegalArgumentException("One or more calendars do not exist");
    }

    TimezoneCalendar sourceCalendar = calendars.get(sourceCalendarName);
    TimezoneCalendar targetCalendar = calendars.get(targetCalendarName);

    List<Event> eventsOnDate = sourceCalendar.getEventsOnDate(sourceDate);

    long dayOffset = ChronoUnit.DAYS.between(sourceDate, targetDate);

    if (eventsOnDate.isEmpty()) {
      return 0;
    }

    int copiedCount = 0;

    for (Event eventToCopy : eventsOnDate) {
      LocalDateTime offsetStart = eventToCopy.getStartDateTime().plusDays(dayOffset);
      LocalDateTime offsetEnd = eventToCopy.getEndDateTime().plusDays(dayOffset);

      LocalDateTime convertedStart = convertTimezone(
          offsetStart,
          sourceCalendar.getZoneId(),
          targetCalendar.getZoneId()
      );
      LocalDateTime convertedEnd = convertTimezone(
          offsetEnd,
          sourceCalendar.getZoneId(),
          targetCalendar.getZoneId()
      );

      Event newEvent = eventToCopy.withNewTimes(convertedStart, convertedEnd);

      try {
        targetCalendar.addEvent(newEvent);
        copiedCount++;
      } catch (IllegalArgumentException e) {
        continue;
      }
    }

    return copiedCount;
  }

  @Override
  public int copyEventsBetweenDates(String sourceCalendarName, LocalDate sourceStartDate,
                                    LocalDate sourceEndDate, String targetCalendarName,
                                    LocalDate targetStartDate) throws IllegalArgumentException {
    CalendarPair calendars = validateAndGetCalendars(
        sourceCalendarName, targetCalendarName, sourceStartDate, sourceEndDate, targetStartDate);

    List<Event> eventsInRange = getEventsInRange(
        calendars.source, sourceStartDate, sourceEndDate);

    if (eventsInRange.isEmpty()) {
      return 0;
    }

    long dayOffset = ChronoUnit.DAYS.between(sourceStartDate, targetStartDate);
    GroupedEvents groupedEvents = groupAndConvertEvents(
        eventsInRange, dayOffset, calendars.source, calendars.target);

    return addGroupedEventsToCalendar(groupedEvents, calendars.target);
  }

  @Override
  public NavigableSet<Event> getAllSortedEvents(String calendarName) {
    if (calendarName == null || calendarName.trim().isEmpty()) {
      throw new IllegalArgumentException("Illegal calendar name");
    }
    if (!calendars.containsKey(calendarName)) {
      throw new IllegalArgumentException("Calendar '" + calendarName + "' does not exist");
    }
    return calendars.get(calendarName).getAllSortedEvents();
  }

  /**
   * Validates arguments and retrieves source and target calendars.
   *
   * @param sourceCalendarName name of source calendar
   * @param targetCalendarName name of target calendar
   * @param sourceStartDate    start date of range
   * @param sourceEndDate      end date of range
   * @param targetStartDate    target start date
   * @return pair of source and target calendars
   * @throws IllegalArgumentException if validation fails
   */
  private CalendarPair validateAndGetCalendars(String sourceCalendarName,
                                               String targetCalendarName,
                                               LocalDate sourceStartDate,
                                               LocalDate sourceEndDate,
                                               LocalDate targetStartDate) {
    if (sourceCalendarName == null || sourceCalendarName.trim().isEmpty()
        || targetCalendarName == null || targetCalendarName.trim().isEmpty()
        || sourceStartDate == null || sourceEndDate == null || targetStartDate == null) {
      throw new IllegalArgumentException(
          "Invalid arguments: all parameters must be non-null and non-empty");
    }
    if (sourceStartDate.isAfter(sourceEndDate)) {
      throw new IllegalArgumentException("Source start date cannot be after source end date");
    }

    if (!calendars.containsKey(sourceCalendarName)
        || !calendars.containsKey(targetCalendarName)) {
      throw new IllegalArgumentException("One or more calendars do not exist");
    }

    return new CalendarPair(
        calendars.get(sourceCalendarName),
        calendars.get(targetCalendarName)
    );
  }

  /**
   * Gets all events in the specified date range from the source calendar.
   *
   * @param calendar  the source calendar
   * @param startDate start date (inclusive)
   * @param endDate   end date (inclusive)
   * @return list of events in the range
   */
  private List<Event> getEventsInRange(TimezoneCalendar calendar,
                                       LocalDate startDate,
                                       LocalDate endDate) {
    LocalDateTime rangeStart = startDate.atStartOfDay();
    LocalDateTime rangeEnd = endDate.atTime(23, 59, 59);
    return calendar.getEventsInRange(rangeStart, rangeEnd);
  }

  /**
   * Groups events by type (series vs single) and converts their times.
   *
   * @param eventsInRange  list of events to process
   * @param dayOffset      number of days to offset
   * @param sourceCalendar source calendar
   * @param targetCalendar target calendar
   * @return grouped and converted events
   */
  private GroupedEvents groupAndConvertEvents(List<Event> eventsInRange,
                                              long dayOffset,
                                              TimezoneCalendar sourceCalendar,
                                              TimezoneCalendar targetCalendar) {
    Map<String, List<Event>> seriesGroups = new HashMap<>();
    List<Event> singleEvents = new ArrayList<>();

    for (Event eventToCopy : eventsInRange) {
      Event copiedEvent = copyEventWithTimezoneConversion(
          eventToCopy, dayOffset, sourceCalendar, targetCalendar);

      String seriesId = sourceCalendar.getSeriesId(eventToCopy.getEventId());
      if (seriesId != null) {
        seriesGroups.computeIfAbsent(seriesId, k -> new ArrayList<>()).add(copiedEvent);
      } else {
        singleEvents.add(copiedEvent);
      }
    }

    return new GroupedEvents(singleEvents, seriesGroups);
  }

  /**
   * Adds grouped events (singles and series) to the target calendar.
   * Returns the total count of successfully added events.
   *
   * @param groupedEvents  the grouped events to add
   * @param targetCalendar the target calendar
   * @return count of successfully added events
   */
  private int addGroupedEventsToCalendar(GroupedEvents groupedEvents,
                                         TimezoneCalendar targetCalendar) {
    int copiedCount = 0;

    for (Event copiedEvent : groupedEvents.singleEvents) {
      try {
        targetCalendar.addEvent(copiedEvent);
        copiedCount++;
      } catch (IllegalArgumentException e) {
        continue;
      }
    }

    for (List<Event> copiedSeriesEvents : groupedEvents.seriesGroups.values()) {
      try {
        targetCalendar.addEventSeries(copiedSeriesEvents);
        copiedCount += copiedSeriesEvents.size();
      } catch (IllegalArgumentException e) {
        continue;
      }
    }

    return copiedCount;
  }

  /**
   * Converts a LocalDateTime from one timezone to another.
   * Maintains the same absolute moment in time (e.g., 2pm EST → 11am PST).
   *
   * @param dateTime the local date-time to convert
   * @param fromZone the source timezone
   * @param toZone   the target timezone
   * @return the converted local date-time in the target timezone
   */
  private LocalDateTime convertTimezone(LocalDateTime dateTime,
                                        ZoneId fromZone,
                                        ZoneId toZone) {
    return ZonedDateTime.of(dateTime, fromZone)
        .withZoneSameInstant(toZone)
        .toLocalDateTime();
  }

  /**
   * Helper method to copy an event with timezone conversion and date offset.
   */
  private Event copyEventWithTimezoneConversion(Event eventToCopy, long dayOffset,
                                                TimezoneCalendar sourceCalendar,
                                                TimezoneCalendar targetCalendar) {
    LocalDateTime offsetStart = eventToCopy.getStartDateTime().plusDays(dayOffset);
    LocalDateTime offsetEnd = eventToCopy.getEndDateTime().plusDays(dayOffset);

    LocalDateTime convertedStart = convertTimezone(
        offsetStart,
        sourceCalendar.getZoneId(),
        targetCalendar.getZoneId()
    );
    LocalDateTime convertedEnd = convertTimezone(
        offsetEnd,
        sourceCalendar.getZoneId(),
        targetCalendar.getZoneId()
    );

    return eventToCopy.withNewTimes(convertedStart, convertedEnd);
  }

  /**
   * Helper class to hold source and target calendars.
   */
  private static class CalendarPair {
    final TimezoneCalendar source;
    final TimezoneCalendar target;

    CalendarPair(TimezoneCalendar source, TimezoneCalendar target) {
      this.source = source;
      this.target = target;
    }
  }

  /**
   * Helper class to hold grouped events (singles and series).
   */
  private static class GroupedEvents {
    final List<Event> singleEvents;
    final Map<String, List<Event>> seriesGroups;

    GroupedEvents(List<Event> singleEvents, Map<String, List<Event>> seriesGroups) {
      this.singleEvents = singleEvents;
      this.seriesGroups = seriesGroups;
    }
  }

  @Override
  public List<String> getAllCalendarNames() {
    return new ArrayList<>(calendars.keySet());
  }
}
