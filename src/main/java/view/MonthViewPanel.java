package view;

import controller.CalendarFeatures;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import viewmodel.EventViewModel;

/**
 * Month view panel that displays a calendar grid for an entire month.
 * Shows all days of the month with event indicators.
 * Users can click on days to select them and view events for that day.
 */
public class MonthViewPanel extends CalendarViewPanel {

  private final CalendarGuiView parentView;
  private JLabel monthYearLabel;
  private JPanel gridPanel;
  private YearMonth currentMonth;
  private LocalDate selectedDate;

  /**
   * Constructor for MonthViewPanel.
   * Features are provided later via addFeatures().
   *
   * @param parentView the parent view to notify of day selection
   */
  public MonthViewPanel(CalendarGuiView parentView) {
    super();
    this.parentView = parentView;
    this.currentMonth = YearMonth.from(focusDate);
    this.selectedDate = focusDate;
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
   * Initializes the UI components for the month view.
   */
  private void initializeComponents() {
    setLayout(new BorderLayout(10, 10));

    monthYearLabel = new JLabel("", JLabel.CENTER);
    monthYearLabel.setFont(new Font("Arial", Font.BOLD, 24));
    add(monthYearLabel, BorderLayout.NORTH);

    gridPanel = new JPanel(new GridLayout(0, 7, 5, 5));
    add(gridPanel, BorderLayout.CENTER);
  }

  @Override
  public void refresh() {
    if (features == null) {
      return;
    }
    renderMonthGrid();
  }

  @Override
  public void setFocusDate(LocalDate date) {
    this.focusDate = date;
    this.currentMonth = YearMonth.from(date);
    this.selectedDate = date;
    refresh();
  }

  /**
   * Renders the entire month grid including headers and day buttons.
   */
  private void renderMonthGrid() {
    gridPanel.removeAll();

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
    monthYearLabel.setText(currentMonth.format(formatter));

    addDayHeaders();

    LocalDate firstOfMonth = currentMonth.atDay(1);
    int firstDayOfWeek = firstOfMonth.getDayOfWeek().getValue() % 7;
    int daysInMonth = currentMonth.lengthOfMonth();

    for (int i = 0; i < firstDayOfWeek; i++) {
      gridPanel.add(new JLabel(""));
    }

    for (int day = 1; day <= daysInMonth; day++) {
      LocalDate date = currentMonth.atDay(day);
      JButton dayButton = createDayButton(date);
      gridPanel.add(dayButton);
    }

    gridPanel.revalidate();
    gridPanel.repaint();
  }

  /**
   * Adds day name headers to the grid (Sun, Mon, Tue, ...).
   */
  private void addDayHeaders() {
    String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

    for (String dayName : dayNames) {
      JLabel header = new JLabel(dayName, JLabel.CENTER);
      header.setFont(new Font("Arial", Font.BOLD, 14));
      header.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
      gridPanel.add(header);
    }
  }

  /**
   * Creates a button for a specific day with appropriate styling and event indicators.
   *
   * @param date the date for this button
   * @return configured day button
   */
  private JButton createDayButton(LocalDate date) {
    JPanel dayPanel = new JPanel();
    dayPanel.setLayout(new BorderLayout(2, 2));

    JLabel dayLabel = new JLabel(String.valueOf(date.getDayOfMonth()), JLabel.CENTER);
    dayLabel.setFont(new Font("Arial", Font.BOLD, 14));
    dayPanel.add(dayLabel, BorderLayout.NORTH);

    List<EventViewModel> eventsOnDay = features.getEventsOnDate(date);

    if (!eventsOnDay.isEmpty()) {
      JPanel eventPreviewPanel = new JPanel();
      eventPreviewPanel.setLayout(new javax.swing.BoxLayout(eventPreviewPanel, 
          javax.swing.BoxLayout.Y_AXIS));
      eventPreviewPanel.setOpaque(false);

      int eventsToShow = Math.min(2, eventsOnDay.size());
      for (int i = 0; i < eventsToShow; i++) {
        EventViewModel event = eventsOnDay.get(i);
        String subject = event.getSubject();

        if (subject.length() > 15) {
          subject = subject.substring(0, 12) + "...";
        }
        
        JLabel eventLabel = new JLabel(subject);
        eventLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        eventLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        eventPreviewPanel.add(eventLabel);
      }

      if (eventsOnDay.size() > 2) {
        int remaining = eventsOnDay.size() - 2;
        JLabel moreLabel = new JLabel("+" + remaining + " more");
        moreLabel.setFont(new Font("Arial", Font.ITALIC, 9));
        moreLabel.setForeground(Color.GRAY);
        moreLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        eventPreviewPanel.add(moreLabel);
      }
      
      dayPanel.add(eventPreviewPanel, BorderLayout.CENTER);
    }

    JButton button = new JButton();
    button.setLayout(new BorderLayout());
    button.add(dayPanel);

    if (!eventsOnDay.isEmpty()) {
      button.setBackground(new Color(200, 220, 255));
      dayPanel.setBackground(new Color(200, 220, 255));
      button.setOpaque(true);
      button.setToolTipText(eventsOnDay.size() + " event(s)");
    } else {
      button.setBackground(Color.WHITE);
      dayPanel.setBackground(Color.WHITE);
      button.setOpaque(true);
    }

    if (date.equals(selectedDate)) {
      button.setBorder(BorderFactory.createLineBorder(Color.BLUE, 3));
    } else {
      button.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
    }

    if (date.equals(LocalDate.now())) {
      dayLabel.setForeground(Color.RED);
    }

    button.addActionListener(e -> handleDayClick(date));

    return button;
  }

  /**
   * Handles day button clicks.
   * Updates selected date and refreshes the view to show selection.
   *
   * @param date the clicked date
   */
  private void handleDayClick(LocalDate date) {
    selectedDate = date;
    refresh();

    parentView.onDaySelected(date);
  }

  /**
   * Gets the currently selected date.
   *
   * @return the selected date
   */
  public LocalDate getSelectedDate() {
    return selectedDate;
  }
}
