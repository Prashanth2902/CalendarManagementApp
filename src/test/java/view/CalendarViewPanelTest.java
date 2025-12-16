package view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import controller.CalendarFeatures;
import controller.testing.MockCalendarGuiController;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.Test;

/**
 * Tests for CalendarViewPanel calculation logic.
 * Tests mathematical calculations for time-to-pixel conversions and event height calculations.
 */
public class CalendarViewPanelTest {

  // Create testable subclass since CalendarViewPanel is abstract
  private static class TestableCalendarViewPanel extends CalendarViewPanel {
    public TestableCalendarViewPanel(CalendarFeatures features) {
      super();
    }

    @Override
    public void refresh() {
      // Stub
    }

    @Override
    public void setFocusDate(LocalDate date) {
      this.focusDate = date;
    }

    // Expose protected methods for testing
    public int testTimeToPixels(LocalTime time, int hourHeight) {
      return timeToPixels(time, hourHeight);
    }

    public int testCalculateEventHeight(LocalTime start, LocalTime end, int hourHeight) {
      return calculateEventHeight(start, end, hourHeight);
    }

    // Note: handleEventClick() now requires CalendarGuiView parameter
    // and opens a dialog, so it's not unit-testable in isolation.
    // This is GUI behavior that's tested manually, not in unit tests.
  }

  @Test
  public void testTimeToPixelsEightAm() {
    StringBuilder log = new StringBuilder();
    MockCalendarGuiController mockController = new MockCalendarGuiController(log);

    TestableCalendarViewPanel panel = new TestableCalendarViewPanel(mockController);

    // 8:00 AM should be at pixel 480 (8 hours * 60 pixels/hour)
    int pixels = panel.testTimeToPixels(LocalTime.of(8, 0), 60);
    assertEquals(480, pixels);
  }

  @Test
  public void testTimeToPixelsNineThirtyAm() {
    StringBuilder log = new StringBuilder();
    MockCalendarGuiController mockController = new MockCalendarGuiController(log);

    TestableCalendarViewPanel panel = new TestableCalendarViewPanel(mockController);

    // 9:30 AM should be at pixel 570 (9.5 hours * 60 pixels/hour)
    int pixels = panel.testTimeToPixels(LocalTime.of(9, 30), 60);
    assertEquals(570, pixels);
  }

  @Test
  public void testTimeToPixelsNoon() {
    StringBuilder log = new StringBuilder();
    MockCalendarGuiController mockController = new MockCalendarGuiController(log);

    TestableCalendarViewPanel panel = new TestableCalendarViewPanel(mockController);

    // 12:00 PM should be at pixel 720 (12 hours * 60 pixels/hour)
    int pixels = panel.testTimeToPixels(LocalTime.of(12, 0), 60);
    assertEquals(720, pixels);
  }

  @Test
  public void testTimeToPixelsMidnight() {
    StringBuilder log = new StringBuilder();
    MockCalendarGuiController mockController = new MockCalendarGuiController(log);

    TestableCalendarViewPanel panel = new TestableCalendarViewPanel(mockController);

    // 12:00 AM (midnight) should be at pixel 0
    int pixels = panel.testTimeToPixels(LocalTime.of(0, 0), 60);
    assertEquals(0, pixels);
  }

  @Test
  public void testTimeToPixelsDifferentHourHeight() {
    StringBuilder log = new StringBuilder();
    MockCalendarGuiController mockController = new MockCalendarGuiController(log);

    TestableCalendarViewPanel panel = new TestableCalendarViewPanel(mockController);

    // 10:00 AM with 50 pixels per hour
    int pixels = panel.testTimeToPixels(LocalTime.of(10, 0), 50);
    assertEquals(500, pixels); // 10 * 50
  }

  @Test
  public void testCalculateEventHeightOneHour() {
    StringBuilder log = new StringBuilder();
    MockCalendarGuiController mockController = new MockCalendarGuiController(log);

    TestableCalendarViewPanel panel = new TestableCalendarViewPanel(mockController);

    // 1 hour event (9:00 AM to 10:00 AM)
    int height = panel.testCalculateEventHeight(
        LocalTime.of(9, 0),
        LocalTime.of(10, 0),
        60
    );
    assertEquals(60, height);
  }

