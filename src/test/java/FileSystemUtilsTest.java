import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import util.FileSystemUtils;

/**
 * Comprehensive test suite for FileSystemUtils.
 * Tests file I/O operations, directory creation, and input stream handling.
 */
public class FileSystemUtilsTest {

  private FileSystemUtils fileSystemUtils;
  private String testDirectory;

  /**
   * setUp.
   */
  @Before
  public void setUp() {
    fileSystemUtils = new FileSystemUtils();
    testDirectory = "test_output_" + System.currentTimeMillis();
  }

  /**
   * tearDown.
   */
  @After
  public void tearDown() {
    deleteDirectory(new File(testDirectory));
  }

  private void deleteDirectory(File directory) {
    if (directory.exists()) {
      File[] files = directory.listFiles();
      if (files != null) {
        for (File file : files) {
          if (file.isDirectory()) {
            deleteDirectory(file);
          } else {
            file.delete();
          }
        }
      }
      directory.delete();
    }
  }

  @Test(expected = IllegalArgumentException.class)
  public void testWriteToFileNullFilename() throws IOException {
    fileSystemUtils.writeToFile(null, "content");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testWriteToFileEmptyFilename() throws IOException {
    fileSystemUtils.writeToFile("", "content");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testWriteToFileWhitespaceFilename() throws IOException {
    fileSystemUtils.writeToFile("   ", "content");
  }

  @Test(expected = IllegalArgumentException.class)
  public void testWriteToFileNullContent() throws IOException {
    fileSystemUtils.writeToFile("test.csv", null);
  }

  @Test
  public void testWriteToFileSuccess() throws IOException {
    String filename = testDirectory + "/test.csv";
    String content = "Subject,Date\nMeeting,2025-11-01";

    String absolutePath = fileSystemUtils.writeToFile(filename, content);

    assertNotNull(absolutePath);
    assertTrue(absolutePath.endsWith("test.csv"));

    File file = new File(filename);
    assertTrue(file.exists());

    String fileContent = new String(Files.readAllBytes(file.toPath()));
    assertEquals(content, fileContent);
  }

  @Test
  public void testWriteToFileCreatesParentDirectories() throws IOException {
    String filename = testDirectory + "/nested/deep/test.csv";
    String content = "Test content";

    String absolutePath = fileSystemUtils.writeToFile(filename, content);

    assertNotNull(absolutePath);

    File file = new File(filename);
    assertTrue(file.exists());
    assertTrue(file.getParentFile().exists());
    assertTrue(file.getParentFile().getParentFile().exists());
  }

  @Test
  public void testWriteToFileInCurrentDirectory() throws IOException {
    String filename = "test_current_dir.csv";
    String content = "Current directory test";

    try {
      String absolutePath = fileSystemUtils.writeToFile(filename, content);

      assertNotNull(absolutePath);

      File file = new File(filename);
      assertTrue(file.exists());

      String fileContent = new String(Files.readAllBytes(file.toPath()));
      assertEquals(content, fileContent);
    } finally {
      new File(filename).delete();
    }
  }

  @Test
  public void testWriteToFileOverwritesExisting() throws IOException {
    String filename = testDirectory + "/overwrite.csv";

    new File(testDirectory).mkdirs();

    fileSystemUtils.writeToFile(filename, "Original content");

    String absolutePath = fileSystemUtils.writeToFile(filename, "New content");

    assertNotNull(absolutePath);

    File file = new File(filename);
    String fileContent = new String(Files.readAllBytes(file.toPath()));
    assertEquals("New content", fileContent);
  }

  @Test
  public void testCreateInteractiveInputStream() {
    InputStream result = FileSystemUtils.createInteractiveInputStream();

    assertNotNull(result);
    assertEquals(System.in, result);
  }

  @Test(expected = FileNotFoundException.class)
  public void testCreateHeadlessInputStreamFileNotFound() throws FileNotFoundException {
    FileSystemUtils.createHeadlessInputStream("nonexistent_file.txt");
  }

  @Test
  public void testCreateHeadlessInputStreamSuccess() throws IOException {
    String filename = testDirectory + "/input.txt";
    String content = "test input content";

    new File(testDirectory).mkdirs();
    Files.write(Paths.get(filename), content.getBytes());

    InputStream inputStream = FileSystemUtils.createHeadlessInputStream(filename);

    assertNotNull(inputStream);

    BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
    String line = reader.readLine();
    assertEquals("test input content", line);

    reader.close();
  }

  @Test
  public void testWriteToFileEmptyContent() throws IOException {
    String filename = testDirectory + "/empty.csv";
    String content = "";

    String absolutePath = fileSystemUtils.writeToFile(filename, content);

    assertNotNull(absolutePath);

    File file = new File(filename);
    assertTrue(file.exists());
    assertEquals(0, file.length());
  }

  @Test
  public void testWriteToFileWithSpecialCharsInPath() throws IOException {
    String filename = testDirectory + "/file with spaces.csv";
    String content = "test";

    String absolutePath = fileSystemUtils.writeToFile(filename, content);

    assertNotNull(absolutePath);

    File file = new File(filename);
    assertTrue(file.exists());
  }

  @Test(expected = IOException.class)
  public void testWriteToFileIoExceptionDuringWrite() throws IOException {
    String directoryName = testDirectory + "/test_dir";
    new File(directoryName).mkdirs();

    fileSystemUtils.writeToFile(directoryName, "content");
  }

  @Test(expected = IOException.class)
  public void testCreateParentDirectoriesFailure() throws IOException {
    String conflictPath = testDirectory + "/conflict";

    new File(testDirectory).mkdirs();

    File conflictFile = new File(conflictPath);
    Files.write(conflictFile.toPath(), "blocker".getBytes());

    String filename = conflictPath + "/subdir/test.csv";
    fileSystemUtils.writeToFile(filename, "content");
  }
}
