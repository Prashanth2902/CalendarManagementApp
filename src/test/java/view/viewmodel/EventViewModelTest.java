package view.viewmodel;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.Test;
import viewmodel.EventViewModel;
import viewmodel.EventViewModelImpl;

/**
 * Tests for EventViewModelImpl.
 * Tests all getter methods, equality, toString functionality, and Builder pattern.
 * All tests now use the Builder pattern.
 */
public class EventViewModelTest {

  @Test
  public void testGetSubject() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Team Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .description("Discuss project")
        .location("Room 101")
        .status("BUSY")
        .build();

    assertEquals("Team Meeting", event.getSubject());
  }

  @Test
  public void testGetStart() {
    LocalDateTime start = LocalDateTime.of(2025, 11, 22, 10, 0);
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(start)
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    assertEquals(start, event.getStart());
  }

  @Test
  public void testGetEnd() {
    LocalDateTime end = LocalDateTime.of(2025, 11, 22, 11, 0);
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(end)
        .status("BUSY")
        .build();

    assertEquals(end, event.getEnd());
  }

  @Test
  public void testGetDate() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    assertEquals(LocalDate.of(2025, 11, 22), event.getDate());
  }

  @Test
  public void testGetStartTime() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 30))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    assertEquals(LocalTime.of(10, 30), event.getStartTime());
  }

  @Test
  public void testGetEndTime() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 45))
        .status("BUSY")
        .build();

    assertEquals(LocalTime.of(11, 45), event.getEndTime());
  }

  @Test
  public void testIsAllDayTrue() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Conference")
        .start(LocalDateTime.of(2025, 11, 22, 8, 0))
        .end(LocalDateTime.of(2025, 11, 22, 17, 0))
        .isAllDay(true)
        .status("BUSY")
        .build();

    assertTrue(event.isAllDay());
  }

  @Test
  public void testIsAllDayFalse() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    assertFalse(event.isAllDay());
  }

  @Test
  public void testGetDescription() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .description("Quarterly review")
        .status("BUSY")
        .build();

    assertEquals("Quarterly review", event.getDescription());
  }

  @Test
  public void testGetDescriptionNull() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    assertNull(event.getDescription());
  }

  @Test
  public void testGetLocation() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .location("Conference Room A")
        .status("BUSY")
        .build();

    assertEquals("Conference Room A", event.getLocation());
  }

  @Test
  public void testGetLocationNull() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    assertNull(event.getLocation());
  }

  @Test
  public void testGetStatusNull() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .build();

    // When not set, defaults to "PUBLIC", not null
    assertEquals("PUBLIC", event.getStatus());
  }

  @Test
  public void testGetSeriesIdReturnsNull() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    assertNull(event.getSeriesId());
  }

  @Test
  public void testEqualsIdenticalEvents() {
    EventViewModel event1 = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .description("Description")
        .location("Location")
        .status("BUSY")
        .build();

    EventViewModel event2 = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .description("Different Description")
        .location("Different Location")
        .status("TENTATIVE")
        .build();

    assertEquals(event1, event2);
  }

  @Test
  public void testEqualsSameObject() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    assertEquals(event, event);
  }

  @Test
  public void testNotEqualsDifferentSubject() {
    EventViewModel event1 = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    EventViewModel event2 = EventViewModelImpl.builder()
        .subject("Conference")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    assertNotEquals(event1, event2);
  }

  @Test
  public void testNotEqualsDifferentStartTime() {
    EventViewModel event1 = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    EventViewModel event2 = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 30))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    assertNotEquals(event1, event2);
  }

  @Test
  public void testNotEqualsDifferentEndTime() {
    EventViewModel event1 = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    EventViewModel event2 = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 30))
        .status("BUSY")
        .build();

    assertNotEquals(event1, event2);
  }

  @Test
  public void testNotEqualsDifferentAllDay() {
    EventViewModel event1 = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .isAllDay(false)
        .status("BUSY")
        .build();

    EventViewModel event2 = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .isAllDay(true)
        .status("BUSY")
        .build();

    assertNotEquals(event1, event2);
  }

  @Test
  public void testNotEqualsNull() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    assertNotEquals(event, null);
  }

  @Test
  public void testNotEqualsDifferentClass() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    assertNotEquals(event, "Not an EventViewModel");
  }

  @Test
  public void testHashCodeConsistency() {
    EventViewModel event1 = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    EventViewModel event2 = EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 0))
        .end(LocalDateTime.of(2025, 11, 22, 11, 0))
        .status("BUSY")
        .build();

    assertEquals(event1.hashCode(), event2.hashCode());
  }

  @Test
  public void testToStringTimedEvent() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Team Meeting")
        .start(LocalDateTime.of(2025, 11, 22, 10, 30))
        .end(LocalDateTime.of(2025, 11, 22, 11, 45))
        .status("BUSY")
        .build();

    String result = event.toString();
    assertTrue(result.contains("Team Meeting"));
    assertTrue(result.contains("10:30"));
    assertTrue(result.contains("11:45"));
  }

  @Test
  public void testToStringAllDayEvent() {
    EventViewModel event = EventViewModelImpl.builder()
        .subject("Conference")
        .start(LocalDateTime.of(2025, 11, 22, 8, 0))
        .end(LocalDateTime.of(2025, 11, 22, 17, 0))
        .isAllDay(true)
        .status("BUSY")
        .build();

    String result = event.toString();
    assertTrue(result.contains("Conference"));
    assertTrue(result.contains("All Day"));
  }

  // ===== Builder Pattern Tests =====

  @Test
  public void testBuilderWithAllFields() {
    LocalDateTime start = LocalDateTime.of(2025, 5, 10, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 5, 10, 11, 0);

    EventViewModel viewModel = EventViewModelImpl.builder()
        .subject("Team Meeting")
        .start(start)
        .end(end)
        .isAllDay(false)
        .description("Quarterly review")
        .location("Conference Room A")
        .status("PRIVATE")
        .build();

    assertEquals("Team Meeting", viewModel.getSubject());
    assertEquals(start, viewModel.getStart());
    assertEquals(end, viewModel.getEnd());
    assertFalse(viewModel.isAllDay());
    assertEquals("Quarterly review", viewModel.getDescription());
    assertEquals("Conference Room A", viewModel.getLocation());
    assertEquals("PRIVATE", viewModel.getStatus());
  }

  @Test
  public void testBuilderWithRequiredFieldsOnly() {
    LocalDateTime start = LocalDateTime.of(2025, 5, 10, 14, 0);
    LocalDateTime end = LocalDateTime.of(2025, 5, 10, 15, 0);

    EventViewModel viewModel = EventViewModelImpl.builder()
        .subject("Quick Meeting")
        .start(start)
        .end(end)
        .build();

    assertEquals("Quick Meeting", viewModel.getSubject());
    assertEquals(start, viewModel.getStart());
    assertEquals(end, viewModel.getEnd());
    assertFalse("Default should be false", viewModel.isAllDay());
    assertNull("Description should be null if not set", viewModel.getDescription());
    assertNull("Location should be null if not set", viewModel.getLocation());
    assertEquals("PUBLIC", viewModel.getStatus()); // Default status
  }

  @Test
  public void testBuilderWithAllDayEvent() {
    LocalDateTime start = LocalDateTime.of(2025, 5, 10, 8, 0);
    LocalDateTime end = LocalDateTime.of(2025, 5, 10, 17, 0);

    EventViewModel viewModel = EventViewModelImpl.builder()
        .subject("Conference")
        .start(start)
        .end(end)
        .isAllDay(true)
        .build();

    assertTrue("Should be all-day event", viewModel.isAllDay());
    assertTrue("Should include All Day in toString", 
               viewModel.toString().contains("All Day"));
  }

  @Test
  public void testBuilderWithOnlyDescription() {
    LocalDateTime start = LocalDateTime.of(2025, 5, 10, 9, 0);
    LocalDateTime end = LocalDateTime.of(2025, 5, 10, 10, 0);

    EventViewModel viewModel = EventViewModelImpl.builder()
        .subject("Morning Standup")
        .start(start)
        .end(end)
        .description("Daily team sync")
        .build();

    assertEquals("Daily team sync", viewModel.getDescription());
    assertNull("Location should be null", viewModel.getLocation());
    assertEquals("PUBLIC", viewModel.getStatus());
  }

  @Test
  public void testBuilderWithOnlyLocation() {
    LocalDateTime start = LocalDateTime.of(2025, 5, 10, 15, 0);
    LocalDateTime end = LocalDateTime.of(2025, 5, 10, 16, 0);

    EventViewModel viewModel = EventViewModelImpl.builder()
        .subject("Client Meeting")
        .start(start)
        .end(end)
        .location("Building B, Room 301")
        .build();

    assertEquals("Building B, Room 301", viewModel.getLocation());
    assertNull("Description should be null", viewModel.getDescription());
  }

  @Test(expected = IllegalStateException.class)
  public void testBuilderFailsWithoutSubject() {
    EventViewModelImpl.builder()
        .start(LocalDateTime.of(2025, 5, 10, 10, 0))
        .end(LocalDateTime.of(2025, 5, 10, 11, 0))
        .build();
  }

  @Test(expected = IllegalStateException.class)
  public void testBuilderFailsWithoutStart() {
    EventViewModelImpl.builder()
        .subject("Meeting")
        .end(LocalDateTime.of(2025, 5, 10, 11, 0))
        .build();
  }

  @Test(expected = IllegalStateException.class)
  public void testBuilderFailsWithoutEnd() {
    EventViewModelImpl.builder()
        .subject("Meeting")
        .start(LocalDateTime.of(2025, 5, 10, 10, 0))
        .build();
  }

  @Test
  public void testBuilderFluentChaining() {
    LocalDateTime start = LocalDateTime.of(2025, 5, 10, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 5, 10, 11, 0);

    // All methods should return builder for chaining
    EventViewModel viewModel = EventViewModelImpl.builder()
        .subject("Test")
        .start(start)
        .end(end)
        .description("Desc")
        .location("Loc")
        .status("PRIVATE")
        .isAllDay(false)
        .build();

    assertNotNull(viewModel);
    assertEquals("Test", viewModel.getSubject());
    assertEquals("Desc", viewModel.getDescription());
    assertEquals("Loc", viewModel.getLocation());
    assertEquals("PRIVATE", viewModel.getStatus());
  }

  @Test
  public void testBuilderDefaultValues() {
    EventViewModel viewModel = EventViewModelImpl.builder()
        .subject("Event")
        .start(LocalDateTime.of(2025, 5, 10, 10, 0))
        .end(LocalDateTime.of(2025, 5, 10, 11, 0))
        .build();

    assertFalse("Default isAllDay should be false", viewModel.isAllDay());
    assertEquals("Default status should be PUBLIC", "PUBLIC", viewModel.getStatus());
  }

  @Test
  public void testBuilderSettingStatusToNull() {
    EventViewModel viewModel = EventViewModelImpl.builder()
        .subject("Event")
        .start(LocalDateTime.of(2025, 5, 10, 10, 0))
        .end(LocalDateTime.of(2025, 5, 10, 11, 0))
        .status(null)
        .build();

    assertNull("Status should be null when explicitly set to null", viewModel.getStatus());
  }

  @Test
  public void testBuilderMultipleFieldsInAnyOrder() {
    LocalDateTime start = LocalDateTime.of(2025, 5, 10, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 5, 10, 11, 0);

    // Setting fields in non-standard order
    EventViewModel viewModel = EventViewModelImpl.builder()
        .location("Room A")
        .status("PRIVATE")
        .end(end)
        .description("Important meeting")
        .subject("Board Meeting")
        .start(start)
        .isAllDay(false)
        .build();

    assertEquals("Board Meeting", viewModel.getSubject());
    assertEquals("Important meeting", viewModel.getDescription());
    assertEquals("Room A", viewModel.getLocation());
    assertEquals("PRIVATE", viewModel.getStatus());
  }
}
