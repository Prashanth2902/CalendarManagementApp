package controller;

import java.util.List;
import java.util.stream.Collectors;
import model.Event;
import viewmodel.EventViewModel;
import viewmodel.EventViewModelImpl;

/**
 * Adapter class that converts Model objects (Event) to ViewModels (EventViewModel).
 * This is the ONLY class that bridges the Model and View layers.
 * Handles data transformation for display purposes.
 * Uses the Builder pattern for clean, readable object construction.
 */
public class EventViewModelAdapter {

  /**
   * Private constructor to prevent instantiation.
   * This is a utility class with only static methods.
   */
  private EventViewModelAdapter() {}

  /**
   * Converts a single Event to EventViewModel.
   *
   * @param event the event to convert
   * @return EventViewModel for display, or null if event is null
   */
  public static EventViewModel toViewModel(Event event) {
    if (event == null) {
      return null;
    }

    return EventViewModelImpl.builder()
        .subject(event.getSubject())
        .start(event.getStartDateTime())
        .end(event.getEndDateTime())
        .isAllDay(event.isAllDay())
        .description(event.getDescription())
        .location(event.getLocation())
        .status(event.getStatus() != null ? event.getStatus().toString() : "PUBLIC")
        .build();
  }

  /**
   * Converts a list of Events to a list of EventViewModels.
   *
   * @param events the list of events to convert
   * @return list of EventViewModels, or empty list if input is null
   */
  public static List<EventViewModel> toViewModelList(List<Event> events) {
    if (events == null) {
      return List.of();
    }

    return events.stream()
        .map(EventViewModelAdapter::toViewModel)
        .collect(Collectors.toList());
  }
}
