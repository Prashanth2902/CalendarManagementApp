package model;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Implementation of TimezoneCalendar that extends CalendarImpl.
 * Adds name and timezone functionality on top of the existing event management.
 */
public class TimezoneCalendarImpl extends CalendarImpl implements TimezoneCalendar {
  private String name;
  private ZoneId zoneId;

  /**
   * Constructor for the new calendar model.
   *
   * @param name     name of the calendar
   * @param timezone timezone of the calendar
   */
  public TimezoneCalendarImpl(String name, ZoneId timezone) {
    super();

    if (name == null || name.trim().isEmpty() || timezone == null) {
      throw new IllegalArgumentException("Args cannot be null or empty");
    }

    this.name = name;
    this.zoneId = timezone;
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public void setName(String name) {
    if (name == null || name.trim().isEmpty()) {
      throw new IllegalArgumentException("Calendar name cannot be null or empty");
    }
    this.name = name;
  }

  @Override
  public ZoneId getZoneId() {
    return zoneId;
  }

  @Override
  public void setZoneId(ZoneId newZoneId) throws IllegalArgumentException {
    if (newZoneId == null) {
      throw new IllegalArgumentException("Timezone cannot be null");
    }

    if (newZoneId.equals(zoneId)) {
      return;
    }
    convertTimezoneWithValidation(newZoneId);
  }

  @Override
  public void addEvent(Event event) throws IllegalArgumentException {
    if (event == null) {
      throw new IllegalArgumentException("Event cannot be null");
    }
    if (uniqueEvents.contains(event)) {
      throw new IllegalArgumentException("Event already exists");
    }
    addEventToCollections(event);
  }

  @Override
  public List<Event> computeEvents(String subject, LocalDateTime startDateTime) {
    return super.computeEvents(subject, startDateTime);
  }

  @Override
  public String getSeriesId(String eventId) {
    return eventIdToSeriesId.get(eventId);
  }

  @Override
  public void addEventSeries(List<Event> eventSeries) {
    super.addEventSeries(eventSeries);
  }

  @Override
  public NavigableSet<Event> getAllSortedEvents() {
    return new TreeSet<>(uniqueEvents);
  }

  /**
   * Converts all events from current timezone to new timezone.
   * Uses two-phase commit: validate first, then apply changes.
   *
   * @param newZoneId the target timezone
   * @throws IllegalArgumentException if any event would span multiple days after conversion
   */
  private void convertTimezoneWithValidation(ZoneId newZoneId) {
    List<ConvertedEventInfo> convertedEvents = validateAndConvertEvents(newZoneId);

    Map<ConvertedEventInfo, String> eventToSeriesId = buildSeriesMappings(convertedEvents);

    removeAllEventsAndSeries(convertedEvents);

    this.zoneId = newZoneId;
    recreateEventsAfterTimezoneChange(convertedEvents, eventToSeriesId);
  }

  /**
   * Validates that all events can be converted to the new timezone.
   * Returns converted event information for all valid events.
   *
   * @param newZoneId the target timezone
   * @return list of converted event information
   * @throws IllegalArgumentException if any series event would span multiple days
   */
  private List<ConvertedEventInfo> validateAndConvertEvents(ZoneId newZoneId) {
    List<Event> allEvents = getAllEvents();
    List<ConvertedEventInfo> convertedEvents = new ArrayList<>();

    for (Event event : allEvents) {
      ZonedDateTime oldStart = ZonedDateTime.of(event.getStartDateTime(), this.zoneId);
      ZonedDateTime newStart = oldStart.withZoneSameInstant(newZoneId);

      ZonedDateTime oldEnd = ZonedDateTime.of(event.getEndDateTime(), this.zoneId);
      ZonedDateTime newEnd = oldEnd.withZoneSameInstant(newZoneId);

      boolean isPartOfSeries = eventIdToSeriesId.containsKey(event.getEventId());

      if (isPartOfSeries && !newStart.toLocalDate().equals(newEnd.toLocalDate())) {
        throw new IllegalArgumentException(
            "Cannot change timezone: Event '" + event.getSubject()
                + "' starting at " + event.getStartDateTime()
                + " is part of a series and would span multiple days in timezone " + newZoneId
                + ". Event series must start and end on the same day.");
      }

      convertedEvents.add(new ConvertedEventInfo(event,
          newStart.toLocalDateTime(),
          newEnd.toLocalDateTime()));
    }

    return convertedEvents;
  }

  /**
   * Builds series mappings for all converted events.
   * Returns reverse mapping from event info to series ID.
   *
   * @param convertedEvents list of converted event information
   * @return mapping from converted event info to series ID
   */
  private Map<ConvertedEventInfo, String> buildSeriesMappings(
      List<ConvertedEventInfo> convertedEvents) {
    Map<ConvertedEventInfo, String> eventToSeriesId = new HashMap<>();

    for (ConvertedEventInfo info : convertedEvents) {
      if (eventIdToSeriesId.containsKey(info.originalEvent.getEventId())) {
        String seriesId = eventIdToSeriesId.get(info.originalEvent.getEventId());
        eventToSeriesId.put(info, seriesId);
      }
    }

    return eventToSeriesId;
  }

  /**
   * Removes all events and their series associations from the calendar.
   *
   * @param convertedEvents list of events to remove
   */
  private void removeAllEventsAndSeries(List<ConvertedEventInfo> convertedEvents) {
    for (ConvertedEventInfo info : convertedEvents) {
      Event eventToRemove = info.originalEvent;
      String eventIdToRemove = eventToRemove.getEventId();
      removeEventCompletely(eventToRemove);

      if (eventIdToSeriesId.containsKey(eventIdToRemove)) {
        String seriesIdToRemove = eventIdToSeriesId.get(eventIdToRemove);
        NavigableSet<Event> seriesToRemove = seriesIdToEventSeries.get(seriesIdToRemove);
        if (seriesToRemove != null) {
          seriesToRemove.remove(eventToRemove);
        }
        eventIdToSeriesId.remove(eventIdToRemove);
      }
    }
  }

  /**
   * Re-creates events with new timezone-converted times.
   * Maintains series relationships from original events.
   *
   * @param convertedEvents all converted event information
   * @param eventToSeriesId reverse mapping from event info to series ID (pre-built for efficiency)
   */
  private void recreateEventsAfterTimezoneChange(List<ConvertedEventInfo> convertedEvents,
                                                 Map<ConvertedEventInfo, String>
                                                     eventToSeriesId) {

    Map<String, TreeSet<Event>> newSeriesMap = new HashMap<>();

    for (ConvertedEventInfo info : convertedEvents) {
      Event oldEvent = info.originalEvent;

      Event newEvent = oldEvent.withNewTimes(
          info.newStartDateTime,
          info.newEndDateTime);

      addEventToCollections(newEvent);

      String seriesId = eventToSeriesId.get(info);

      if (seriesId != null) {
        newSeriesMap.computeIfAbsent(seriesId, k -> new TreeSet<>()).add(newEvent);
        eventIdToSeriesId.put(newEvent.getEventId(), seriesId);
      }
    }

    for (Map.Entry<String, TreeSet<Event>> entry : newSeriesMap.entrySet()) {
      seriesIdToEventSeries.put(entry.getKey(), entry.getValue());
    }
  }

  /**
   * Helper class to store converted event information during timezone change.
   */
  private static class ConvertedEventInfo {
    final Event originalEvent;
    final LocalDateTime newStartDateTime;
    final LocalDateTime newEndDateTime;

    ConvertedEventInfo(Event originalEvent, LocalDateTime newStart, LocalDateTime newEnd) {
      this.originalEvent = originalEvent;
      this.newStartDateTime = newStart;
      this.newEndDateTime = newEnd;
    }
  }
}