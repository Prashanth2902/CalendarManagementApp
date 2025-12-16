import controller.CalendarController;
import controller.CalendarControllerImpl;
import controller.CalendarGuiControllerImpl;
import java.io.FileNotFoundException;
import java.io.InputStream;
import view.CalendarGuiView;
import view.CalendarView;
import view.CalendarViewImpl;

/**
 * Program runner for the calendar application.
 * Supports three modes:
 * - GUI mode (no arguments): Opens graphical interface
 * - Interactive mode (--mode interactive): Text-based interactive shell
 * - Headless mode (--mode headless script.txt): Executes script file
 */
public class CalendarRunner {

  /**
   * Main method - entry point for the application.
   *
   * @param args command line arguments
   */
  public static void main(String[] args) {
    if (args.length == 0) {
      launchGui();
    } else {
      launchTextMode(args);
    }
  }

  /**
   * Launches the GUI mode using the Features callback pattern.
   * Creates controller and view, then connects them via setView().
   */
  private static void launchGui() {
    try {
      CalendarGuiControllerImpl controller = new CalendarGuiControllerImpl();
      CalendarGuiView view = new CalendarGuiView();
      controller.setView(view);
    } catch (Exception e) {
      System.err.println("Error launching GUI: " + e.getMessage());
      e.printStackTrace();
      System.exit(1);
    }
  }

  /**
   * Launches text-based mode (interactive or headless).
   * Maintains existing functionality from previous iterations.
   *
   * @param args command line arguments
   */
  private static void launchTextMode(String[] args) {
    try {
      InputStream input = InputFactory.createInputStream(args);
      CalendarView view = new CalendarViewImpl(System.out);
      CalendarController controller = new CalendarControllerImpl(view);
      controller.go(input);
      if (input != System.in) {
        input.close();
      }
    } catch (IllegalArgumentException e) {
      System.err.println("IllegalArgumentException: " + e.getMessage());
      System.exit(1);
    } catch (FileNotFoundException e) {
      System.err.println("FileNotFoundException: " + e.getMessage());
      System.exit(1);
    } catch (Exception e) {
      System.err.println("Error: " + e.getMessage());
      System.exit(1);
    }
  }
}
