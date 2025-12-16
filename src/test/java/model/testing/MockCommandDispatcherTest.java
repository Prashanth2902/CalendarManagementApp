package model.testing;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import controller.CommandDispatcher;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import model.CalendarManager;
import org.junit.Before;
import org.junit.Test;
import util.CommandParser;

/**
 * Test class for CommandDispatcher using MockCalendarManagerImpl
 * to verify that the dispatcher correctly delegates to CalendarManager methods.
 */
public class MockCommandDispatcherTest {

  private StringBuilder log;
  private MockCalendarManagerImpl mockManager;
  private CommandParser parser;
  private CommandDispatcher dispatcher;

  /**
   * setup.
   */
  @Before
  public void setUp() {
    log = new StringBuilder();
    mockManager = new MockCalendarManagerImpl(log);
    dispatcher = new CommandDispatcher(mockManager);
  }

  /**
   * Test that handleCreateCalendar delegates to CalendarManager.createCalendar().
   */
  @Test
  public void testHandleCreateCalendarDelegatesToManager() {
    String command = "create calendar --name WorkCal --timezone America/New_York";

    String result = dispatcher.dispatch(command);

    assertTrue(log.toString().contains("createCalendar()"));
  }

  /**
   * Test that handleCreateCalendar with invalid command shows error.
   */
  @Test
  public void testHandleCreateCalendarInvalidCommand() {
    String command = "create calendar --name";
    String result = dispatcher.dispatch(command);
    assertTrue(result.toLowerCase().contains("error"));
  }

  /**
   * Test that handleUseCalendar delegates to CalendarManager.useCalendar().
   */
  @Test
  public void testHandleUseCalendarDelegatesToManager() {
    String command = "use calendar --name WorkCal";

    String result = "";
    dispatcher.dispatch(command);

    assertTrue("Log should contain useCalendar()",
        log.toString().contains("useCalendar()"));
  }

  /**
   * Test that handleEditCalendar delegates to CalendarManager.editCalendar().
   */
  @Test
  public void testHandleEditCalendarDelegatesToManager() {
    String command = "edit calendar --name WorkCal --property name NewName";

    String result = dispatcher.dispatch(command);

    assertTrue("Log should contain editCalendar()",
        log.toString().contains("editCalendar()"));
  }

  /**
   * Test that handleEditCalendar with timezone property delegates correctly.
   */
  @Test
  public void testHandleEditCalendarTimezone() {
    String command = "edit calendar --name MyCal --property timezone America/Chicago";

    String result = dispatcher.dispatch(command);

    assertTrue("Log should contain editCalendar()",
        log.toString().contains("editCalendar()"));
  }

  /**
   * Test that handleEditCalendar with invalid command shows error.
   */
  @Test
  public void testHandleEditCalendarInvalidCommand() {
    String command = "edit calendar --name";

    String result = dispatcher.dispatch(command);

    assertTrue("Should contain error message",
        result.toLowerCase().contains("error"));
  }


  /**
   * Test that handleUseCalendar with invalid command shows error.
   */
  @Test
  public void testHandleUseCalendarInvalidCommand() {
    String command = "use calendar";

    String result = dispatcher.dispatch(command);

    assertTrue("Should contain error message",
        result.toLowerCase().contains("error"));
  }

  /**
   * Test that handleCopyEvent with invalid date shows error.
   */
  @Test
  public void testHandleCopyEventInvalidDate() {
    String command = "copy event \"Meeting\" from invalid-date "
        + "to calendar --name TargetCal";

    String result = dispatcher.dispatch(command);

    assertTrue("Should contain error message",
        result.toLowerCase().contains("error"));
  }

  /**
   * Test that handleCopyEventsOn with invalid date shows error.
   */
  @Test
  public void testHandleCopyEventsOnInvalidDate() {
    String command = "copy events on not-a-date to calendar --name TargetCal";

    String result = dispatcher.dispatch(command);

    assertTrue("Should contain error message",
        result.toLowerCase().contains("error"));
  }

  /**
   * Test that unknown commands are handled properly.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testUnknownCommand() {
    String command = "some invalid command";

    String result = dispatcher.dispatch(command);
  }

  /**
   * Test that the constructor properly initializes with mock manager.
   */
  @Test
  public void testConstructorWithMockManager() {
    StringBuilder testLog = new StringBuilder();
    MockCalendarManagerImpl testMock = new MockCalendarManagerImpl(testLog);

    CommandDispatcher testDispatcher = new CommandDispatcher(testMock);

    testDispatcher.dispatch("create calendar --name Test --timezone UTC");

    assertTrue("Should have called createCalendar()",
        testLog.toString().contains("createCalendar()"));
  }

