import static org.junit.Assert.assertTrue;

import controller.CalendarControllerImpl;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import model.CalendarImpl;
import org.junit.After;
import org.junit.Test;
import view.CalendarViewImpl;

/**
 * Controller Tester.
 */
public class CalendarControllerImplTest {

  /**
   * Helper: one command → InputStream for go(InputStream).
   */
  private static InputStream cmd(String s) {
    return new ByteArrayInputStream((s + "\n").getBytes(StandardCharsets.UTF_8));
  }

  /**
   * Cleanup method to delete any CSV/ICS files created during tests.
   * Runs after each test to ensure clean filesystem state.
   */
  @After
  public void cleanup() {
    // List of common test files that may be created
    String[] testFiles = {
        "calendar.csv",
        "test.csv",
        "empty.csv",
        "calendar.ics",
        "calendar.ical"
    };

    // Delete each file if it exists
    for (String filename : testFiles) {
      File file = new File(filename);
      if (file.exists()) {
        file.delete();
      }
    }
  }

  @Test
  public void lineByLine_create_print_exit() {
    StringBuilder out = new StringBuilder();
    CalendarImpl model = new CalendarImpl();
    CalendarViewImpl view = new CalendarViewImpl(out);
    CalendarControllerImpl controller = new CalendarControllerImpl(model, view);

    controller.go(cmd("create event \"Standup\" from 2025-10-30T09:30 to 2025-10-30T10:00"));
    controller.go(cmd("print events on 2025-10-30"));
    controller.go(cmd("exit"));

    String s = out.toString();
    assertTrue(s.contains("Standup"));
    assertTrue(s.contains("09:30"));
    assertTrue(s.contains("10:00"));
  }

  @Test
  public void seriesFornTimesPrintRangeThenExit() {
    StringBuilder out = new StringBuilder();
    CalendarImpl model = new CalendarImpl();
    CalendarViewImpl view = new CalendarViewImpl(out);
    CalendarControllerImpl controller = new CalendarControllerImpl(model, view);

    controller.go(cmd("create event \"Gym\" from 2025-11-03T18:00 "
        + "to 2025-11-03T19:00 repeats MWF for 3 times"));
    controller.go(cmd("print events from 2025-11-03T00:00 to 2025-11-10T23:59"));
    controller.go(cmd("exit"));

    String s = out.toString();
    assertTrue(s.contains("Gym"));
    assertTrue(s.contains("2025-11-03"));
    assertTrue(s.contains("2025-11-05"));
    assertTrue(s.contains("2025-11-07"));
  }

  @Test
  public void series_untilDate_busyChecks_then_exit() {
    StringBuilder out = new StringBuilder();
    CalendarImpl model = new CalendarImpl();
    CalendarViewImpl view = new CalendarViewImpl(out);
    CalendarControllerImpl controller = new CalendarControllerImpl(model, view);

    controller.go(cmd("create event \"Class\" from 2025-11-04T14:00 to "
        + "2025-11-04T15:15 repeats TR until 2025-11-18"));
    controller.go(cmd("show status on 2025-11-06T14:30"));
    controller.go(cmd("show status on 2025-11-06T16:00"));
    controller.go(cmd("exit"));

    String s = out.toString().toLowerCase();
    assertTrue(s.contains("busy"));
    assertTrue(s.contains("available"));
  }

  @Test
  public void uniquenessCollision_reportsError_andContinues_then_exit() {
    StringBuilder out = new StringBuilder();
    CalendarImpl model = new CalendarImpl();
    CalendarViewImpl view = new CalendarViewImpl(out);
    CalendarControllerImpl controller = new CalendarControllerImpl(model, view);

    controller.go(cmd("create event \"Team Sync\" from 2025-11-01T10:00 to 2025-11-01T10:30"));
    controller.go(cmd("create event \"Team Sync\" from 2025-11-01T10:00 "
        + "to 2025-11-01T10:30"));
    controller.go(cmd("print events on 2025-11-01"));
    controller.go(cmd("exit"));

    String s = out.toString().toLowerCase();
    assertTrue(s.contains("error"));
    assertTrue(s.contains("team sync"));
  }

  @Test
  public void invalidCommand_reportsWhichAndWhy_thenNextCommandsRun_then_exit() {
    StringBuilder out = new StringBuilder();
    CalendarImpl model = new CalendarImpl();
    CalendarViewImpl view = new CalendarViewImpl(out);
    CalendarControllerImpl controller = new CalendarControllerImpl(model, view);

    controller.go(cmd("creat event \"Typo\" from 2025-11-02T10:00 to 2025-11-02T11:00"));
    controller.go(cmd("create event \"OK\" from 2025-11-02T12:00 to 2025-11-02T13:00"));
    controller.go(cmd("print events on 2025-11-02"));
    controller.go(cmd("exit"));

    String s = out.toString();
    assertTrue(s.toLowerCase().contains("error"));
    assertTrue(s.contains("OK"));
  }

  @Test
  public void printRange_includesOverlappingAcrossDays_then_exit() {
    StringBuilder out = new StringBuilder();
    CalendarImpl model = new CalendarImpl();
    CalendarViewImpl view = new CalendarViewImpl(out);
    CalendarControllerImpl controller = new CalendarControllerImpl(model, view);

    controller.go(cmd("create event \"D1\" from 2025-11-01T20:00 to 2025-11-01T22:00"));
    controller.go(cmd("create event \"D2\" from 2025-11-02T09:00 to 2025-11-02T10:00"));
    controller.go(cmd("print events from 2025-11-01T00:00 to 2025-11-02T23:59"));
    controller.go(cmd("exit"));

    String s = out.toString();
    assertTrue(s.contains("D1"));
    assertTrue(s.contains("D2"));
  }

  @Test
  public void boundaryInclusive_statusChecks_then_exit() {
    StringBuilder out = new StringBuilder();
    CalendarImpl model = new CalendarImpl();
    CalendarViewImpl view = new CalendarViewImpl(out);
    CalendarControllerImpl controller = new CalendarControllerImpl(model, view);

    controller.go(cmd("create event \"Edge\" from 2025-11-05T08:00 to 2025-11-05T09:00"));
    controller.go(cmd("show status on 2025-11-05T08:00"));
    controller.go(cmd("show status on 2025-11-05T09:00"));
    controller.go(cmd("exit"));

    String s = out.toString().toLowerCase();
    assertTrue(s.contains("busy"));
    assertTrue(s.contains("busy"));
  }

  @Test
  public void export_printsAbsolutePath_whenEventsExist_then_exit() {
    StringBuilder out = new StringBuilder();
    CalendarImpl model = new CalendarImpl();
    CalendarViewImpl view = new CalendarViewImpl(out);
    CalendarControllerImpl controller = new CalendarControllerImpl(model, view);

    String filename = "calendar.csv";

    controller.go(cmd("create event \"Review\" from 2025-11-06T15:00 to 2025-11-06T16:00"));
    controller.go(cmd("export cal " + filename));
    controller.go(cmd("exit"));

    String s = out.toString().toLowerCase();
    assertTrue(s.contains(".csv"));
    assertTrue(s.contains("export"));

    // File will be cleaned up in @After cleanup() method
  }

}
