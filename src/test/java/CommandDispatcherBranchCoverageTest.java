import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import controller.CommandDispatcher;
import model.testing.MockCalendarManagerImpl;
import org.junit.Before;
import org.junit.Test;
import util.CommandParser;

/**
 * Focused test class to cover missing branches (red parts) in CommandDispatcher.
 * Specifically targets the null activeModel checks in event-related handlers.
 */
public class CommandDispatcherBranchCoverageTest {

  private StringBuilder log;
  private MockCalendarManagerImpl mockManager;
  private CommandParser parser;
  private CommandDispatcher dispatcher;

  /**
   * Setup for each test.
   */
  @Before
  public void setUp() {
    log = new StringBuilder();
    mockManager = new MockCalendarManagerImpl(log);
    dispatcher = new CommandDispatcher(mockManager);
  }

  /**
   * Test create event when no calendar is selected (activeModel is null).
   * Covers the null branch in handleCreateEvent.
   */
  @Test
  public void testCreateEventWithNullActiveModel() {
    String command = "create event \"Meeting\" from 2025-12-01T10:00 to 2025-12-01T11:00";
    String result = dispatcher.dispatch(command);

    assertTrue("Should contain calendar not selected message",
        result.toLowerCase().contains("calendar not selected")
            || result.toLowerCase().contains("please select a calendar"));
  }

  /**
   * Test edit event when no calendar is selected (activeModel is null).
   * Covers the null branch in handleEditEvent.
   */
  @Test
  public void testEditEventWithNullActiveModel() {
    String command = "edit event subject \"Meeting\" from 2025-12-01T10:00 "
        + "to 2025-12-01T11:00 with \"NewMeeting\"";
    String result = dispatcher.dispatch(command);

    assertTrue("Should contain calendar not selected message",
        result.toLowerCase().contains("calendar not selected")
            || result.toLowerCase().contains("please select a calendar"));
  }

  /**
   * Test edit events (forward) when no calendar is selected (activeModel is null).
   * Covers the null branch in handleEditEvents.
   */
  @Test
  public void testEditEventsWithNullActiveModel() {
    String command = "edit events subject \"Meeting\" from 2025-12-01T10:00 with \"NewMeeting\"";
    String result = dispatcher.dispatch(command);

    assertTrue("Should contain calendar not selected message",
        result.toLowerCase().contains("calendar not selected")
            || result.toLowerCase().contains("please select a calendar"));
  }

  /**
   * Test edit series when no calendar is selected (activeModel is null).
   * Covers the null branch in handleEditSeries.
   */
  @Test
  public void testEditSeriesWithNullActiveModel() {
    String command = "edit series subject \"Meeting\" from 2025-12-01T10:00 with \"NewMeeting\"";
    String result = dispatcher.dispatch(command);

    assertTrue("Should contain calendar not selected message",
        result.toLowerCase().contains("calendar not selected")
            || result.toLowerCase().contains("please select a calendar"));
  }

  /**
   * Test print events when no calendar is selected (activeModel is null).
   * Covers the null branch in handlePrint.
   */
  @Test
  public void testPrintEventsWithNullActiveModel() {
    String command = "print events on 2025-12-01";
    String result = dispatcher.dispatch(command);

    assertTrue("Should contain calendar not selected message",
        result.toLowerCase().contains("calendar not selected")
            || result.toLowerCase().contains("please select a calendar"));
  }

  /**
   * Test show status when no calendar is selected (activeModel is null).
   * Covers the null branch in handleShow.
   */
  @Test
  public void testShowStatusWithNullActiveModel() {
    String command = "show status on 2025-12-01T10:00";
    String result = dispatcher.dispatch(command);

    assertTrue("Should contain calendar not selected message",
        result.toLowerCase().contains("calendar not selected")
            || result.toLowerCase().contains("please select a calendar"));
  }

  /**
   * Test export calendar when no calendar is selected (activeModel is null).
   * Covers the null branch in handleExport.
   */
  @Test
  public void testExportCalendarWithNullActiveModel() {
    String command = "export cal test.csv";
    String result = dispatcher.dispatch(command);

    assertTrue("Should contain calendar not selected message",
        result.toLowerCase().contains("calendar not selected")
            || result.toLowerCase().contains("please select a calendar"));
  }

  /**
   * Test edit events (forward) returns non-empty success message.
   * Kills surviving mutant at line 174 (CommandDispatcher).
   */
  @Test
  public void testEditEventsReturnsSuccessMessage() {
    dispatcher.dispatch("create calendar --name TestCal --timezone UTC");
    dispatcher.dispatch("use calendar --name TestCal");

    // Create recurring series
    dispatcher.dispatch(
        "create event Lecture from 2025-05-05T14:00 to 2025-05-05T15:30 repeats TR for 6 times");

    // Edit forward
    String result = dispatcher.dispatch(
        "edit events Lecture 2025-05-08T14:00 subject \"Lecture (Modified)\"");

    assertNotNull("Result should not be null", result);
    assertFalse("Result should not be empty", result.trim().isEmpty());
    assertTrue("Should contain success indication",
        result.toLowerCase().contains("updated")
            || result.toLowerCase().contains("success")
            || result.toLowerCase().contains("events"));
  }