  /**
   * Test that handleCopyEvent delegates to CalendarManager.copyEvent().
   */
  @Test
  public void testHandleCopyEventDelegatesToManager() {

    String command = "create calendar --name SourceCal --timezone America/New_York";
    dispatcher.dispatch(command);

    command = "create calendar --name TargetCal --timezone America/New_York";
    dispatcher.dispatch(command);

    dispatcher.dispatch("use calendar --name SourceCal");

    log.setLength(0);

    command = "copy event \"Meeting\" on 2025-11-20T10:00 "
        + "--target TargetCal to 2025-11-20T10:00";

    String result = dispatcher.dispatch(command);

    assertTrue("Log should contain copyEvent()",
        log.toString().contains("copyEvent()"));
  }

  /**
   * Test that handleCopyEventsOn delegates to CalendarManager.copyEventsOnDate().
   */
  @Test
  public void testHandleCopyEventsOnDelegatesToManager() {
    String command = "create calendar --name SourceCal --timezone America/New_York";
    dispatcher.dispatch(command);

    command = "create calendar --name TargetCal --timezone America/New_York";
    dispatcher.dispatch(command);

    dispatcher.dispatch("use calendar --name SourceCal");

    log.setLength(0);

    command = "copy events on 2025-11-20 "
        + "--target TargetCal to 2025-11-20";

    String result = dispatcher.dispatch(command);

    assertTrue("Log should contain copyEventsOnDate()",
        log.toString().contains("copyEventsOnDate()"));
  }

  /**
   * Test that handleCopyEventsBetween delegates to CalendarManager.copyEventsBetweenDates().
   */
  @Test
  public void testHandleCopyEventsBetweenDelegatesToManager() {
    String command = "create calendar --name SourceCal --timezone America/New_York";
    dispatcher.dispatch(command);

    command = "create calendar --name TargetCal --timezone America/New_York";
    dispatcher.dispatch(command);

    dispatcher.dispatch("use calendar --name SourceCal");

    log.setLength(0);

    command = "copy events between 2025-11-20 and 2025-11-25 "
        + "--target TargetCal to 2025-11-21";

    String result = dispatcher.dispatch(command);

    System.out.println(result);

    assertTrue("Log should contain copyEventsBetweenDates()",
        log.toString().contains("copyEventsBetweenDates()"));
  }

  /**
   * Test that checks useCalendar.
   */
  @Test
  public void testUseCalendar() {
    String command = "create calendar --name SourceCal --timezone America/New_York";
    dispatcher.dispatch(command);

    String result = dispatcher.dispatch("use calendar --name SourceCal");

    assertTrue(log.toString().contains("useCalendar()"));
  }

  /**
   * Test that checks useCalendar.
   */
  @Test
  public void testNullCopyEventsBetween() {
    String command = "copy events between not-a-date to calendar --name TargetCal";

    String result = dispatcher.dispatch(command);

    assertTrue("Should contain error message",
        result.toLowerCase().contains("error"));
  }

  @Test(expected = IllegalStateException.class)
  public void testIoExceptionsMockCalendarManager() {
    CalendarManager mockCalendarManager = new MockCalendarManagerImpl(new FakeAppendable());

    try {
      mockCalendarManager.createCalendar("Test", String.valueOf(ZoneId.systemDefault()));
      fail();
    } catch (IllegalStateException e) {
      // Expected.
    }

    try {
      mockCalendarManager.editCalendar("Test", "", "");
      fail();
    } catch (IllegalStateException e) {
      // Expected.
    }

    try {
      mockCalendarManager.useCalendar("Test");
      fail();
    } catch (IllegalStateException e) {
      // Expected.
    }

    try {
      mockCalendarManager.copyEventsOnDate("Test", LocalDate.now(), "Test", LocalDate.now());
      fail();
    } catch (IllegalStateException e) {
      // Expected.
    }

    try {
      mockCalendarManager.copyEvent(
          "Test", "Test", LocalDateTime.now(), "Test", LocalDateTime.now());
      fail();
    } catch (IllegalStateException e) {
      // Expected.
    }

    try {
      mockCalendarManager.copyEventsBetweenDates(
          "Test", LocalDate.now(), LocalDate.now(), "Test", LocalDate.now());
      fail();
    } catch (IllegalStateException e) {
      // Expected.
    }

    throw new IllegalStateException("All methods tested");

  }
}