  @Test
  public void testCalculateEventHeightThirtyMinutes() {
    StringBuilder log = new StringBuilder();
    MockCalendarGuiController mockController = new MockCalendarGuiController(log);

    TestableCalendarViewPanel panel = new TestableCalendarViewPanel(mockController);

    // 30 minute event (2:00 PM to 2:30 PM)
    int height = panel.testCalculateEventHeight(
        LocalTime.of(14, 0),
        LocalTime.of(14, 30),
        60
    );
    assertEquals(30, height);
  }

  @Test
  public void testCalculateEventHeightTwoAndHalfHours() {
    StringBuilder log = new StringBuilder();
    MockCalendarGuiController mockController = new MockCalendarGuiController(log);

    TestableCalendarViewPanel panel = new TestableCalendarViewPanel(mockController);

    // 2.5 hour event (10:00 AM to 12:30 PM)
    int height = panel.testCalculateEventHeight(
        LocalTime.of(10, 0),
        LocalTime.of(12, 30),
        60
    );
    assertEquals(150, height); // 2.5 * 60
  }

  @Test
  public void testCalculateEventHeightFifteenMinutes() {
    StringBuilder log = new StringBuilder();
    MockCalendarGuiController mockController = new MockCalendarGuiController(log);

    TestableCalendarViewPanel panel = new TestableCalendarViewPanel(mockController);

    // 15 minute event
    int height = panel.testCalculateEventHeight(
        LocalTime.of(9, 0),
        LocalTime.of(9, 15),
        60
    );
    assertEquals(15, height); // 0.25 * 60
  }

  @Test
  public void testCalculateEventHeightDifferentHourHeight() {
    StringBuilder log = new StringBuilder();
    MockCalendarGuiController mockController = new MockCalendarGuiController(log);

    TestableCalendarViewPanel panel = new TestableCalendarViewPanel(mockController);

    // 1 hour event with 50 pixels per hour
    int height = panel.testCalculateEventHeight(
        LocalTime.of(9, 0),
        LocalTime.of(10, 0),
        50
    );
    assertEquals(50, height);
  }

  @Test
  public void testCalculateEventHeightThreeHours() {
    StringBuilder log = new StringBuilder();
    MockCalendarGuiController mockController = new MockCalendarGuiController(log);

    TestableCalendarViewPanel panel = new TestableCalendarViewPanel(mockController);

    // 3 hour event
    int height = panel.testCalculateEventHeight(
        LocalTime.of(13, 0),
        LocalTime.of(16, 0),
        60
    );
    assertEquals(180, height); // 3 * 60
  }

  @Test
  public void testGetFocusDate() {
    StringBuilder log = new StringBuilder();
    MockCalendarGuiController mockController = new MockCalendarGuiController(log);

    TestableCalendarViewPanel panel = new TestableCalendarViewPanel(mockController);

    // Should return the current focus date
    LocalDate focusDate = panel.getFocusDate();
    assertNotNull(focusDate);
  }

  @Test
  public void testGetFocusDateAfterSet() {
    StringBuilder log = new StringBuilder();
    MockCalendarGuiController mockController = new MockCalendarGuiController(log);

    TestableCalendarViewPanel panel = new TestableCalendarViewPanel(mockController);

    LocalDate testDate = LocalDate.of(2025, 6, 15);
    panel.setFocusDate(testDate);

    assertEquals(testDate, panel.getFocusDate());
  }

  @Test
  public void testConstructorSetsDefaultFocusDate() {
    StringBuilder log = new StringBuilder();
    MockCalendarGuiController mockController = new MockCalendarGuiController(log);

    TestableCalendarViewPanel panel = new TestableCalendarViewPanel(mockController);

    // Focus date should be set to today by default
    assertNotNull(panel.getFocusDate());
    assertEquals(LocalDate.now(), panel.getFocusDate());
  }
}
