package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;

/**
 * Implementation of the Calendar interface that manages calendar events and event series.
 * Uses multiple data structures for efficient storage and retrieval:
 * - A set to track unique events
 * - A map organized by date for quick date-based queries
 * - Maps to manage event series relationships
 * Supports single events, all-day events, and recurring event series.
 * Delegates export functionality to CalendarExporter utility.
 */
public class CalendarImpl implements Calendar {
  protected final Set<Event> uniqueEvents;
  protected final Map<LocalDate, NavigableSet<Event>> eventsByDate;
  protected final Map<String, NavigableSet<Event>> seriesIdToEventSeries;
  protected final Map<String, String> eventIdToSeriesId;

  /**
   * Constructs a new empty calendar.
   * Initializes all internal data structures.
   */
  public CalendarImpl() {
    uniqueEvents = new HashSet<>();
    eventsByDate = new TreeMap<>();
    seriesIdToEventSeries = new HashMap<>();
    eventIdToSeriesId = new HashMap<>();
  }

  @Override
  public void createEvent(String subject, LocalDateTime startDateTime,
                          LocalDateTime endDateTime) throws IllegalArgumentException {
    Event event = new EventImpl.EventBuilder(subject, startDateTime, endDateTime).build();
    if (uniqueEvents.contains(event)) {
      throw new IllegalArgumentException("Event already exists");
    }
    addEventToCollections(event);
  }

  @Override
  public void createAllDayEvent(String subject, LocalDate date) throws IllegalArgumentException {
    LocalDateTime startDateTime = date.atTime(8, 0);
    LocalDateTime endDateTime = date.atTime(17, 0);
    createEvent(subject, startDateTime, endDateTime);
  }

  private void validateEventSeriesArgs(LocalDateTime startDateTime, LocalDateTime endDateTime,
                                       Set<DayOfWeek> repeatDays) {
    if (startDateTime == null || endDateTime == null) {
      throw new IllegalArgumentException("startDateTime or endDateTime must not be null");
    }
    if (!startDateTime.toLocalDate().equals(endDateTime.toLocalDate())) {
      throw new IllegalArgumentException("Start date and end date do not match");
    }
    if (repeatDays == null || repeatDays.isEmpty()) {
      throw new IllegalArgumentException("Repeat days cannot be empty");
    }
  }

  @Override
  public void createEventSeriesRepeatTimesN(String subject, LocalDateTime startDateTime,
                                            LocalDateTime endDateTime, Set<DayOfWeek> repeatDays,
                                            int repeatN) throws IllegalArgumentException {
    validateEventSeriesArgs(startDateTime, endDateTime, repeatDays);

    List<Event> events = calculateEventSeriesRepeatTimesN(subject, startDateTime, endDateTime,
        repeatDays, repeatN);
    addEventSeries(events);
  }

  @Override
  public void createAllDayEventSeriesRepeatTimesN(String subject, LocalDate date,
                                                  Set<DayOfWeek> repeatDays, int repeatN)
      throws IllegalArgumentException {
    if (date == null) {
      throw new IllegalArgumentException("date must not be null");
    }
    LocalDateTime startDateTime = date.atTime(8, 0);
    LocalDateTime endDateTime = date.atTime(17, 0);
    createEventSeriesRepeatTimesN(subject, startDateTime, endDateTime, repeatDays, repeatN);
  }

  @Override
  public void createEventSeriesUntilDate(String subject, LocalDateTime startDateTime,
                                         LocalDateTime endDateTime, Set<DayOfWeek> repeatDays,
                                         LocalDate untilDate) throws IllegalArgumentException {
    validateEventSeriesArgs(startDateTime, endDateTime, repeatDays);
    if (untilDate == null) {
      throw new IllegalArgumentException("untilDate must not be null");
    }
    List<Event> events = calculateEventSeriesUntilDate(subject, startDateTime, endDateTime,
        repeatDays, untilDate);
    addEventSeries(events);
  }

