package view.swing;

import java.awt.FlowLayout;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import view.CalendarGuiView;
import view.ViewMode;

/**
 * Panel component for switching between different view modes (Month, Week, Day).
 * Displays toggle buttons that allow users to change the calendar view.
 * Notifies parent view when the view mode changes.
 */
public class ViewSwitcherPanel extends JPanel {

  private final CalendarGuiView parentView;

  private JToggleButton monthBtn;
  private JToggleButton weekBtn;
  private JToggleButton dayBtn;

  /**
   * Constructor for ViewSwitcherPanel.
   *
   * @param parentView the parent view to notify of view mode changes
   */
  public ViewSwitcherPanel(CalendarGuiView parentView) {
    this.parentView = parentView;
    initializeComponents();
  }

  /**
   * Initializes toggle buttons and sets up layout.
   */
  private void initializeComponents() {
    setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));

    add(new JLabel("View:"));

    final ButtonGroup viewGroup = new ButtonGroup();

    monthBtn = new JToggleButton("Month");
    monthBtn.setSelected(true);
    monthBtn.addActionListener(e -> parentView.onViewModeChanged(ViewMode.MONTH));
    viewGroup.add(monthBtn);
    add(monthBtn);

    weekBtn = new JToggleButton("Week");
    weekBtn.addActionListener(e -> parentView.onViewModeChanged(ViewMode.WEEK));
    viewGroup.add(weekBtn);
    add(weekBtn);

    dayBtn = new JToggleButton("Day");
    dayBtn.addActionListener(e -> parentView.onViewModeChanged(ViewMode.DAY));
    viewGroup.add(dayBtn);
    add(dayBtn);
  }

  /**
   * Sets the selected view mode button.
   *
   * @param mode the view mode to select
   */
  public void setSelectedMode(ViewMode mode) {
    switch (mode) {
      case MONTH:
        monthBtn.setSelected(true);
        break;
      case WEEK:
        weekBtn.setSelected(true);
        break;
      case DAY:
        dayBtn.setSelected(true);
        break;
      default:
        monthBtn.setSelected(true);
    }
  }
}
