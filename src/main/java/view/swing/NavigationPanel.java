package view.swing;

import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import view.CalendarGuiView;

/**
 * Panel component for calendar navigation.
 * Provides Previous, Today, and Next buttons for navigating through dates.
 * The behavior adapts based on the current view mode (month/week/day).
 * Also displays the current date range being viewed.
 */
public class NavigationPanel extends JPanel {

  private final CalendarGuiView parentView;

  private JButton prevBtn;
  private JButton todayBtn;
  private JButton nextBtn;
  private JLabel dateRangeLabel;

  /**
   * Constructor for NavigationPanel.
   *
   * @param parentView the parent view to notify of navigation actions
   */
  public NavigationPanel(CalendarGuiView parentView) {
    this.parentView = parentView;
    initializeComponents();
  }

  /**
   * Initializes navigation buttons and date range label.
   */
  private void initializeComponents() {
    setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));

    prevBtn = new JButton("< Previous");
    prevBtn.addActionListener(e -> parentView.onNavigatePrevious());
    add(prevBtn);

    todayBtn = new JButton("Today");
    todayBtn.addActionListener(e -> parentView.onNavigateToday());
    add(todayBtn);

    nextBtn = new JButton("Next >");
    nextBtn.addActionListener(e -> parentView.onNavigateNext());
    add(nextBtn);

    dateRangeLabel = new JLabel("");
    dateRangeLabel.setFont(new Font("Arial", Font.BOLD, 14));
    add(dateRangeLabel);
  }

  /**
   * Updates the date range label text.
   * The text depends on the current view mode:
   * - Month: "November 2025"
   * - Week: "Nov 16 - Nov 22, 2025"
   * - Day: "Monday, November 18, 2025"
   *
   * @param rangeText the formatted date range text
   */
  public void updateDateRangeLabel(String rangeText) {
    dateRangeLabel.setText(rangeText);
  }

  /**
   * Updates button labels based on view mode.
   * Optional method to customize button text (e.g., "< Previous Month").
   *
   * @param prevText text for previous button
   * @param nextText text for next button
   */
  public void updateButtonLabels(String prevText, String nextText) {
    prevBtn.setText(prevText);
    nextBtn.setText(nextText);
  }
}
