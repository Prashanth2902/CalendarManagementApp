package view.swing;

import controller.CalendarFeatures;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.ZoneId;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import view.CalendarGuiView;

/**
 * Dialog for creating a new calendar.
 * Allows users to specify a calendar name and select a timezone.
 */
public class CreateCalendarDialog extends JDialog {

  private final CalendarFeatures features;

  private JTextField nameField;
  private JComboBox<String> timezoneSelector;

  private boolean confirmed = false;

  /**
   * Constructor for CreateCalendarDialog.
   *
   * @param parent   the parent window
   * @param features the GUI controller
   */
  public CreateCalendarDialog(CalendarGuiView parent, CalendarFeatures features) {
    super(parent, "Create Calendar", true);
    this.features = features;

    initializeComponents();
    pack();
    setLocationRelativeTo(parent);
  }

  /**
   * Initializes all dialog components.
   */
  private void initializeComponents() {
    setLayout(new BorderLayout(10, 10));

    JPanel formPanel = new JPanel();
    formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
    formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    namePanel.add(new JLabel("Calendar Name:"));
    nameField = new JTextField(20);
    namePanel.add(nameField);
    formPanel.add(namePanel);

    JPanel tzPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    tzPanel.add(new JLabel("Timezone:"));

    String[] timezones = ZoneId.getAvailableZoneIds()
        .stream()
        .sorted()
        .toArray(String[]::new);

    timezoneSelector = new JComboBox<>(timezones);
    timezoneSelector.setMaximumRowCount(15);

    String systemTimezone = ZoneId.systemDefault().getId();
    timezoneSelector.setSelectedItem(systemTimezone);

    tzPanel.add(timezoneSelector);
    formPanel.add(tzPanel);

    add(formPanel, BorderLayout.CENTER);

    add(createButtonPanel(), BorderLayout.SOUTH);
  }

  /**
   * Creates the button panel with Create and Cancel buttons.
   *
   * @return button panel
   */
  private JPanel createButtonPanel() {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

    JButton createBtn = new JButton("Create");
    createBtn.addActionListener(e -> handleCreate());

    JButton cancelBtn = new JButton("Cancel");
    cancelBtn.addActionListener(e -> handleCancel());

    panel.add(createBtn);
    panel.add(cancelBtn);

    return panel;
  }

  /**
   * Handles the Create button click.
   * Validates input and calls controller to create calendar.
   */
  private void handleCreate() {
    String name = nameField.getText().trim();

    if (name.isEmpty()) {
      showError("Calendar name cannot be empty");
      return;
    }

    String timezone = (String) timezoneSelector.getSelectedItem();

    try {
      features.createCalendar(name, timezone);
      confirmed = true;
      dispose();
    } catch (IllegalArgumentException ex) {
      showError("Error creating calendar: " + ex.getMessage());
    }
  }

  /**
   * Handles the Cancel button click.
   */
  private void handleCancel() {
    confirmed = false;
    dispose();
  }

  /**
   * Shows an error message dialog.
   *
   * @param message the error message
   */
  private void showError(String message) {
    JOptionPane.showMessageDialog(this,
        message,
        "Error",
        JOptionPane.ERROR_MESSAGE);
  }

  /**
   * Checks if the dialog was confirmed (Create clicked).
   *
   * @return true if confirmed, false if canceled
   */
  public boolean isConfirmed() {
    return confirmed;
  }
}
