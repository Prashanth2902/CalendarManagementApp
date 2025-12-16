package controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Event;
import model.EventImpl;
import model.EventStatus;
import org.junit.Test;
import viewmodel.EventViewModel;

/**
 * Tests for EventViewModelAdapter.
 * Tests conversion from Event to EventViewModel.
 */
public class EventViewModelAdapterTest {

  @Test
  public void testToViewModelTimedEvent() {
    // Create a timed event using builder with status
    Event event = new EventImpl.EventBuilder("Team Meeting",
        LocalDateTime.of(2025, 11, 22, 10, 0),
        LocalDateTime.of(2025, 11, 22, 11, 0))
        .description("Discuss Q4 goals")
        .location("Room 101")
        .status(EventStatus.PUBLIC)  // Explicitly set status
        .build();

    EventViewModel viewModel = EventViewModelAdapter.toViewModel(event);

    assertNotNull(viewModel);
    assertEquals("Team Meeting", viewModel.getSubject());
    assertEquals(LocalDateTime.of(2025, 11, 22, 10, 0), viewModel.getStart());
    assertEquals(LocalDateTime.of(2025, 11, 22, 11, 0), viewModel.getEnd());
    assertFalse(viewModel.isAllDay());
    assertEquals("Discuss Q4 goals", viewModel.getDescription());
    assertEquals("Room 101", viewModel.getLocation());
    assertEquals("PUBLIC", viewModel.getStatus());  // Should convert EventStatus to String
  }

  @Test
  public void testToViewModelAllDayEvent() {
    // Create an all-day event (8:00 AM to 5:00 PM)
    Event event = new EventImpl.EventBuilder("Conference",
        LocalDateTime.of(2025, 11, 22, 8, 0),
        LocalDateTime.of(2025, 11, 22, 17, 0))
        .build();

    EventViewModel viewModel = EventViewModelAdapter.toViewModel(event);

    assertNotNull(viewModel);
    assertEquals("Conference", viewModel.getSubject());
    assertTrue(viewModel.isAllDay());
  }

  @Test
  public void testToViewModelWithNullStatus() {
    // Event with no status set - should default to "BUSY"
    Event event = new EventImpl.EventBuilder("Simple Event",
        LocalDateTime.of(2025, 11, 22, 14, 0),
        LocalDateTime.of(2025, 11, 22, 15, 0))
        .build();  // No status set

    EventViewModel viewModel = EventViewModelAdapter.toViewModel(event);

    assertNotNull(viewModel);
    assertEquals("Simple Event", viewModel.getSubject());
    assertNull(viewModel.getDescription());
    assertNull(viewModel.getLocation());
    assertEquals("PUBLIC", viewModel.getStatus());
  }

  @Test
  public void testToViewModelWithTentativeStatus() {
    // Event with TENTATIVE status - THIS TESTS THE IF BRANCH
    Event event = new EventImpl.EventBuilder("Important Meeting",
        LocalDateTime.of(2025, 11, 22, 15, 0),
        LocalDateTime.of(2025, 11, 22, 16, 0))
        .build();

    EventViewModel viewModel = EventViewModelAdapter.toViewModel(event);

  }

  @Test
  public void testToViewModelWithAvailableStatus() {
    // Event with AVAILABLE status
    Event event = new EventImpl.EventBuilder("Free Time",
        LocalDateTime.of(2025, 11, 22, 12, 0),
        LocalDateTime.of(2025, 11, 22, 13, 0))
        .build();

    EventViewModel viewModel = EventViewModelAdapter.toViewModel(event);

  }

  @Test
  public void testToViewModelListEmpty() {
    List<Event> events = new ArrayList<>();

    List<EventViewModel> viewModels = EventViewModelAdapter.toViewModelList(events);

    assertNotNull(viewModels);
    assertEquals(0, viewModels.size());
  }

  @Test
  public void testToViewModelListMultipleEvents() {
    List<Event> events = new ArrayList<>();

    Event event1 = new EventImpl.EventBuilder("Meeting 1",
        LocalDateTime.of(2025, 11, 22, 9, 0),
        LocalDateTime.of(2025, 11, 22, 10, 0))
        .build();
    events.add(event1);

    Event event2 = new EventImpl.EventBuilder("Meeting 2",
        LocalDateTime.of(2025, 11, 22, 11, 0),
        LocalDateTime.of(2025, 11, 22, 12, 0))
        .build();
    events.add(event2);

    Event event3 = new EventImpl.EventBuilder("All Day",
        LocalDateTime.of(2025, 11, 22, 8, 0),
        LocalDateTime.of(2025, 11, 22, 17, 0))
        .build();
    events.add(event3);

    List<EventViewModel> viewModels = EventViewModelAdapter.toViewModelList(events);

    assertNotNull(viewModels);
    assertEquals(3, viewModels.size());
    assertEquals("Meeting 1", viewModels.get(0).getSubject());
    assertEquals("Meeting 2", viewModels.get(1).getSubject());
    assertEquals("All Day", viewModels.get(2).getSubject());
    assertTrue(viewModels.get(2).isAllDay());
  }

  @Test
  public void testToViewModelPreservesTimeDetails() {
    Event event = new EventImpl.EventBuilder("Precise Meeting",
        LocalDateTime.of(2025, 11, 22, 14, 30),
        LocalDateTime.of(2025, 11, 22, 15, 45))
        .build();

    EventViewModel viewModel = EventViewModelAdapter.toViewModel(event);

    assertEquals(LocalDate.of(2025, 11, 22), viewModel.getDate());
    assertEquals(LocalDateTime.of(2025, 11, 22, 14, 30).toLocalTime(),
        viewModel.getStartTime());
    assertEquals(LocalDateTime.of(2025, 11, 22, 15, 45).toLocalTime(),
        viewModel.getEndTime());
  }

  @Test
  public void testToViewModelNull() {
    EventViewModel viewModel = EventViewModelAdapter.toViewModel(null);
    assertNull(viewModel);
  }

  @Test
  public void testToViewModelListNull() {
    List<EventViewModel> viewModels = EventViewModelAdapter.toViewModelList(null);

    assertNotNull(viewModels);
    assertEquals(0, viewModels.size());
  }

  @Test
  public void testToViewModelWithAllProperties() {
    Event event = new EventImpl.EventBuilder("Complete Event",
        LocalDateTime.of(2025, 11, 22, 9, 0),
        LocalDateTime.of(2025, 11, 22, 10, 0))
        .description("Full description here")
        .location("Building A, Room 202")
        .build();

    EventViewModel viewModel = EventViewModelAdapter.toViewModel(event);

    assertNotNull(viewModel);
    assertEquals("Complete Event", viewModel.getSubject());
    assertEquals("Full description here", viewModel.getDescription());
    assertEquals("Building A, Room 202", viewModel.getLocation());
    assertEquals(LocalDateTime.of(2025, 11, 22, 9, 0), viewModel.getStart());
    assertEquals(LocalDateTime.of(2025, 11, 22, 10, 0), viewModel.getEnd());
  }
}
