package view;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import viewmodel.EventViewModel;

/**
 * Helper class for calculating elegant layouts of overlapping events.
 * Uses a column-based algorithm to position overlapping events side-by-side
 * rather than stacking them on top of each other.
 */
public class EventLayoutHelper {

  /**
   * Represents layout information for a single event.
   */
  public static class EventLayout {
    public final EventViewModel event;
    public final int column;
    public final int totalColumns;

    /**
     * Private constructor.
     *
     * @param event Event.
     * @param column Column.
     * @param totalColumns TotalColumns,
     */
    public EventLayout(EventViewModel event, int column, int totalColumns) {
      this.event = event;
      this.column = column;
      this.totalColumns = totalColumns;
    }

    /**
     * Calculates the x offset for this event.
     *
     * @param baseX      the starting x position
     * @param totalWidth the total width available
     * @return the x position for this event
     */
    public int getX(int baseX, int totalWidth) {
      int columnWidth = totalWidth / totalColumns;
      return baseX + (column * columnWidth);
    }

    /**
     * Calculates the width for this event.
     *
     * @param totalWidth the total width available
     * @return the width for this event
     */
    public int getWidth(int totalWidth) {
      return totalWidth / totalColumns;
    }
  }

  /**
   * Calculates layouts for a list of events, handling overlaps elegantly.
   * Events that overlap in time will be placed in separate columns side-by-side.
   *
   * @param events the events to layout
   * @return list of layout information for each event
   */
  public static List<EventLayout> calculateLayouts(List<EventViewModel> events) {
    if (events == null || events.isEmpty()) {
      return Collections.emptyList();
    }

    List<EventViewModel> sortedEvents = new ArrayList<>(events);
    sortedEvents.sort(Comparator.comparing(EventViewModel::getStartTime)
        .thenComparing(EventViewModel::getEndTime));

    List<EventLayout> layouts = new ArrayList<>();

    int i = 0;
    while (i < sortedEvents.size()) {
      List<EventViewModel> overlapGroup = new ArrayList<>();
      overlapGroup.add(sortedEvents.get(i));

      LocalTime groupEnd = sortedEvents.get(i).getEndTime();

      for (int j = i + 1; j < sortedEvents.size(); j++) {
        EventViewModel candidate = sortedEvents.get(j);

        if (candidate.getStartTime().isBefore(groupEnd)) {
          overlapGroup.add(candidate);

          if (candidate.getEndTime().isAfter(groupEnd)) {
            groupEnd = candidate.getEndTime();
          }
        } else {
          break;
        }
      }

      assignColumns(overlapGroup, layouts);

      i += overlapGroup.size();
    }

    return layouts;
  }

  /**
   * Assigns column positions to events in an overlap group.
   * Uses a greedy algorithm to minimize the number of columns needed.
   *
   * @param group   the group of overlapping events
   * @param layouts the list to add layout information to
   */
  private static void assignColumns(List<EventViewModel> group, List<EventLayout> layouts) {
    List<LocalTime> columnEndTimes = new ArrayList<>();

    for (EventViewModel event : group) {
      int column = 0;
      while (column < columnEndTimes.size()) {
        if (!event.getStartTime().isBefore(columnEndTimes.get(column))) {
          break;
        }
        column++;
      }

      if (column == columnEndTimes.size()) {
        columnEndTimes.add(event.getEndTime());
      } else {
        columnEndTimes.set(column, event.getEndTime());
      }

      layouts.add(new EventLayout(event, column, columnEndTimes.size()));
    }

    int totalColumns = columnEndTimes.size();
    for (int i = layouts.size() - group.size(); i < layouts.size(); i++) {
      EventLayout oldLayout = layouts.get(i);
      layouts.set(i, new EventLayout(oldLayout.event, oldLayout.column, totalColumns));
    }
  }

  /**
   * Checks if two events overlap in time.
   *
   * @param event1 first event
   * @param event2 second event
   * @return true if events overlap
   */
  public static boolean eventsOverlap(EventViewModel event1, EventViewModel event2) {
    return event1.getStartTime().isBefore(event2.getEndTime())
        && event2.getStartTime().isBefore(event1.getEndTime());
  }
}
