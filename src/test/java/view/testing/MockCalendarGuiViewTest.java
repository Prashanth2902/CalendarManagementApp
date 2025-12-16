package view.testing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import controller.CalendarGuiControllerImpl;
import java.time.LocalDate;
import java.time.LocalDateTime;
import model.testing.FakeAppendable;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for MockCalendarGuiView to ensure the mock works correctly.
 * Also demonstrates how to use MockCalendarGuiView to test the controller.
 */
public class MockCalendarGuiViewTest {

  private StringBuilder log;
  private MockCalendarGuiView mockView;

  /**
   * Setup.
   */
  @Before
  public void setUp() {
    log = new StringBuilder();
    mockView = new MockCalendarGuiView(log);
  }

  // ===== Tests for Normal Logging Behavior =====

  @Test
  public void testAddFeaturesLogsCorrectly() {
    CalendarGuiControllerImpl controller = new CalendarGuiControllerImpl();

    mockView.addFeatures(controller);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("addFeatures"));
    assertTrue(logOutput.contains("features"));
  }

  @Test
  public void testAddFeaturesStoresReference() {
    CalendarGuiControllerImpl controller = new CalendarGuiControllerImpl();

    mockView.addFeatures(controller);

    assertNotNull(mockView.getFeatures());
    assertEquals(controller, mockView.getFeatures());
  }

  @Test
  public void testAddFeaturesWithNullLogsNull() {
    mockView.addFeatures(null);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("addFeatures(null)"));
  }

  @Test
  public void testRefreshDisplayLogsCorrectly() {
    mockView.refreshDisplay();

    String logOutput = log.toString();
    assertTrue(logOutput.contains("refreshDisplay()"));
  }

  @Test
  public void testSetVisibleTrueLogsCorrectly() {
    mockView.setVisible(true);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("setVisible(true)"));
    assertTrue(mockView.isVisible());
  }

  @Test
  public void testSetVisibleFalseLogsCorrectly() {
    mockView.setVisible(false);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("setVisible(false)"));
    assertFalse(mockView.isVisible());
  }

  @Test
  public void testResetFocusLogsCorrectly() {
    mockView.resetFocus();

    String logOutput = log.toString();
    assertTrue(logOutput.contains("resetFocus()"));
  }

  @Test
  public void testMultipleCallsAppendToLog() {
    mockView.refreshDisplay();
    mockView.setVisible(true);
    mockView.resetFocus();

    String logOutput = log.toString();
    assertTrue(logOutput.contains("refreshDisplay"));
    assertTrue(logOutput.contains("setVisible"));
    assertTrue(logOutput.contains("resetFocus"));
  }

  // ===== Tests for Exception Handling (Catch Blocks) Using FakeAppendable =====

  @Test(expected = IllegalStateException.class)
  public void testAddFeaturesCatchBlock() {
    MockCalendarGuiView fakeView = new MockCalendarGuiView(new FakeAppendable());
    CalendarGuiControllerImpl controller = new CalendarGuiControllerImpl();

    fakeView.addFeatures(controller);
    // Should throw IllegalStateException due to IOException
  }

  @Test(expected = IllegalStateException.class)
  public void testRefreshDisplayCatchBlock() {
    MockCalendarGuiView fakeView = new MockCalendarGuiView(new FakeAppendable());

    fakeView.refreshDisplay();
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testSetVisibleCatchBlock() {
    MockCalendarGuiView fakeView = new MockCalendarGuiView(new FakeAppendable());

    fakeView.setVisible(true);
    // Should throw IllegalStateException
  }

  @Test(expected = IllegalStateException.class)
  public void testResetFocusCatchBlock() {
    MockCalendarGuiView fakeView = new MockCalendarGuiView(new FakeAppendable());

    fakeView.resetFocus();
    // Should throw IllegalStateException
  }

  // ===== Integration Tests (Controller + Mock View) =====

  @Test
  public void testControllerCallsAddFeaturesOnSetView() {
    CalendarGuiControllerImpl controller = new CalendarGuiControllerImpl();

    controller.setView(mockView);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("addFeatures"));
  }

  @Test
  public void testControllerRefreshesViewAfterCreateEvent() {
    CalendarGuiControllerImpl controller = new CalendarGuiControllerImpl();
    controller.setView(mockView);

    log.setLength(0); // Clear log after setView

    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);

    controller.createEvent("Meeting", start, end);

    String logOutput = log.toString();
    assertTrue(logOutput.contains("refreshDisplay"));
  }

  @Test
  public void testControllerRefreshesViewAfterCreateAllDayEvent() {
    CalendarGuiControllerImpl controller = new CalendarGuiControllerImpl();
    controller.setView(mockView);

    log.setLength(0); // Clear log

    controller.createAllDayEvent("Conference", LocalDate.of(2025, 11, 25));

    String logOutput = log.toString();
    assertTrue(logOutput.contains("refreshDisplay"));
  }

  @Test
  public void testControllerRefreshesViewAfterEditEvent() {
    CalendarGuiControllerImpl controller = new CalendarGuiControllerImpl();
    controller.setView(mockView);

    // First create an event
    LocalDateTime start = LocalDateTime.of(2025, 11, 25, 10, 0);
    LocalDateTime end = LocalDateTime.of(2025, 11, 25, 11, 0);
    controller.createEvent("Meeting", start, end);

    log.setLength(0); // Clear log

    // Edit the event
    controller.editSingleEvent("Meeting", start, end, "subject", "Updated Meeting");

    String logOutput = log.toString();
    assertTrue(logOutput.contains("refreshDisplay"));
  }

  @Test
  public void testControllerRefreshesViewAfterSwitchCalendar() {
    CalendarGuiControllerImpl controller = new CalendarGuiControllerImpl();
    controller.setView(mockView);

    // Create a new calendar
    controller.createCalendar("Work", "America/New_York");

    log.setLength(0); // Clear log

    // Switch to it
    controller.switchToCalendar("Work");

    String logOutput = log.toString();
    assertTrue(logOutput.contains("refreshDisplay"));
  }

  @Test
  public void testControllerRefreshesViewAfterCreateCalendar() {
    CalendarGuiControllerImpl controller = new CalendarGuiControllerImpl();
    controller.setView(mockView);

    log.setLength(0); // Clear log

    controller.createCalendar("Personal", "America/Los_Angeles");

    String logOutput = log.toString();
    assertTrue(logOutput.contains("refreshDisplay"));
  }

  @Test
  public void testViewVisibilityTracking() {
    // Initially not visible
    assertFalse(mockView.isVisible());

    mockView.setVisible(true);
    assertTrue(mockView.isVisible());

    mockView.setVisible(false);
    assertFalse(mockView.isVisible());
  }

  @Test
  public void testFeaturesReferenceTracking() {
    // Initially null
    assertNull(mockView.getFeatures());

    CalendarGuiControllerImpl controller = new CalendarGuiControllerImpl();
    mockView.addFeatures(controller);

    // Now should be set
    assertNotNull(mockView.getFeatures());
    assertEquals(controller, mockView.getFeatures());
  }

  @Test
  public void testSetViewCreatesProperConnection() {
    CalendarGuiControllerImpl controller = new CalendarGuiControllerImpl();

    controller.setView(mockView);

    // Verify bidirectional connection
    assertNotNull(mockView.getFeatures());
    assertEquals(controller, mockView.getFeatures());

    String logOutput = log.toString();
    assertTrue(logOutput.contains("addFeatures"));
  }
}
