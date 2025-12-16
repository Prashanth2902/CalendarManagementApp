import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Comprehensive test suite for InputFactory.
 * Tests all argument parsing scenarios and input stream creation modes.
 */
public class InputFactoryTest {

  private Path testDirectory;
  private String testFilePath;

  /**
   * Before.
   *
   * @throws IOException Exception since we are dealing with files.
   */
  @Before
  public void setUp() throws IOException {
    // Use system temp directory instead of creating in project root
    testDirectory = Files.createTempDirectory("test_input_");
    testFilePath = testDirectory.toString() + File.separator + "commands.txt";
    Files.write(new File(testFilePath).toPath(), "exit\n".getBytes());
  }

  /**
   * Destroy files after done.
   */
  @After
  public void tearDown() {
    deleteDirectory(testDirectory.toFile());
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

  @Test
  public void testCreateInputStreamModeInteractive() throws FileNotFoundException {
    String[] args = {"--mode", "interactive"};

    InputStream result = InputFactory.createInputStream(args);

    assertNotNull(result);
    assertEquals(System.in, result);
    assertSame(result, System.in);
  }

  @Test
  public void testCreateInputStreamModeInteractiveCaseInsensitive() throws FileNotFoundException {
    String[] args = {"--MODE", "INTERACTIVE"};

    InputStream result = InputFactory.createInputStream(args);

    assertNotNull(result);
    assertEquals(System.in, result);
  }

  @Test
  public void testCreateInputStreamModeInteractiveMixedCase() throws FileNotFoundException {
    String[] args = {"--MoDe", "InTeRaCtIvE"};

    InputStream result = InputFactory.createInputStream(args);

    assertNotNull(result);
    assertEquals(System.in, result);
  }

  @Test
  public void testCreateInputStreamModeHeadless() throws IOException {
    String[] args = {"--mode", "headless", testFilePath};

    InputStream result = InputFactory.createInputStream(args);

    assertNotNull(result);
    assertNotSame(result, System.in);
    assertNotSame(result, System.in);
    int firstByte = result.read();
    assertTrue(firstByte != -1);

    result.close();
  }

  @Test
  public void testCreateInputStreamModeHeadlessCaseInsensitive() throws IOException {
    String[] args = {"--MODE", "HEADLESS", testFilePath};

    InputStream result = InputFactory.createInputStream(args);

    assertNotNull(result);
    assertNotSame(result, System.in);

    result.close();
  }

  @Test
  public void testCreateInputStreamHeadlessMissingFile() {
    String[] args = {"--mode", "headless"};

    try {
      InputFactory.createInputStream(args);
      fail("Should have thrown IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Headless mode requires a file path"));
      assertEquals("Headless mode requires a file path", e.getMessage());
    } catch (FileNotFoundException e) {
      fail("Should have thrown IllegalArgumentException, not FileNotFoundException");
    }
  }

  @Test
  public void testCreateInputStreamHeadlessFileNotFound() {
    String[] args = {"--mode", "headless", "nonexistent.txt"};

    try {
      InputFactory.createInputStream(args);
      fail("Should have thrown FileNotFoundException");
    } catch (FileNotFoundException e) {
      assertTrue(e.getMessage().contains("nonexistent.txt"));
    } catch (IllegalArgumentException e) {
      fail("Should have thrown FileNotFoundException, not IllegalArgumentException");
    }
  }

  @Test
  public void testCreateInputStreamInvalidMode() {
    String[] args = {"--mode", "invalid"};

    try {
      InputFactory.createInputStream(args);
      fail("Should have thrown IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid mode"));
      assertTrue(e.getMessage().contains("invalid"));
      assertEquals("Invalid mode: invalid", e.getMessage());
    } catch (FileNotFoundException e) {
      fail("Should have thrown IllegalArgumentException, not FileNotFoundException");
    }
  }

  @Test
  public void testCreateInputStreamInvalidModeOtherValue() {
    String[] args = {"--mode", "batch"};

    try {
      InputFactory.createInputStream(args);
      fail("Should have thrown IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Invalid mode"));
      assertTrue(e.getMessage().contains("batch"));
    } catch (FileNotFoundException e) {
      fail("Should have thrown IllegalArgumentException");
    }
  }

  @Test
  public void testCreateInputStreamMissingModeFlag() {
    String[] args = {"somearg"};

    try {
      InputFactory.createInputStream(args);
      fail("Should have thrown IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Expected --mode flag"));
      assertEquals("Expected --mode flag", e.getMessage());
    } catch (FileNotFoundException e) {
      fail("Should have thrown IllegalArgumentException");
    }
  }

  @Test
  public void testCreateInputStreamTwoArgsNoModeFlag() {
    String[] args = {"arg1", "arg2"};

    try {
      InputFactory.createInputStream(args);
      fail("Should have thrown IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Expected --mode flag"));
    } catch (FileNotFoundException e) {
      fail("Should have thrown IllegalArgumentException");
    }
  }

  @Test
  public void testCreateInputStreamWrongFlag() {
    String[] args = {"--file", "interactive"};

    try {
      InputFactory.createInputStream(args);
      fail("Should have thrown IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("Expected --mode flag"));
    } catch (FileNotFoundException e) {
      fail("Should have thrown IllegalArgumentException");
    }
  }

  @Test
  public void testCreateInputStreamExtraArguments() throws IOException {
    String[] args = {"--mode", "headless", testFilePath, "extra", "args"};

    InputStream result = InputFactory.createInputStream(args);

    assertNotNull(result);
    assertNotSame(result, System.in);

    result.close();
  }

  @Test
  public void testCreateInputStreamExactlyTwoArgsInteractive() throws FileNotFoundException {
    String[] args = {"--mode", "interactive"};

    InputStream result = InputFactory.createInputStream(args);

    assertNotNull(result);
    assertEquals(System.in, result);
    assertEquals(2, args.length);
  }

  @Test
  public void testCreateInputStreamExactlyThreeArgsHeadless() throws IOException {
    String[] args = {"--mode", "headless", testFilePath};

    InputStream result = InputFactory.createInputStream(args);

    assertNotNull(result);
    assertEquals(3, args.length);

    result.close();
  }
}
