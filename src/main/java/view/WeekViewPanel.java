package view;

import controller.CalendarFeatures;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import viewmodel.EventViewModel;

/**
 * Week view panel that displays a 7-day week with hourly time slots.
 * Shows events positioned by day and time across the week.
 * Provides comprehensive weekly schedule view with all-day events at the top.
 */
public class WeekViewPanel extends CalendarViewPanel {

  private final CalendarGuiView parentView;
  private JLabel weekRangeLabel;
  private JPanel dayHeaderPanel;
  private JPanel allDayPanel;
  private JPanel timeGridPanel;
  private JScrollPane scrollPane;

  private LocalDate weekStart;

  private static final int HOUR_HEIGHT = 50;
  private static final int COLUMN_WIDTH = 120;
  private static final int TIME_LABEL_WIDTH = 60;

  /**
   * Constructor for WeekViewPanel.
   * Features are provided later via addFeatures().
   *
   * @param parentView the parent view to notify of selections
   */
  public WeekViewPanel(CalendarGuiView parentView) {
    super();
    this.parentView = parentView;
    this.weekStart = getWeekStart(focusDate);
    initializeComponents();
  }

  /**
   * Sets up feature callbacks for this panel.
   * Called by CalendarGuiView after construction.
   */
  @Override
  public void addFeatures(CalendarFeatures features) {
    super.addFeatures(features);
    refresh();
  }

  /**
   * Initializes the UI components for the week view.
   */
  private void initializeComponents() {
    setLayout(new BorderLayout(5, 5));

    weekRangeLabel = new JLabel("", JLabel.CENTER);
    weekRangeLabel.setFont(new Font("Arial", Font.BOLD, 20));
    add(weekRangeLabel, BorderLayout.NORTH);

    final JPanel mainContainer = new JPanel(new BorderLayout(0, 0));

    JPanel headerContainer = new JPanel(new BorderLayout());
    JPanel headerSpacer = new JPanel();
    headerSpacer.setPreferredSize(new Dimension(TIME_LABEL_WIDTH, 0));
    headerContainer.add(headerSpacer, BorderLayout.WEST);

    dayHeaderPanel = new JPanel(new GridLayout(1, 7));
    dayHeaderPanel.setPreferredSize(new Dimension(0, 40));
    headerContainer.add(dayHeaderPanel, BorderLayout.CENTER);
    mainContainer.add(headerContainer, BorderLayout.NORTH);

    final JPanel contentContainer = new JPanel(new BorderLayout(0, 0));

    JPanel allDayContainer = new JPanel(new BorderLayout());
    JPanel allDayLabelSpacer = new JPanel();
    allDayLabelSpacer.setPreferredSize(new Dimension(TIME_LABEL_WIDTH, 0));
    allDayContainer.add(allDayLabelSpacer, BorderLayout.WEST);

    allDayPanel = new JPanel(new GridLayout(1, 7, 2, 2));
    allDayPanel.setPreferredSize(new Dimension(0, 60));
    allDayPanel.setBorder(BorderFactory.createTitledBorder("All Day"));
    allDayContainer.add(allDayPanel, BorderLayout.CENTER);
    contentContainer.add(allDayContainer, BorderLayout.NORTH);

    timeGridPanel = new WeekTimeGridPanel();
    timeGridPanel.setLayout(null);
    timeGridPanel.setPreferredSize(new Dimension(
        TIME_LABEL_WIDTH + (7 * COLUMN_WIDTH),
        (END_HOUR - START_HOUR) * HOUR_HEIGHT
    ));

    scrollPane = new JScrollPane(timeGridPanel);
    scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
    contentContainer.add(scrollPane, BorderLayout.CENTER);

    mainContainer.add(contentContainer, BorderLayout.CENTER);
    add(mainContainer, BorderLayout.CENTER);
  }

  @Override
  public void refresh() {
    if (features == null) {
      return;
    }
    renderWeek();
  }

  @Override
  public void setFocusDate(LocalDate date) {
    this.focusDate = date;
    this.weekStart = getWeekStart(date);
    refresh();
  }

