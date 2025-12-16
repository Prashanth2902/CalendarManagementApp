package controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import model.Calendar;
import model.CalendarManager;
import model.CalendarManagerImpl;
import model.Event;
import model.TimezoneCalendar;
import view.IcalendarGuiView;
import viewmodel.EventViewModel;

/**
 * GUI controller implementation that extends the base controller.
 * Provides direct access methods for GUI components to call.
 * Maintains calendar manager and active calendar state.
 * Returns ViewModels to prevent model leakage to the view layer.
 */
public class CalendarGuiControllerImpl implements CalendarFeatures {

  private final CalendarManager manager;
  private Calendar activeModel;
  private String activeCalendarName;
  private String activeCalendarTimezone;
  private IcalendarGuiView view;

  /**
   * Constructor for GUI controller.
   * Initializes the calendar manager and creates a default calendar.
   * Does not require a view reference - view is set later via setView().
   */
  public CalendarGuiControllerImpl() {
    this.manager = new CalendarManagerImpl();
    this.activeModel = null;
    this.activeCalendarName = null;
    this.activeCalendarTimezone = null;
    this.view = null;

    initialize();
  }

  /**
   * Initializes the controller with a default calendar.
   * Creates a default calendar with system timezone if none exists.
   * Sets the default calendar as active.
   */
  private void initialize() {
    manager.createCalendar("Default", ZoneId.systemDefault().getId());
    switchToCalendar("Default");
  }

  /**
   * Connects the view to the controller.
   * Provides the view with all feature callbacks by passing this controller.
   * This follows the Features pattern from the reference architecture.
   *
   * @param view the GUI view to connect (interface type for flexibility)
   */
  public void setView(IcalendarGuiView view) {
    this.view = view;
    view.addFeatures(this);
    view.setVisible(true);
  }

  @Override
  public void createEvent(String subject, LocalDateTime start, LocalDateTime end) {
    activeModel.createEvent(subject, start, end);
    refreshView();
  }

  @Override
  public void createAllDayEvent(String subject, LocalDate date) {
    activeModel.createAllDayEvent(subject, date);
    refreshView();
  }

  @Override
  public void createRecurringEventByCount(String subject, LocalDateTime start,
                                          LocalDateTime end, Set<DayOfWeek> repeatDays,
                                          int count) {
    activeModel.createEventSeriesRepeatTimesN(subject, start, end, repeatDays, count);
    refreshView();
  }

  @Override
  public void createRecurringEventUntilDate(String subject, LocalDateTime start,
                                            LocalDateTime end, Set<DayOfWeek> repeatDays,
                                            LocalDate untilDate) {
    activeModel.createEventSeriesUntilDate(subject, start, end, repeatDays, untilDate);
    refreshView();
  }

  @Override
  public void createAllDayRecurringEventByCount(String subject, LocalDate date,
                                                Set<DayOfWeek> repeatDays, int count) {
    activeModel.createAllDayEventSeriesRepeatTimesN(subject, date, repeatDays, count);
    refreshView();
  }

  @Override
  public void createAllDayRecurringEventUntilDate(String subject, LocalDate date,
                                                  Set<DayOfWeek> repeatDays,
                                                  LocalDate untilDate) {
    activeModel.createAllDayEventSeriesUntilDate(subject, date, repeatDays, untilDate);
    refreshView();
  }

  @Override
  public void editSingleEvent(String subject, LocalDateTime start, LocalDateTime end,
                              String property, String newValue) {
    activeModel.editEvent(subject, start, end, property, newValue);
    refreshView();
  }

  @Override
  public void editEventsForward(String subject, LocalDateTime start,
                                String property, String newValue) {
    activeModel.editEventsForward(subject, start, property, newValue);
    refreshView();
  }

  @Override
  public void editEntireSeries(String subject, LocalDateTime start,
                               String property, String newValue) {
    activeModel.editEntireSeries(subject, start, property, newValue);
    refreshView();
  }

  @Override
  public List<EventViewModel> getEventsOnDate(LocalDate date) {
    List<Event> events = activeModel.getEventsOnDate(date);
    return EventViewModelAdapter.toViewModelList(events);
  }

  @Override
  public List<EventViewModel> getEventsInRange(LocalDateTime start, LocalDateTime end) {
    List<Event> events = activeModel.getEventsInRange(start, end);
    return EventViewModelAdapter.toViewModelList(events);
  }

  @Override
  public List<EventViewModel> searchEvents(String searchQuery) {
    if (searchQuery == null || searchQuery.trim().isEmpty()) {
      return new java.util.ArrayList<>();
    }
    List<Event> allEvents = activeModel.getAllEvents();
    String lowerQuery = searchQuery.toLowerCase().trim();
    List<Event> matchingEvents = allEvents.stream()
        .filter(event -> event.getSubject().toLowerCase().contains(lowerQuery))
        .sorted()
        .collect(java.util.stream.Collectors.toList());

    return EventViewModelAdapter.toViewModelList(matchingEvents);
  }

  @Override
  public void createCalendar(String name, String timezone) {
    manager.createCalendar(name, timezone);
    refreshView();
  }

  @Override
  public void switchToCalendar(String name) {
    TimezoneCalendar tzCal = manager.useCalendar(name);
    this.activeModel = tzCal;
    this.activeCalendarName = name;
    this.activeCalendarTimezone = tzCal.getZoneId().getId();
    refreshView();
  }

  @Override
  public List<String> getAllCalendarNames() {
    return manager.getAllCalendarNames();
  }

  @Override
  public String getActiveCalendarName() {
    return activeCalendarName;
  }

  @Override
  public String getActiveCalendarTimezone() {
    return activeCalendarTimezone;
  }

  /**
   * Refreshes the view after model changes.
   * Only refreshes if view is connected.
   */
  private void refreshView() {
    if (view != null) {
      view.refreshDisplay();
    }
  }
}