  @Override
  public void createAllDayEventSeriesUntilDate(String subject, LocalDate date,
                                               Set<DayOfWeek> repeatDays, LocalDate untilDate)
      throws IllegalArgumentException {
    LocalDateTime startDateTime = date.atTime(8, 0);
    LocalDateTime endDateTime = date.atTime(17, 0);
    createEventSeriesUntilDate(subject, startDateTime, endDateTime, repeatDays, untilDate);
  }

  @Override
  public List<Event> getEventsOnDate(LocalDate date) throws IllegalArgumentException {
    if (date == null) {
      throw new IllegalArgumentException("date cannot be null");
    }
    return new ArrayList<>(eventsByDate.getOrDefault(date, new TreeSet<>()));
  }

  @Override
  public List<Event> getEventsInRange(LocalDateTime startDateTime, LocalDateTime endDateTime)
      throws IllegalArgumentException {
    if (startDateTime == null || endDateTime == null) {
      throw new IllegalArgumentException("start and end date cannot be null");
    }
    if (startDateTime.isAfter(endDateTime)) {
      throw new IllegalArgumentException("Start date cannot be after end date");
    }
    Set<Event> result = new TreeSet<>();
    LocalDate startDate = startDateTime.toLocalDate();
    LocalDate endDate = endDateTime.toLocalDate();

    for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
      Set<Event> events = eventsByDate.getOrDefault(date, new TreeSet<>());
      for (Event event : events) {
        if (eventOverlapsRange(event, startDateTime, endDateTime)) {
          result.add(event);
        }
      }
    }
    return new ArrayList<>(result);
  }

  private boolean eventOverlapsRange(Event event, LocalDateTime rangeStart,
                                     LocalDateTime rangeEnd) {
    return !event.getStartDateTime().isAfter(rangeEnd)
        && !event.getEndDateTime().isBefore(rangeStart);
  }


  @Override
  public boolean isBusy(LocalDateTime dateTime) throws IllegalArgumentException {
    if (dateTime == null) {
      throw new IllegalArgumentException("Date time cannot be null");
    }
    LocalDate date = dateTime.toLocalDate();
    NavigableSet<Event> events = eventsByDate.getOrDefault(date, new TreeSet<>());
    if (events.isEmpty()) {
      return false;
    }
    return events.stream().anyMatch(event ->
        !dateTime.isBefore(event.getStartDateTime())
            && !dateTime.isAfter(event.getEndDateTime())
    );
  }

  private List<Event> calculateEventSeriesRepeatTimesN(String subject,
                                                       LocalDateTime startDateTime,
                                                       LocalDateTime endDateTime,
                                                       Set<DayOfWeek> repeatDays,
                                                       int repeatN) {
    List<Event> eventSeries = new ArrayList<>();
    LocalDate currentDate = startDateTime.toLocalDate();
    LocalTime startTime = startDateTime.toLocalTime();
    LocalTime endTime = endDateTime.toLocalTime();

    int count = 0;
    while (count < repeatN) {
      if (repeatDays.contains(currentDate.getDayOfWeek())) {
        eventSeries.add(createEventForDateTime(subject, currentDate, startTime, endTime));
        count++;
      }
      currentDate = currentDate.plusDays(1);
    }

    return eventSeries;
  }

  private List<Event> calculateEventSeriesUntilDate(String subject,
                                                    LocalDateTime startDateTime,
                                                    LocalDateTime endDateTime,
                                                    Set<DayOfWeek> repeatDays,
                                                    LocalDate untilDate) {
    List<Event> eventSeries = new ArrayList<>();
    LocalDate currentDate = startDateTime.toLocalDate();
    LocalTime startTime = startDateTime.toLocalTime();
    LocalTime endTime = endDateTime.toLocalTime();

    while (!currentDate.isAfter(untilDate)) {
      if (repeatDays.contains(currentDate.getDayOfWeek())) {
        eventSeries.add(createEventForDateTime(subject, currentDate, startTime, endTime));
      }
      currentDate = currentDate.plusDays(1);
    }

    return eventSeries;
  }

  private Event createEventForDateTime(String subject,
                                       LocalDate date,
                                       LocalTime startTime,
                                       LocalTime endTime) {
    LocalDateTime startDateTime = date.atTime(startTime);
    LocalDateTime endDateTime = date.atTime(endTime);
    return new EventImpl.EventBuilder(subject, startDateTime, endDateTime).build();
  }

  /**
   * Adds a list of events as a series to the calendar.
   * This is protected to allow subclasses (like TimezoneCalendarImpl) to use it
   * for operations like copying partial event series.
   *
   * @param eventSeries the list of events to add as a series
   * @throws IllegalArgumentException if any event already exists
   */
  protected void addEventSeries(List<Event> eventSeries) {
    for (Event event : eventSeries) {
      if (uniqueEvents.contains(event)) {
        throw new IllegalArgumentException("Event already exists");
      }
    }

    String eventSeriesId = UUID.randomUUID().toString();
    TreeSet<Event> eventSeriesSet = new TreeSet<>();
    for (Event event : eventSeries) {
      addEventToCollections(event);
      eventSeriesSet.add(event);
      eventIdToSeriesId.put(event.getEventId(), eventSeriesId);
    }
    seriesIdToEventSeries.put(eventSeriesId, eventSeriesSet);
  }

  @Override
  public void editEvent(String subject, LocalDateTime startDateTime, LocalDateTime endDateTime,
                        String property, String value) throws IllegalArgumentException {
    if (property == null || value == null) {
      throw new IllegalArgumentException("Property or value cannot be null");
    }
    EventProperty eventProperty = EventProperty.fromString(property);
    Event event = new EventImpl.EventBuilder(subject, startDateTime, endDateTime).build();
    if (!uniqueEvents.contains(event)) {
      throw new IllegalArgumentException("Event does not exist");
    }
    Event exactEvent = getExactEvent(event);
    Event newEvent = Objects.requireNonNull(exactEvent).updateProperty(eventProperty, value);
    if (isEditedEventOverriding(newEvent, eventProperty)) {
      throw new IllegalArgumentException("Edited event already exists");
    }
    removeEventCompletely(exactEvent);
    boolean isEventSeries =
        eventIdToSeriesId.containsKey(Objects.requireNonNull(exactEvent).getEventId());
    if (isEventSeries) {
      String seriesId = eventIdToSeriesId.get(exactEvent.getEventId());
      seriesIdToEventSeries.get(seriesId).remove(exactEvent);
      eventIdToSeriesId.remove(exactEvent.getEventId());
      if (eventProperty != EventProperty.SUBJECT
          && eventProperty != EventProperty.START_DATE_TIME
          && eventProperty != EventProperty.END_DATE_TIME) {
        seriesIdToEventSeries.get(seriesId).add(newEvent);
        eventIdToSeriesId.put(newEvent.getEventId(), seriesId);
      }
    }
    addEventToCollections(newEvent);
  }

  @Override
  public void editEventsForward(String subject,
                                LocalDateTime startDateTime,
                                String property,
                                String newValue) throws IllegalArgumentException {
    validSeriesEditArgs(subject, startDateTime, property, newValue);
    List<Event> totalEvents = computeEvents(subject, startDateTime);
    Event exactEvent = totalEvents.get(0);
    boolean isEventSeries =
        eventIdToSeriesId.containsKey(exactEvent.getEventId());
    if (!isEventSeries) {
      editEvent(subject, startDateTime, exactEvent.getEndDateTime(), property, newValue);
      return;
    }
    String seriesId = eventIdToSeriesId.get(exactEvent.getEventId());
    Set<Event> totalSeries = seriesIdToEventSeries.get(seriesId);
    List<Event> eventsToEdit = new ArrayList<>();
    LocalDate exactStartDate = exactEvent.getStartDate();
    for (Event e : totalSeries) {
      if (!e.getStartDate().isBefore(exactStartDate)) {
        eventsToEdit.add(e);
      }
    }
    EventProperty eventProperty = EventProperty.fromString(property);
    boolean isSeriesSplit = (eventProperty == EventProperty.START_DATE_TIME
        || eventProperty == EventProperty.END_DATE_TIME);
    if (isSeriesSplit) {
      splitSeriesAndEdit(totalSeries, eventsToEdit, seriesId, eventProperty, newValue);
    } else {
      editEventsInSeries(eventsToEdit, eventProperty, newValue, seriesId);
    }
  }

  @Override
  public void editEntireSeries(String subject,
                               LocalDateTime startDateTime,
                               String property,
                               String newValue) throws IllegalArgumentException {
    validSeriesEditArgs(subject, startDateTime, property, newValue);
    List<Event> totalEvents = computeEvents(subject, startDateTime);
    Event exactEvent = totalEvents.get(0);
    boolean isEventSeries =
        eventIdToSeriesId.containsKey(exactEvent.getEventId());
    if (!isEventSeries) {
      editEvent(subject, startDateTime, exactEvent.getEndDateTime(), property, newValue);
      return;
    }
    EventProperty eventProperty = EventProperty.fromString(property);
    String seriesId = eventIdToSeriesId.get(exactEvent.getEventId());
    NavigableSet<Event> series = seriesIdToEventSeries.get(seriesId);
    List<Event> allEvents = new ArrayList<>(series);
    editEventsInSeries(allEvents, eventProperty, newValue, seriesId);
  }

  private void validSeriesEditArgs(String subject,
                                   LocalDateTime startDateTime, String property,
                                   String newValue) {
    if (subject == null || startDateTime == null || newValue == null || property == null) {
      throw new IllegalArgumentException("Invalid arguments");
    }
    List<Event> totalEvents = computeEvents(subject, startDateTime);
    int eventsCountVal = totalEvents.size();
    if (eventsCountVal == 0 || eventsCountVal > 1) {
      throw new IllegalArgumentException(
          "Invalid events count, cannot be 0 or more than 1 for edit");
    }
  }

  /**
   * Gets all events that match the given subject and start datetime.
   * Used to uniquely identify events for operations like copy and edit.
   *
   * @param subject       the event subject
   * @param startDateTime the start datetime
   * @return list of matching events (should be 0, 1, or multiple)
   * @throws IllegalArgumentException if subject or startDateTime is null
   */
  protected List<Event> computeEvents(String subject, LocalDateTime startDateTime) {
    if (subject == null || startDateTime == null) {
      throw new IllegalArgumentException("Subject and startDateTime cannot be null");
    }
    List<Event> result = new ArrayList<>();
    LocalDate date = startDateTime.toLocalDate();
    Set<Event> events = eventsByDate.getOrDefault(date, new TreeSet<>());
    for (Event event : events) {
      if (event.getSubject().equals(subject)
          && event.getStartDateTime().equals(startDateTime)) {
        result.add(event);
      }
    }
    return result;
  }

  private void splitSeriesAndEdit(Set<Event> originalSeries,
                                  List<Event> eventsToSplit,
                                  String seriesId,
                                  EventProperty property,
                                  String value) {
    List<Event> modifiedEvents = computeModifiedEvents(eventsToSplit, property, value);

    for (Event event : eventsToSplit) {
      removeEventCompletely(event);
      originalSeries.remove(event);
      eventIdToSeriesId.remove(event.getEventId());
    }

    addEventSeries(modifiedEvents);
  }

  /**
   * Removes an event from all internal data structures.
   * Protected to allow subclasses to use for operations like copy and edit.
   *
   * @param event the event to remove
   */
  protected void removeEventCompletely(Event event) {
    uniqueEvents.remove(event);
    LocalDate start = event.getStartDate();
    LocalDate end = event.getEndDate();

    for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
      NavigableSet<Event> events = eventsByDate.getOrDefault(date, new TreeSet<>());
      events.remove(event);
      if (events.isEmpty()) {
        eventsByDate.remove(date);
      }
    }
  }

  /**
   * Adds an event to all internal data structures.
   * Protected to allow subclasses to use for operations like copy.
   *
   * @param event the event to add
   */
  protected void addEventToCollections(Event event) {
    uniqueEvents.add(event);
    LocalDate start = event.getStartDate();
    LocalDate end = event.getEndDate();

    for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
      eventsByDate.computeIfAbsent(date, k -> new TreeSet<>()).add(event);
    }
  }

  private void editEventsInSeries(List<Event> eventsToEdit,
                                  EventProperty property,
                                  String value,
                                  String seriesId) {
    List<Event> modifiedEvents = computeModifiedEvents(eventsToEdit, property, value);

    NavigableSet<Event> series = seriesIdToEventSeries.get(seriesId);
    for (int i = 0; i < eventsToEdit.size(); i++) {
      Event original = eventsToEdit.get(i);
      removeEventCompletely(original);
      series.remove(original);
      eventIdToSeriesId.remove(original.getEventId());

      Event modified = modifiedEvents.get(i);
      addEventToCollections(modified);
      series.add(modified);
      eventIdToSeriesId.put(modified.getEventId(), seriesId);
    }
  }

  private List<Event> computeModifiedEvents(List<Event> eventsToEdit, EventProperty property,
                                            String value) {
    List<Event> modifiedEvents = new ArrayList<>();
    for (Event event : eventsToEdit) {
      if (property == EventProperty.START_DATE_TIME) {
        LocalTime newTime = LocalDateTime.parse(value).toLocalTime();
        LocalDate eventDate = event.getStartDate();
        LocalDateTime newStartDateTime = eventDate.atTime(newTime);
        value = newStartDateTime.toString();
      }
      if (property == EventProperty.END_DATE_TIME) {
        LocalTime newTime = LocalDateTime.parse(value).toLocalTime();
        LocalDate eventDate = event.getEndDate();
        LocalDateTime newEndDateTime = eventDate.atTime(newTime);
        value = newEndDateTime.toString();
      }
      Event modified = event.updateProperty(property, value);
      if (uniqueEvents.contains(modified) && (property == EventProperty.START_DATE_TIME
          || property == EventProperty.END_DATE_TIME || property == EventProperty.SUBJECT)) {
        throw new IllegalArgumentException("Edit would create duplicate");
      }
      modifiedEvents.add(modified);
    }
    return modifiedEvents;
  }

  private Event getExactEvent(Event event) {
    LocalDate startDate = event.getStartDate();
    Set<Event> allEventsByDate = eventsByDate.get(startDate);
    Event result = null;
    for (Event storedEvent : allEventsByDate) {
      if (storedEvent.equals(event)) {
        result = storedEvent;
        break;
      }
    }
    return result;
  }

  private boolean isEditedEventOverriding(Event newEvent, EventProperty eventProperty) {
    if (eventProperty == EventProperty.SUBJECT
        || eventProperty == EventProperty.START_DATE_TIME
        || eventProperty == EventProperty.END_DATE_TIME) {
      return uniqueEvents.contains(newEvent);
    }
    return false;
  }

  /**
   * Gets all events in the calendar.
   * Public method to allow access to events for operations like export.
   *
   * @return a list of all events
   */
  @Override
  public List<Event> getAllEvents() {
    return new ArrayList<>(uniqueEvents);
  }

  @Override
  public int getEventCount() {
    return uniqueEvents.size();
  }
}
