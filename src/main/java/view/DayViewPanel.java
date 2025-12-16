package view;

import controller.CalendarFeatures;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import viewmodel.EventViewModel;

/**
 * Day view panel that displays a single day with hourly time slots.
 * Shows events positioned by their start time with height based on duration.
 * Provides detailed view of a day's schedule with all-day events at the top.
 */
public class DayViewPanel extends CalendarViewPanel {

  private final CalendarGuiView parentView;
  private JLabel dateHeaderLabel;
  private JPanel allDayPanel;
  private JPanel timeGridPanel;
  private JScrollPane scrollPane;

  private static final int HOUR_HEIGHT = 60;
  private static final int TIME_LABEL_WIDTH = 80;
  private static final int EVENT_AREA_WIDTH = 600;

  /**
   * Constructor for DayViewPanel.
   * Features are provided later via addFeatures().
   *
   * @param parentView the parent view to notify of selections
   */
  public DayViewPanel(CalendarGuiView parentView) {
    super();
    this.parentView = parentView;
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
   * Initializes the UI components for the day view.
   */
  private void initializeComponents() {
    setLayout(new BorderLayout(5, 5));

    dateHeaderLabel = new JLabel("", JLabel.CENTER);
    dateHeaderLabel.setFont(new Font("Arial", Font.BOLD, 20));
    add(dateHeaderLabel, BorderLayout.NORTH);

    final JPanel mainContainer = new JPanel(new BorderLayout(5, 5));

    allDayPanel = new JPanel();
    allDayPanel.setLayout(new BoxLayout(allDayPanel, BoxLayout.Y_AXIS));
    allDayPanel.setBorder(BorderFactory.createTitledBorder("All Day"));
    allDayPanel.setPreferredSize(new Dimension(0, 80));
    mainContainer.add(allDayPanel, BorderLayout.NORTH);

    final JPanel timeContainer = new JPanel(new BorderLayout());

    timeGridPanel = new TimeGridPanel();
    timeGridPanel.setLayout(null);
    timeGridPanel.setPreferredSize(new Dimension(
        TIME_LABEL_WIDTH + EVENT_AREA_WIDTH,
        (END_HOUR - START_HOUR) * HOUR_HEIGHT
    ));

    scrollPane = new JScrollPane(timeGridPanel);
    scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
    timeContainer.add(scrollPane, BorderLayout.CENTER);

    mainContainer.add(timeContainer, BorderLayout.CENTER);
    add(mainContainer, BorderLayout.CENTER);
  }

  @Override
  public void refresh() {
    if (features == null) {
      return;
    }
    renderDay();
  }

  @Override
  public void setFocusDate(LocalDate date) {
    this.focusDate = date;
    refresh();
  }

  /**
   * Renders the day view with all-day and timed events.
   */
  private void renderDay() {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");
    dateHeaderLabel.setText(focusDate.format(formatter));

    allDayPanel.removeAll();
    timeGridPanel.removeAll();

    List<EventViewModel> allEvents = features.getEventsOnDate(focusDate);

    List<EventViewModel> allDayEvents = new ArrayList<>();
    List<EventViewModel> timedEvents = new ArrayList<>();

    for (EventViewModel event : allEvents) {
      if (event.isAllDay()) {
        allDayEvents.add(event);
      } else {
        timedEvents.add(event);
      }
    }

    renderAllDayEvents(allDayEvents);

    positionTimedEvents(timedEvents);

    allDayPanel.revalidate();
    allDayPanel.repaint();
    timeGridPanel.revalidate();
    timeGridPanel.repaint();

    scrollToTime(LocalTime.of(8, 0), scrollPane, HOUR_HEIGHT);
  }

  /**
   * Renders all-day events in the top panel.
   *
   * @param events list of all-day events
   */
  private void renderAllDayEvents(List<EventViewModel> events) {
    if (events.isEmpty()) {
      JLabel emptyLabel = new JLabel("No all-day events");
      emptyLabel.setFont(new Font("Arial", Font.ITALIC, 12));
      allDayPanel.add(emptyLabel);
    } else {
      for (EventViewModel event : events) {
        JPanel eventPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        eventPanel.setOpaque(true);
        eventPanel.setBackground(new Color(220, 240, 255));
        eventPanel.setBorder(BorderFactory.createLineBorder(Color.BLUE, 1));

        JLabel eventLabel = new JLabel(event.getSubject() + " (All Day)");
        eventLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        eventPanel.add(eventLabel);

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

        allDayPanel.add(eventPanel);
      }
    }
  }

  /**
   * Positions timed events on the time grid based on their start time and duration.
   * Uses column-based layout to elegantly handle overlapping events.
   *
   * @param events list of timed events
   */
  private void positionTimedEvents(List<EventViewModel> events) {
    List<EventLayoutHelper.EventLayout> layouts = EventLayoutHelper.calculateLayouts(events);

    for (EventLayoutHelper.EventLayout layout : layouts) {
      JPanel eventBlock = createEventBlock(layout.event);

      int y = timeToPixels(layout.event.getStartTime(), HOUR_HEIGHT);
      int height = calculateEventHeight(layout.event.getStartTime(), 
          layout.event.getEndTime(), HOUR_HEIGHT);

      int baseX = TIME_LABEL_WIDTH + 5;
      int totalWidth = EVENT_AREA_WIDTH - 10;
      int x = layout.getX(baseX, totalWidth);
      int width = layout.getWidth(totalWidth) - 4;

      eventBlock.setBounds(x, y, width, height - 2);

      timeGridPanel.add(eventBlock);
    }
  }

  /**
   * Creates a visual block for an event.
   * Adapts layout based on available width to handle overlapping events elegantly.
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
    subjectLabel.setFont(new Font("Arial", Font.BOLD, 11));
    subjectLabel.setToolTipText(subject);
    block.add(subjectLabel);

    int eventHeight = calculateEventHeight(event.getStartTime(), 
        event.getEndTime(), HOUR_HEIGHT);
    if (eventHeight > 40) {
      DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("h:mm a");
      String timeStr = event.getStartTime().format(timeFormatter)
          + " - " + event.getEndTime().format(timeFormatter);
      JLabel timeLabel = new JLabel(timeStr);
      timeLabel.setFont(new Font("Arial", Font.PLAIN, 9));
      block.add(timeLabel);
    } else if (eventHeight > 20) {
      DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("h:mm a");
      JLabel timeLabel = new JLabel(event.getStartTime().format(timeFormatter));
      timeLabel.setFont(new Font("Arial", Font.PLAIN, 9));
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
   * Custom panel that paints time grid lines and labels.
   */
  private class TimeGridPanel extends JPanel {

    @Override
    protected void paintComponent(Graphics g) {
      super.paintComponent(g);
      drawTimeGrid(g);
    }

    /**
     * Draws time grid lines and labels.
     *
     * @param g graphics context
     */
    private void drawTimeGrid(Graphics g) {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h a");

      for (int hour = START_HOUR; hour <= END_HOUR; hour++) {
        int y = hour * HOUR_HEIGHT;

        g.setColor(Color.LIGHT_GRAY);
        g.drawLine(TIME_LABEL_WIDTH, y, getWidth(), y);

        if (hour < END_HOUR) {
          LocalTime time = LocalTime.of(hour, 0);
          String label = time.format(formatter);
          g.setColor(Color.DARK_GRAY);
          g.setFont(new Font("Arial", Font.PLAIN, 11));
          g.drawString(label, 10, y + 15);
        }
      }

      if (focusDate.equals(LocalDate.now())) {
        LocalTime now = LocalTime.now();
        int nowY = timeToPixels(now, HOUR_HEIGHT);
        g.setColor(Color.RED);
        g.drawLine(TIME_LABEL_WIDTH, nowY, getWidth(), nowY);
      }
    }
  }
}