  /**
   * Renders the week view with all components.
   */
  private void renderWeek() {
    LocalDate weekEnd = weekStart.plusDays(6);

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d");
    weekRangeLabel.setText(weekStart.format(formatter) + " - "
        + weekEnd.format(formatter) + ", " + weekStart.getYear());

    dayHeaderPanel.removeAll();
    allDayPanel.removeAll();
    timeGridPanel.removeAll();

    renderDayHeaders();

    List<EventViewModel> weekEvents = features.getEventsInRange(
        weekStart.atStartOfDay(),
        weekEnd.atTime(23, 59, 59)
    );

    Map<LocalDate, List<EventViewModel>> eventsByDay = groupEventsByDay(weekEvents);

    renderAllDayEventsForWeek(eventsByDay);

    positionTimedEventsForWeek(eventsByDay);

    dayHeaderPanel.revalidate();
    dayHeaderPanel.repaint();
    allDayPanel.revalidate();
    allDayPanel.repaint();
    timeGridPanel.revalidate();
    timeGridPanel.repaint();

    scrollToTime(LocalTime.of(8, 0), scrollPane, HOUR_HEIGHT);
  }

  /**
   * Renders day header labels (Sun 16, Mon 17, ...).
   */
  private void renderDayHeaders() {
    DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("EEE d");

    for (int i = 0; i < 7; i++) {
      LocalDate day = weekStart.plusDays(i);
      JLabel header = new JLabel(day.format(dayFormatter), JLabel.CENTER);
      header.setFont(new Font("Arial", Font.BOLD, 12));
      header.setBorder(BorderFactory.createLineBorder(Color.GRAY));

      if (day.equals(LocalDate.now())) {
        header.setBackground(new Color(255, 255, 200));
        header.setOpaque(true);
      }

      dayHeaderPanel.add(header);
    }
  }

