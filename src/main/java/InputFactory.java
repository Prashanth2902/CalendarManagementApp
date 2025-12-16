import static util.FileSystemUtils.createHeadlessInputStream;
import static util.FileSystemUtils.createInteractiveInputStream;

import java.io.FileNotFoundException;
import java.io.InputStream;

/**
 * Factory class for creating input streams based on application mode.
 * Supports both interactive (System.in) and headless (file) modes.
 */
public class InputFactory {

  /**
   * Creates an InputStream based on command line arguments.
   *
   * @param args command line arguments
   * @return InputStream for reading commands
   * @throws IllegalArgumentException if arguments are invalid
   * @throws FileNotFoundException    if file not found in headless mode
   */
  public static InputStream createInputStream(String[] args)
      throws FileNotFoundException {
    if (args.length >= 2 && args[0].equalsIgnoreCase("--mode")) {
      String mode = args[1].toLowerCase();

      if ("interactive".equals(mode)) {
        return createInteractiveInputStream();
      } else if ("headless".equals(mode)) {
        if (args.length < 3) {
          throw new IllegalArgumentException(
              "Headless mode requires a file path");
        }
        return createHeadlessInputStream(args[2]);
      } else {
        throw new IllegalArgumentException("Invalid mode: " + mode);
      }
    }

    throw new IllegalArgumentException("Expected --mode flag");
  }


}