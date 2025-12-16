import static org.junit.Assert.assertTrue;

import controller.CalendarControllerImpl;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import model.CalendarImpl;
import org.junit.Before;
import org.junit.Test;
import view.CalendarViewImpl;

/**
 * New test class for CalendarControllerImpl focusing on basic controller behavior.
 */
public class CalendarControllerImplNewTest {

  private StringBuilder output;
  private CalendarImpl model;
  private CalendarViewImpl view;
  private CalendarControllerImpl controller;

  /**
   * Helper method to create an InputStream from a string command.
   */
  private InputStream createInput(String command) {
    return new ByteArrayInputStream(command.getBytes(StandardCharsets.UTF_8));
  }

  /**
   * Setup.
   */
  @Before
  public void setUp() {
    output = new StringBuilder();
    model = new CalendarImpl();
    view = new CalendarViewImpl(output);
    controller = new CalendarControllerImpl(model, view);
  }

  /**
   * Test that the controller starts properly and displays welcome messages.
   */
  @Test
  public void testControllerStartsAndDisplaysWelcomeMessage() {
    String input = "exit\n";
    controller.go(createInput(input));

    String result = output.toString();
    assertTrue(result.contains("Calendar Application Started"));
    assertTrue(result.contains("Type 'exit' to quit"));
    assertTrue(result.contains("Exiting"));
  }

  /**
   * Test that the controller processes a simple create command successfully.
   */
  @Test
  public void testControllerProcessesCreateCommand() {
    String input = "create event \"Meeting\" from 2025-11-15T10:00 to 2025-11-15T11:00\n"
        + "exit\n";
    controller.go(createInput(input));

    String result = output.toString();
    assertTrue(result.contains("create event"));
    assertTrue(result.contains("Meeting"));
  }

  /**
   * Test catch block with a command that causes processing errors.
   * This tests error handling for malformed commands.
   */
  @Test
  public void testCatchBlockWithMalformedCommand() {
    String input = "create event \"Invalid\" from invalid-date to invalid-date\n"
        + "exit\n";

    controller.go(createInput(input));

    String result = output.toString().toLowerCase();
    assertTrue(result.contains("error"));
    assertTrue(result.contains("exiting"));
  }

  /**
   * Test that empty commands are ignored (continue statement in go()).
   */
  @Test
  public void testEmptyCommandsAreIgnored() {
    String input = "\n\n  \n\nexit\n";
    controller.go(createInput(input));

    String result = output.toString();
    assertTrue(result.contains("Calendar Application Started"));
    assertTrue(result.contains("Exiting"));
  }

  @Test
  public void testDefaultContstructor() {
    controller = new CalendarControllerImpl(view);
  }

  /**
   * Test that scanner is properly closed after execution.
   * This kills the surviving mutant at line 71 (scanner.close()).
   */
  @Test
  public void testScannerClosedAfterExecution() {
    // Custom InputStream that tracks if it's closed
    class TrackableInputStream extends ByteArrayInputStream {
      private boolean closed = false;

      public TrackableInputStream(byte[] buf) {
        super(buf);
      }

      @Override
      public void close() throws java.io.IOException {
        this.closed = true;
        super.close();
      }

      public boolean isClosed() {
        return closed;
      }
    }

    // Arrange
    TrackableInputStream trackableInput = new TrackableInputStream("exit\n".getBytes());
    CalendarViewImpl testView = new CalendarViewImpl(new StringBuilder());
    CalendarControllerImpl testController = new CalendarControllerImpl(testView);

    // Act
    testController.go(trackableInput);

    // Assert - verify scanner was closed (which closes the input stream)
    assertTrue("Scanner should be closed after go() completes",
        trackableInput.isClosed());
  }

  /**
   * Test that scanner is closed even when file ends without exit command.
   * This ensures resource cleanup happens in all scenarios.
   */
  @Test
  public void testScannerClosedEvenWithoutExit() {
    class TrackableInputStream extends ByteArrayInputStream {
      private boolean closed = false;

      public TrackableInputStream(byte[] buf) {
        super(buf);
      }

      @Override
      public void close() throws java.io.IOException {
        this.closed = true;
        super.close();
      }

      public boolean isClosed() {
        return closed;
      }
    }

    // File that ends without exit command
    String command = "create event Meeting from 2025-01-15T10:00 to 2025-01-15T11:00\n";
    TrackableInputStream trackableInput = new TrackableInputStream(command.getBytes());
    CalendarViewImpl testView = new CalendarViewImpl(new StringBuilder());
    CalendarControllerImpl testController = new CalendarControllerImpl(testView);

    // Act
    testController.go(trackableInput);

    // Assert
    assertTrue("Scanner should be closed even without exit",
        trackableInput.isClosed());
  }
}
