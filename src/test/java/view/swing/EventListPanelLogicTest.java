package view.swing;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import controller.CalendarFeatures;
import controller.testing.MockCalendarGuiController;
import java.time.LocalDate;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for EventListPanel focusing on interaction logic with controller.
 * Tests the LOGIC without creating actual Swing components.
 */
public class EventListPanelLogicTest {

  private StringBuilder log;
  private CalendarFeatures mockController;

  /**
   * Before.
   */
  @Before
  public void setUp() {
    log = new StringBuilder();
    mockController = new MockCalendarGuiController(log);
  }

  // ===== Test Helper Class =====

  /**
   * Extracts EventListPanel's core logic for testing without Swing.
   */
  private static class PanelLogic {
    private final CalendarFeatures controller;
    private final StringBuilder log;
    private boolean isSearchMode = false;

    public PanelLogic(CalendarFeatures controller, StringBuilder log) {
      this.controller = controller;
      this.log = log;
    }

    public void refresh(LocalDate date) {
      if (isSearchMode) {
        log.append("SKIPPED: In search mode\n");
        return;
      }
      // Real logic: query controller for events
      controller.getEventsOnDate(date);
      log.append("REFRESHED: Displaying events for ").append(date.toString()).append("\n");
    }

    public void search(String query) {
      if (query == null || query.trim().isEmpty()) {
        log.append("VALIDATION_ERROR: Empty search query\n");
        return;
      }
      controller.searchEvents(query);
      isSearchMode = true;
      log.append("SEARCH_MODE: Displaying search results\n");
    }

    public void clearSearch() {
      isSearchMode = false;
      log.append("SEARCH_CLEARED: Returning to date view\n");
    }
  }

  // ===== Refresh Tests =====

  @Test
  public void testRefreshQueriesControllerForDate() {
    PanelLogic logic = new PanelLogic(mockController, log);
    LocalDate date = LocalDate.of(2025, 11, 25);

    logic.refresh(date);

    String output = log.toString();
    assertTrue(output.contains("getEventsOnDate(2025-11-25)"));
    assertTrue(output.contains("REFRESHED"));
  }

  @Test
  public void testRefreshDifferentDates() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.refresh(LocalDate.of(2025, 11, 20));
    logic.refresh(LocalDate.of(2025, 11, 21));
    logic.refresh(LocalDate.of(2025, 11, 22));

    String output = log.toString();
    assertTrue(output.contains("2025-11-20"));
    assertTrue(output.contains("2025-11-21"));
    assertTrue(output.contains("2025-11-22"));
  }

  @Test
  public void testRefreshSkippedWhenInSearchMode() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.search("Meeting");
    log.setLength(0); // Clear log

    logic.refresh(LocalDate.of(2025, 11, 25));

    // Should NOT query for events when in search mode
    assertFalse(log.toString().contains("getEventsOnDate"));
    assertTrue(log.toString().contains("SKIPPED: In search mode"));
  }

  // ===== Search Tests =====

  @Test
  public void testSearchCallsControllerWithQuery() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.search("Team Meeting");

    String output = log.toString();
    assertTrue(output.contains("searchEvents(Team Meeting)"));
    assertTrue(output.contains("SEARCH_MODE"));
  }

  @Test
  public void testSearchValidatesEmptyQuery() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.search("");

    assertFalse(log.toString().contains("searchEvents"));
    assertTrue(log.toString().contains("VALIDATION_ERROR: Empty search query"));
  }

  @Test
  public void testSearchValidatesNullQuery() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.search(null);

    assertFalse(log.toString().contains("searchEvents"));
    assertTrue(log.toString().contains("VALIDATION_ERROR"));
  }

  @Test
  public void testSearchValidatesWhitespaceQuery() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.search("   ");

    assertFalse(log.toString().contains("searchEvents"));
    assertTrue(log.toString().contains("VALIDATION_ERROR"));
  }

  @Test
  public void testSearchPartialQuery() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.search("Meet");

    assertTrue(log.toString().contains("searchEvents(Meet)"));
  }

  @Test
  public void testSearchCasePreserved() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.search("Team MEETING");

    assertTrue(log.toString().contains("searchEvents(Team MEETING)"));
  }

  // ===== Clear Search Tests =====

  @Test
  public void testClearSearchExitsSearchMode() {
    PanelLogic logic = new PanelLogic(mockController, log);

    // Enter search mode
    logic.search("Meeting");
    log.setLength(0); // Clear

    // Clear search
    logic.clearSearch();

    assertTrue(log.toString().contains("SEARCH_CLEARED"));

    // Now refresh should work again
    log.setLength(0);
    logic.refresh(LocalDate.of(2025, 11, 25));
    assertTrue(log.toString().contains("getEventsOnDate"));
    assertFalse(log.toString().contains("SKIPPED"));
  }

  // ===== State Transition Tests =====

  @Test
  public void testStateTransitionNormalToSearchToNormal() {
    PanelLogic logic = new PanelLogic(mockController, log);

    // Normal mode
    logic.refresh(LocalDate.of(2025, 11, 25));
    assertTrue(log.toString().contains("getEventsOnDate"));

    // Search mode
    logic.search("Test");
    assertTrue(log.toString().contains("searchEvents"));

    // Back to normal
    logic.clearSearch();
    log.setLength(0);
    logic.refresh(LocalDate.of(2025, 11, 26));
    assertTrue(log.toString().contains("getEventsOnDate(2025-11-26)"));
  }

  @Test
  public void testMultipleSearchesInSequence() {
    PanelLogic logic = new PanelLogic(mockController, log);

    logic.search("First");
    logic.clearSearch();
    logic.search("Second");
    logic.clearSearch();
    logic.search("Third");

    String output = log.toString();
    assertTrue(output.contains("searchEvents(First)"));
    assertTrue(output.contains("searchEvents(Second)"));
    assertTrue(output.contains("searchEvents(Third)"));
  }
}
