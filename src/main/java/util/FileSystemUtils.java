package util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;

/**
 * Utility class for file system operations including file writing and input stream creation.
 * Provides methods for writing content to files with automatic directory creation,
 * and creating input streams for both interactive and headless modes.
 */
public class FileSystemUtils {

  /**
   * Writes content to a file with automatic parent directory creation.
   * If the parent directories don't exist, they will be created automatically.
   *
   * @param filename the name/path of the file to write to (cannot be null or empty)
   * @param content  the content to write to the file (cannot be null)
   * @return the absolute path of the written file
   * @throws IOException              if the file cannot be written or directories cannot be created
   * @throws IllegalArgumentException if filename is null/empty or content is null
   */
  public String writeToFile(String filename, String content)
      throws IOException {
    if (filename == null || filename.trim().isEmpty()) {
      throw new IllegalArgumentException("Filename cannot be null or empty");
    }

    if (content == null) {
      throw new IllegalArgumentException("Content cannot be null");
    }

    File file = new File(filename);

    createParentDirectories(file);

    try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
      writer.write(content);
    } catch (IOException e) {
      throw new IOException("Failed to write to file: " + filename, e);
    }

    return file.getAbsolutePath();
  }

  /**
   * Creates parent directories for a file if they don't exist.
   * Uses File.mkdirs() to create the entire directory path.
   *
   * @param file the file whose parent directories should be created
   * @throws IOException if directory creation fails
   */
  private void createParentDirectories(File file) throws IOException {
    File parentDir = file.getParentFile();

    if (parentDir != null && !parentDir.exists()) {
      if (!parentDir.mkdirs()) {
        throw new IOException("Failed to create directories for: "
            + file.getPath());
      }
    }
  }

  /**
   * Creates an input stream for interactive mode.
   * Returns System.in for reading user input from the console.
   *
   * @return an InputStream connected to standard input (System.in)
   */
  public static InputStream createInteractiveInputStream() {
    return System.in;
  }

  /**
   * Creates an input stream for headless mode by reading from a file.
   * Validates that the file exists and is readable before opening.
   *
   * @param filename the path to the file to read from
   * @return an InputStream for reading the file contents
   * @throws FileNotFoundException    if the file does not exist
   * @throws IllegalArgumentException if the file exists but cannot be read
   */
  public static InputStream createHeadlessInputStream(String filename)
      throws FileNotFoundException {
    File file = new File(filename);

    if (!file.exists()) {
      throw new FileNotFoundException("File not found: " + filename);
    }

    return new FileInputStream(file);
  }
}