  /**
   * Renders all-day events for each day of the week.
   *
   * @param eventsByDay events grouped by day
   */
  private void renderAllDayEventsForWeek(Map<LocalDate, List<EventViewModel>> eventsByDay) {
    for (int i = 0; i < 7; i++) {
      LocalDate day = weekStart.plusDays(i);
      JPanel dayCell = new JPanel();
      dayCell.setLayout(new BoxLayout(dayCell, BoxLayout.Y_AXIS));
      dayCell.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

      List<EventViewModel> dayEvents = eventsByDay.getOrDefault(day, List.of());
      List<EventViewModel> allDayEvents = new ArrayList<>();

      for (EventViewModel event : dayEvents) {
        if (event.isAllDay()) {
          allDayEvents.add(event);
        }
      }

      if (allDayEvents.isEmpty()) {
        dayCell.add(new JLabel(" "));
      } else {
        for (EventViewModel event : allDayEvents) {
          JPanel eventPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 2));
          eventPanel.setOpaque(true);
          eventPanel.setBackground(new Color(220, 240, 255));
          eventPanel.setBorder(BorderFactory.createLineBorder(Color.BLUE, 1));

          JLabel label = new JLabel(event.getSubject());
          label.setFont(new Font("Arial", Font.PLAIN, 10));
          eventPanel.add(label);

          eventPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
              handleEventClick(event, parentView);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
              eventPanel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
              eventPanel.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
            }
          });

          dayCell.add(eventPanel);
        }
      }

      allDayPanel.add(dayCell);
    }
  }

  /**
   * Positions timed events across the week grid.
   * Uses column-based layout to elegantly handle overlapping events within each day.
   *
   * @param eventsByDay events grouped by day
   */
  private void positionTimedEventsForWeek(Map<LocalDate, List<EventViewModel>> eventsByDay) {
    for (int dayOffset = 0; dayOffset < 7; dayOffset++) {
      LocalDate day = weekStart.plusDays(dayOffset);
      List<EventViewModel> dayEvents = eventsByDay.getOrDefault(day, List.of());

      List<EventViewModel> timedEvents = new ArrayList<>();
      for (EventViewModel event : dayEvents) {
        if (!event.isAllDay()) {
          timedEvents.add(event);
        }
      }

      List<EventLayoutHelper.EventLayout> layouts = 
          EventLayoutHelper.calculateLayouts(timedEvents);

      for (EventLayoutHelper.EventLayout layout : layouts) {
        JPanel eventBlock = createEventBlock(layout.event);

        int y = timeToPixels(layout.event.getStartTime(), HOUR_HEIGHT);
        int height = calculateEventHeight(layout.event.getStartTime(), 
            layout.event.getEndTime(), HOUR_HEIGHT);

        int dayBaseX = TIME_LABEL_WIDTH + (dayOffset * COLUMN_WIDTH) + 2;
        int dayWidth = COLUMN_WIDTH - 4;
        int x = layout.getX(dayBaseX, dayWidth);
        int width = layout.getWidth(dayWidth) - 2;

        eventBlock.setBounds(x, y, width, height - 2);
        timeGridPanel.add(eventBlock);
      }
    }
  }

  /**
   * Groups events by their date.
   *
   * @param events list of events
   * @return map of date to list of events
   */
  private Map<LocalDate, List<EventViewModel>> groupEventsByDay(List<EventViewModel> events) {
    Map<LocalDate, List<EventViewModel>> grouped = new HashMap<>();

    for (EventViewModel event : events) {
      grouped.computeIfAbsent(event.getDate(), k -> new ArrayList<>()).add(event);
    }

    return grouped;
  }

  /**
   * Creates a visual block for an event.
   * Adapts text display based on available space to handle overlapping events elegantly.
   *
   * @param event the event to display
   * @return panel representing the event
   */
  private JPanel createEventBlock(EventViewModel event) {
    JPanel block = new JPanel();
    block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
    block.setBackground(new Color(150, 200, 255));
    block.setBorder(BorderFactory.createLineBorder(new Color(80, 140, 220), 2));
    block.setOpaque(true);

    String subject = event.getSubject();
    JLabel subjectLabel = new JLabel(subject);
    subjectLabel.setFont(new Font("Arial", Font.BOLD, 9));
    subjectLabel.setToolTipText(subject);
    block.add(subjectLabel);

    int height = calculateEventHeight(event.getStartTime(), event.getEndTime(), HOUR_HEIGHT);
    if (height > 30) {
      DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("h:mm a");
      String timeStr = event.getStartTime().format(timeFormatter);
      JLabel timeLabel = new JLabel(timeStr);
      timeLabel.setFont(new Font("Arial", Font.PLAIN, 8));
      block.add(timeLabel);
    }

    block.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        handleEventClick(event, parentView);
      }

      @Override
      public void mouseEntered(MouseEvent e) {
        block.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        block.setBackground(new Color(130, 180, 255));
      }

      @Override
      public void mouseExited(MouseEvent e) {
        block.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        block.setBackground(new Color(150, 200, 255));
      }
    });

    return block;
  }

  /**
   * Gets the start of the week (Sunday) for a given date.
   *
   * @param date any date
   * @return the Sunday that starts the week containing this date
   */
  private LocalDate getWeekStart(LocalDate date) {
    return date.with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
  }

  /**
   * Custom panel that paints the week time grid with lines and labels.
   */
  private class WeekTimeGridPanel extends JPanel {

    @Override
    protected void paintComponent(Graphics g) {
      super.paintComponent(g);
      drawWeekGrid(g);
    }

    /**
     * Draws the week grid with time labels and lines.
     *
     * @param g graphics context
     */
    private void drawWeekGrid(Graphics g) {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h a");

      for (int hour = START_HOUR; hour <= END_HOUR; hour++) {
        int y = hour * HOUR_HEIGHT;

        g.setColor(Color.LIGHT_GRAY);
        g.drawLine(TIME_LABEL_WIDTH, y, getWidth(), y);

        if (hour < END_HOUR) {
          LocalTime time = LocalTime.of(hour, 0);
          String label = time.format(formatter);
          g.setColor(Color.DARK_GRAY);
          g.setFont(new Font("Arial", Font.PLAIN, 10));
          g.drawString(label, 5, y + 15);
        }
      }

      g.setColor(Color.LIGHT_GRAY);
      for (int day = 0; day <= 7; day++) {
        int x = TIME_LABEL_WIDTH + (day * COLUMN_WIDTH);
        g.drawLine(x, 0, x, getHeight());
      }

      // Draw current time indicator if viewing this week
      LocalDate today = LocalDate.now();
      if (!today.isBefore(weekStart) && !today.isAfter(weekStart.plusDays(6))) {
        LocalTime now = LocalTime.now();
        int nowY = timeToPixels(now, HOUR_HEIGHT);
        g.setColor(Color.RED);
        g.drawLine(TIME_LABEL_WIDTH, nowY, getWidth(), nowY);
      }
    }
  }
}