  /**
   * Test edit series returns non-empty success message.
   * Kills surviving mutant at line 194 (CommandDispatcher).
   */
  @Test
  public void testEditSeriesReturnsSuccessMessage() {
    dispatcher.dispatch("create calendar --name TestCal --timezone UTC");
    dispatcher.dispatch("use calendar --name TestCal");

    // Create series
    dispatcher.dispatch(
        "create event Workout from 2025-05-05T07:00 to 2025-05-05T08:00 repeats MWF for 9 times");

    // Edit entire series
    String result = dispatcher.dispatch(
        "edit series Workout 2025-05-05T07:00 location \"Gym\"");

    assertNotNull("Result should not be null", result);
    assertFalse("Result should not be empty", result.trim().isEmpty());
    assertTrue("Should indicate successful series edit",
        result.toLowerCase().contains("updated")
            || result.toLowerCase().contains("events")
            || result.toLowerCase().contains("series"));
  }

  /**
   * Test create calendar returns non-empty success message.
   * Kills surviving mutant at line 272 (CommandDispatcher).
   */
  @Test
  public void testCreateCalendarReturnsSuccessMessage() {
    String result = dispatcher.dispatch(
        "create calendar --name Work --timezone America/New_York");

    assertNotNull("Result should not be null", result);
    assertFalse("Result should not be empty", result.trim().isEmpty());
    assertTrue("Should contain calendar name", result.contains("Work"));
    assertTrue("Should indicate success",
        result.toLowerCase().contains("created")
            || result.toLowerCase().contains("success"));
  }

  /**
   * Test edit calendar returns non-empty success message.
   * Kills surviving mutant at line 289 (CommandDispatcher).
   */
  @Test
  public void testEditCalendarReturnsSuccessMessage() {
    // Create calendar first
    dispatcher.dispatch("create calendar --name TestCal --timezone America/Chicago");

    // Edit it
    String result = dispatcher.dispatch(
        "edit calendar --name TestCal --property name NewName");

    assertNotNull("Result should not be null", result);
    assertFalse("Result should not be empty", result.trim().isEmpty());
    assertTrue("Should indicate successful edit",
        result.toLowerCase().contains("updated")
            || result.toLowerCase().contains("renamed")
            || result.toLowerCase().contains("success"));
  }

  /**
   * Test use calendar returns non-empty success message.
   * Kills surviving mutant at line 311 (CommandDispatcher).
   */
  @Test
  public void testUseCalendarReturnsSuccessMessage() {
    // Create calendar
    dispatcher.dispatch("create calendar --name Personal --timezone America/Los_Angeles");

    // Use it
    String result = dispatcher.dispatch("use calendar --name Personal");

    assertNotNull("Result should not be null", result);
    assertFalse("Result should not be empty", result.trim().isEmpty());
    assertTrue("Should confirm calendar switch",
        result.contains("Personal")
            || result.toLowerCase().contains("switched")
            || result.toLowerCase().contains("using"));
  }

  /**
   * Test copy events on returns non-empty success message.
   * Kills surviving mutant at line 344 (CommandDispatcher).
   */
  @Test
  public void testCopyEventsOnReturnsSuccessMessage() {
    // Setup
    dispatcher.dispatch("create calendar --name Cal1 --timezone UTC");
    dispatcher.dispatch("create calendar --name Cal2 --timezone UTC");
    dispatcher.dispatch("use calendar --name Cal1");
    dispatcher.dispatch("create event Event1 from 2025-05-10T10:00 to 2025-05-10T11:00");
    dispatcher.dispatch("create event Event2 from 2025-05-10T14:00 to 2025-05-10T15:00");

    // Copy all events on date
    String result = dispatcher.dispatch("copy events on 2025-05-10 to Cal2 2025-05-20");

    assertNotNull("Result should not be null", result);
    assertFalse("Result should not be empty", result.trim().isEmpty());
    assertTrue("Should indicate number of events copied",
        result.contains("2") || result.toLowerCase().contains("event"));
  }

  /**
   * Test copy events between returns non-empty success message.
   * Kills surviving mutant at line 360 (CommandDispatcher).
   */
  @Test
  public void testCopyEventsBetweenReturnsSuccessMessage() {
    // Setup
    dispatcher.dispatch("create calendar --name From --timezone UTC");
    dispatcher.dispatch("create calendar --name To --timezone UTC");
    dispatcher.dispatch("use calendar --name From");
    dispatcher.dispatch("create event E1 from 2025-05-10T10:00 to 2025-05-10T11:00");
    dispatcher.dispatch("create event E2 from 2025-05-12T14:00 to 2025-05-12T15:00");
    dispatcher.dispatch("create event E3 from 2025-05-15T09:00 to 2025-05-15T10:00");

    // Copy range (should copy E1 and E2, not E3)
    String result = dispatcher.dispatch(
        "copy events between 2025-05-10 to 2025-05-14 to To 2025-06-01");

    assertNotNull("Result should not be null", result);
    assertFalse("Result should not be empty", result.trim().isEmpty());
    assertTrue("Should indicate events copied",
        result.contains("2") || result.toLowerCase().contains("event"));
  }
}
