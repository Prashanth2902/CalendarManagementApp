package view.swing;

import controller.CalendarFeatures;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import view.CalendarGuiView;

/**
 * Panel component for calendar selection and management.
 * Displays a dropdown to select active calendar, shows timezone,
 * and provides a button to create new calendars.
 * Handles its own ActionListeners and notifies parent view of changes.
 * Uses the Features callback pattern to communicate with the controller.
 */
public class CalendarSelectorPanel extends JPanel {

  private CalendarFeatures features;
  private final CalendarGuiView parentView;

  private JComboBox<String> calendarSelector;
  private JLabel timezoneLabel;
  private JButton newCalendarBtn;

  /**
   * Constructor for CalendarSelectorPanel.
   * No longer takes controller - features are provided via addFeatures().
   *
   * @param parentView the parent view to notify of changes
   */
  public CalendarSelectorPanel(CalendarGuiView parentView) {
    this.parentView = parentView;
    initializeComponents();
  }


  /**
   * Initializes all UI components and sets up layout.
   */
  private void initializeComponents() {
    setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));

    add(new JLabel("Calendar:"));

    calendarSelector = new JComboBox<>();
    calendarSelector.addActionListener(e -> handleCalendarSwitch());
    add(calendarSelector);

    timezoneLabel = new JLabel();
    add(timezoneLabel);

    newCalendarBtn = new JButton("New Calendar");
    newCalendarBtn.addActionListener(e -> handleNewCalendar());
    add(newCalendarBtn);
  }

  /**
   * Connects this panel to the controller via features callbacks.
   * Called by CalendarGuiView after controller connection.
   *
   * @param features the features callback interface
   */
  public void addFeatures(CalendarFeatures features) {
    this.features = features;
  }

  /**
   * Handles calendar selection changes.
   * Uses features callback to switch calendars.
   */
  private void handleCalendarSwitch() {
    if (features == null) {
      return; // Not yet connected
    }

    String selected = (String) calendarSelector.getSelectedItem();
    if (selected != null && !selected.isEmpty()) {
      try {
        features.switchToCalendar(selected);
        updateTimezoneLabel();
        parentView.onCalendarChanged();
      } catch (IllegalArgumentException ex) {
        JOptionPane.showMessageDialog(this,
            "Error switching calendar: " + ex.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  /**
   * Handles new calendar button click.
   * Opens CreateCalendarDialog for user input.
   */
  private void handleNewCalendar() {
    if (features == null) {
      return;
    }
    CreateCalendarDialog dialog = new CreateCalendarDialog(parentView, features);
    dialog.setVisible(true);

    if (dialog.isConfirmed()) {
      refresh();
      parentView.onCalendarChanged();

      JOptionPane.showMessageDialog(this,
          "Calendar created successfully!",
          "Success",
          JOptionPane.INFORMATION_MESSAGE);
    }
  }

  /**
   * Refreshes the calendar selector dropdown with current calendars.
   * Uses features callback to query calendar data.
   */
  public void refresh() {
    if (features == null) {
      return;
    }

    final String currentSelection = features.getActiveCalendarName();

    java.awt.event.ActionListener[] listeners = calendarSelector.getActionListeners();
    for (java.awt.event.ActionListener listener : listeners) {
      calendarSelector.removeActionListener(listener);
    }

    calendarSelector.removeAllItems();

    List<String> calendarNames = features.getAllCalendarNames();
    for (String name : calendarNames) {
      calendarSelector.addItem(name);
    }

    if (currentSelection != null) {
      calendarSelector.setSelectedItem(currentSelection);
    }

    for (java.awt.event.ActionListener listener : listeners) {
      calendarSelector.addActionListener(listener);
    }

    updateTimezoneLabel();
  }

  /**
   * Updates the timezone label with the active calendar's timezone.
   * Uses features callback to query timezone information.
   */
  private void updateTimezoneLabel() {
    if (features == null) {
      return;
    }

    String timezone = features.getActiveCalendarTimezone();
    timezoneLabel.setText(timezone != null ? "(" + timezone + ")" : "");
  }
}
