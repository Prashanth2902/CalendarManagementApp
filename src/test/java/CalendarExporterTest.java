import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import model.Event;
import model.EventImpl;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import util.CalendarExporter;

/**
 * Test class for CalendarExporter.
 * Tests export functionality and edge cases.
 */
public class CalendarExporterTest {

  private CalendarExporter exporter;
  private List<Event> testEvents;
  private List<String> filesToCleanup;
  private Path tempDirectory;

  /**
   * Setup.
   */
  @Before
  public void setUp() throws IOException {
    exporter = new CalendarExporter();
    filesToCleanup = new ArrayList<>();

    // Create temp directory for tests
    tempDirectory = Files.createTempDirectory("calendar_export_test_");

    Event event1 = new EventImpl.EventBuilder(
        "Meeting",
        LocalDateTime.of(2025, 11, 20, 10, 0),
        LocalDateTime.of(2025, 11, 20, 11, 0)
    ).build();

    Event event2 = new EventImpl.EventBuilder(
        "Lunch",
        LocalDateTime.of(2025, 11, 20, 12, 0),
        LocalDateTime.of(2025, 11, 20, 13, 0)
    ).build();

    testEvents = Arrays.asList(event1, event2);
  }

  /**
   * cleanup.
   */
  @After
  public void cleanup() {
    // Delete files first
    for (String filepath : filesToCleanup) {
      File file = new File(filepath);
      if (file.exists()) {
        file.delete();
      }
    }

    // Delete temp directory and its contents
    deleteDirectory(tempDirectory.toFile());

    // Clean up any legacy directories from old tests
    deleteEmptyDirectory("exports");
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

  private void deleteEmptyDirectory(String dirName) {
    File dir = new File(dirName);
    if (dir.exists() && dir.isDirectory()) {
      File[] files = dir.listFiles();
      if (files != null && files.length == 0) {
        dir.delete();
      }
    }
  }

  /**
   * Test successful export to CSV format.
   */
  @Test
  public void testExportToCsv() throws IOException {
    String filename = tempDirectory.toString() + File.separator + "test_export.csv";

    String result = exporter.export(testEvents, filename);
    filesToCleanup.add(result);

    assertNotNull("Result should not be null", result);
    assertTrue("Result should contain file path", result.contains(".csv"));

    File file = new File(result);
    assertTrue("File should exist", file.exists());
  }

  /**
   * Test successful export to ICS format.
   */
  @Test
  public void testExportToIcs() throws IOException {
    String filename = tempDirectory.toString() + File.separator + "test_export.ics";

    String result = exporter.export(testEvents, filename);
    filesToCleanup.add(result);

    assertNotNull("Result should not be null", result);
    assertTrue("Result should contain file path", result.contains(".ics"));

    File file = new File(result);
    assertTrue("File should exist", file.exists());
  }

  /**
   * Test successful export to ICAL format.
   */
  @Test
  public void testExportToIcal() throws IOException {
    String filename = tempDirectory.toString() + File.separator + "test_export.ical";

    String result = exporter.export(testEvents, filename);
    filesToCleanup.add(result);

    assertNotNull("Result should not be null", result);
    assertTrue("Result should contain file path", result.contains(".ical"));

    File file = new File(result);
    assertTrue("File should exist", file.exists());
  }

  /**
   * Test export with empty events list.
   */
  @Test
  public void testExportEmptyEventsList() throws IOException {
    String filename = tempDirectory.toString() + File.separator + "empty_export.csv";

    String result = exporter.export(new ArrayList<>(), filename);
    filesToCleanup.add(result);

    assertNotNull("Result should not be null", result);
    File file = new File(result);
    assertTrue("File should exist", file.exists());
  }

  /**
   * Test export with null filename - covers line 43.
   */
  @Test
  public void testExportNullFilename() {
    try {
      exporter.export(testEvents, null);
      fail("Should throw IllegalArgumentException for null filename");
    } catch (IllegalArgumentException e) {
      assertTrue("Error message should mention filename",
          e.getMessage().toLowerCase().contains("filename"));
    } catch (IOException e) {
      fail("Should throw IllegalArgumentException, not IOException");
    }
  }

  /**
   * Test export with empty filename - covers line 43.
   */
  @Test
  public void testExportEmptyFilename() {
    try {
      exporter.export(testEvents, "");
      fail("Should throw IllegalArgumentException for empty filename");
    } catch (IllegalArgumentException e) {
      assertTrue("Error message should mention filename",
          e.getMessage().toLowerCase().contains("filename"));
    } catch (IOException e) {
      fail("Should throw IllegalArgumentException, not IOException");
    }
  }

  /**
   * Test export with whitespace-only filename - covers line 43.
   */
  @Test
  public void testExportWhitespaceFilename() {
    try {
      exporter.export(testEvents, "   ");
      fail("Should throw IllegalArgumentException for whitespace filename");
    } catch (IllegalArgumentException e) {
      assertTrue("Error message should mention filename",
          e.getMessage().toLowerCase().contains("filename"));
    } catch (IOException e) {
      fail("Should throw IllegalArgumentException, not IOException");
    }
  }

  /**
   * Test export with null events list - covers line 46 (CRITICAL).
   */
  @Test
  public void testExportNullEvents() {
    try {
      exporter.export(null, "test.csv");
      fail("Should throw IllegalArgumentException for null events");
    } catch (IllegalArgumentException e) {
      assertTrue("Error message should mention events",
          e.getMessage().toLowerCase().contains("events"));
    } catch (IOException e) {
      fail("Should throw IllegalArgumentException, not IOException");
    }
  }

  /**
   * Test export with filename without extension - covers line 52 (CRITICAL).
   */
  @Test
  public void testExportNoExtension() {
    try {
      exporter.export(testEvents, "calendar");
      fail("Should throw IllegalArgumentException for missing extension");
    } catch (IllegalArgumentException e) {
      assertTrue("Error message should mention extension",
          e.getMessage().toLowerCase().contains("extension"));
    } catch (IOException e) {
      fail("Should throw IllegalArgumentException, not IOException");
    }
  }

  /**
   * Test export with filename ending with dot - covers line 52 & getFileExtension.
   */
  @Test
  public void testExportFilenameEndsWithDot() {
    try {
      exporter.export(testEvents, "calendar.");
      fail("Should throw IllegalArgumentException for filename ending with dot");
    } catch (IllegalArgumentException e) {
      assertTrue("Error message should mention extension",
          e.getMessage().toLowerCase().contains("extension"));
    } catch (IOException e) {
      fail("Should throw IllegalArgumentException, not IOException");
    }
  }

  /**
   * Test export with filename starting with dot (hidden file) - covers getFileExtension edge case.
   */
  @Test
  public void testExportHiddenFile() {
    try {
      exporter.export(testEvents, ".hiddenfile");
      fail("Should throw IllegalArgumentException for hidden file without extension");
    } catch (IllegalArgumentException e) {
      assertTrue("Error message should mention extension",
          e.getMessage().toLowerCase().contains("extension"));
    } catch (IOException e) {
      fail("Should throw IllegalArgumentException, not IOException");
    }
  }

  /**
   * Test export with unsupported file format - covers line 58 (CRITICAL).
   */
  @Test
  public void testExportUnsupportedFormat() {
    try {
      exporter.export(testEvents, "calendar.txt");
      fail("Should throw IllegalArgumentException for unsupported format");
    } catch (IllegalArgumentException e) {
      assertTrue("Error message should mention unsupported",
          e.getMessage().toLowerCase().contains("unsupported"));
      assertTrue("Error message should mention txt",
          e.getMessage().toLowerCase().contains("txt"));
    } catch (IOException e) {
      fail("Should throw IllegalArgumentException, not IOException");
    }
  }

  /**
   * Test export with another unsupported format.
   */
  @Test
  public void testExportUnsupportedFormatXml() {
    try {
      exporter.export(testEvents, "calendar.xml");
      fail("Should throw IllegalArgumentException for unsupported XML format");
    } catch (IllegalArgumentException e) {
      assertTrue("Error message should mention unsupported",
          e.getMessage().toLowerCase().contains("unsupported"));
    } catch (IOException e) {
      fail("Should throw IllegalArgumentException, not IOException");
    }
  }

  /**
   * Test that file extensions are case-insensitive.
   */
  @Test
  public void testExportCaseInsensitiveExtension() throws IOException {
    String filename = tempDirectory.toString() + File.separator + "test_export.CSV";

    String result = exporter.export(testEvents, filename);
    filesToCleanup.add(result);

    assertNotNull("Should handle uppercase extension", result);
    File file = new File(result);
    assertTrue("File should exist", file.exists());
  }

  /**
   * Test mixed case extension.
   */
  @Test
  public void testExportMixedCaseExtension() throws IOException {
    String filename = tempDirectory.toString() + File.separator + "test_export.IcS";

    String result = exporter.export(testEvents, filename);
    filesToCleanup.add(result);

    assertNotNull("Should handle mixed case extension", result);
    File file = new File(result);
    assertTrue("File should exist", file.exists());
  }

  /**
   * Test filename with multiple dots.
   */
  @Test
  public void testExportFilenameWithMultipleDots() throws IOException {
    String filename = tempDirectory.toString() + File.separator + "my.calendar.export.csv";

    String result = exporter.export(testEvents, filename);
    filesToCleanup.add(result);

    assertNotNull("Should handle multiple dots", result);
    File file = new File(result);
    assertTrue("File should exist", file.exists());
  }

  /**
   * Test filename with path using temp directory.
   */
  @Test
  public void testExportFilenameWithPath() throws IOException {
    // Create subdirectory in temp directory
    Path subDir = Files.createDirectory(tempDirectory.resolve("exports"));
    String filename = subDir + File.separator + "test_calendar.csv";

    String result = exporter.export(testEvents, filename);
    filesToCleanup.add(result);

    assertNotNull("Should handle path in filename", result);
    File file = new File(result);
    assertTrue("File should exist", file.exists());
  }
}
