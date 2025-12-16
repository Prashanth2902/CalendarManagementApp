package view.swing;

import controller.CalendarFeatures;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDateTime;
import java.time.LocalTime;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import view.CalendarGuiView;
import viewmodel.EventViewModel;

/**
 * Dialog for editing existing calendar events.
 * Supports editing single events, events forward in a series,
 * or entire event series with proper scope selection.
 */
public class EditEventDialog extends JDialog {

  private final CalendarFeatures features;
  private final CalendarGuiView parentView;
  private final EventViewModel originalEvent;

  private JTextField subjectField;
  private JTextArea descriptionArea;
  private JTextField locationField;
  private JComboBox<String> statusCombo;

  private JComboBox<Integer> dateMonth;
  private JComboBox<Integer> dateDay;
  private JComboBox<Integer> dateYear;

  private JComboBox<Integer> startHour;
  private JComboBox<Integer> startMinute;
  private JComboBox<String> startAmPm;
  private JComboBox<Integer> endHour;
  private JComboBox<Integer> endMinute;
  private JComboBox<String> endAmPm;

  private JPanel scopePanel;
  private JRadioButton editThisEventRadio;
  private JRadioButton editForwardRadio;
  private JRadioButton editSeriesRadio;

  private boolean confirmed = false;

  /**
   * Constructor for EditEventDialog.
   *
   * @param parent   the parent window
   * @param features the GUI controller
   * @param event    the event to edit
   */
  public EditEventDialog(CalendarGuiView parent,
                         CalendarFeatures features,
                         EventViewModel event) {
    super(parent, "Edit Event", true);
    this.features = features;
    this.parentView = parent;
    this.originalEvent = event;

    initializeComponents();
    loadEventData();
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

    formPanel.add(createSubjectPanel());

    formPanel.add(createDescriptionPanel());

    formPanel.add(createLocationPanel());

    formPanel.add(createStatusPanel());

    formPanel.add(createDatePanel());

    if (!originalEvent.isAllDay()) {
      formPanel.add(createTimePanel());
    } else {
      formPanel.add(createAllDayNoticePanel());
    }

    scopePanel = createScopePanel();
    formPanel.add(scopePanel);

    add(formPanel, BorderLayout.CENTER);

    add(createButtonPanel(), BorderLayout.SOUTH);

    // Set minimum size to prevent clipping
    setMinimumSize(new java.awt.Dimension(550, 500));
  }

  /**
   * Creates the subject input panel.
   */
  private JPanel createSubjectPanel() {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    panel.add(new JLabel("Subject:"));
    subjectField = new JTextField(30);
    panel.add(subjectField);
    return panel;
  }

  /**
   * Creates the description input panel.
   */
  private JPanel createDescriptionPanel() {
    JPanel panel = new JPanel(new BorderLayout(5, 5));
    panel.add(new JLabel("Description:"), BorderLayout.NORTH);
    descriptionArea = new JTextArea(3, 30);
    descriptionArea.setLineWrap(true);
    descriptionArea.setWrapStyleWord(true);
    descriptionArea.setBorder(BorderFactory.createEtchedBorder());
    panel.add(descriptionArea, BorderLayout.CENTER);
    return panel;
  }

  /**
   * Creates the location input panel.
   */
  private JPanel createLocationPanel() {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    panel.add(new JLabel("Location:"));
    locationField = new JTextField(30);
    panel.add(locationField);
    return panel;
  }

  /**
   * Creates the status selection panel.
   */
  private JPanel createStatusPanel() {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    panel.add(new JLabel("Status:"));

    String[] statuses = {"PUBLIC", "PRIVATE"};
    statusCombo = new JComboBox<>(statuses);
    panel.add(statusCombo);

    return panel;
  }

  /**
   * Creates the date selection panel.
   */
  private JPanel createDatePanel() {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    panel.add(new JLabel("Date:"));

    Integer[] months = new Integer[12];
    for (int i = 0; i < 12; i++) {
      months[i] = i + 1;
    }
    dateMonth = new JComboBox<>(months);

    Integer[] days = new Integer[31];
    for (int i = 0; i < 31; i++) {
      days[i] = i + 1;
    }
    dateDay = new JComboBox<>(days);

    int currentYear = java.time.LocalDate.now().getYear();
    Integer[] years = new Integer[7];
    for (int i = 0; i < 7; i++) {
      years[i] = currentYear - 1 + i;
    }
    dateYear = new JComboBox<>(years);

    panel.add(dateMonth);
    panel.add(new JLabel("/"));
    panel.add(dateDay);
    panel.add(new JLabel("/"));
    panel.add(dateYear);

    return panel;
  }

  /**
   * Creates notice for all-day events (times cannot be edited, but date can).
   */
  private JPanel createAllDayNoticePanel() {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JLabel notice = new JLabel("⚠ All-day event - times are fixed (8:00 AM - 5:00 PM)");
    notice.setFont(notice.getFont().deriveFont(12f));
    panel.add(notice);
    return panel;
  }

  /**
   * Creates the time editing panel for timed events.
   */
  private JPanel createTimePanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(BorderFactory.createTitledBorder("Time"));

    JPanel startPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    startPanel.add(new JLabel("Start Time:"));

    Integer[] hours = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
    Integer[] minutes = {0, 15, 30, 45};

    startHour = new JComboBox<>(hours);
    startMinute = new JComboBox<>(minutes);
    startAmPm = new JComboBox<>(new String[] {"AM", "PM"});

    startPanel.add(startHour);
    startPanel.add(new JLabel(":"));
    startPanel.add(startMinute);
    startPanel.add(startAmPm);

    JPanel endPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    endPanel.add(new JLabel("End Time:  "));

    endHour = new JComboBox<>(hours);
    endMinute = new JComboBox<>(minutes);
    endAmPm = new JComboBox<>(new String[] {"AM", "PM"});

    endPanel.add(endHour);
    endPanel.add(new JLabel(":"));
    endPanel.add(endMinute);
    endPanel.add(endAmPm);

    panel.add(startPanel);
    panel.add(endPanel);

    return panel;
  }

  /**
   * Creates the scope selection panel for series events.
   */
  private JPanel createScopePanel() {
    JPanel panel = new JPanel();
    panel.setBorder(BorderFactory.createTitledBorder("Edit Scope"));
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

    ButtonGroup scopeGroup = new ButtonGroup();

    editThisEventRadio = new JRadioButton("Edit this event only");
    editThisEventRadio.setSelected(true);
    scopeGroup.add(editThisEventRadio);
    panel.add(editThisEventRadio);

    editForwardRadio = new JRadioButton("Edit this event and all future events in series");
    scopeGroup.add(editForwardRadio);
    panel.add(editForwardRadio);

    editSeriesRadio = new JRadioButton("Edit all events in the series");
    scopeGroup.add(editSeriesRadio);
    panel.add(editSeriesRadio);

    // Use HTML for text wrapping in the warning label
    JLabel warningLabel = new JLabel(
        "<html><div style='width: 400px; padding: 5px;'>"
            + "⚠ <i>Note:</i> Editing date/time creates a new series for affected events"
            + "</div></html>"
    );
    warningLabel.setFont(warningLabel.getFont().deriveFont(10f));
    panel.add(warningLabel);

    return panel;
  }

  /**
   * Creates the button panel.
   */
  private JPanel createButtonPanel() {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

    JButton saveBtn = new JButton("Save Changes");
    saveBtn.addActionListener(e -> handleSave());

    JButton cancelBtn = new JButton("Cancel");
    cancelBtn.addActionListener(e -> handleCancel());

    panel.add(saveBtn);
    panel.add(cancelBtn);

    return panel;
  }

  /**
   * Loads existing event data into form fields.
   */
  private void loadEventData() {
    subjectField.setText(originalEvent.getSubject());
    descriptionArea.setText(originalEvent.getDescription() != null
        ? originalEvent.getDescription() : "");
    locationField.setText(originalEvent.getLocation() != null
        ? originalEvent.getLocation() : "");
    statusCombo.setSelectedItem(originalEvent.getStatus());

    java.time.LocalDate eventDate = originalEvent.getDate();
    dateMonth.setSelectedItem(eventDate.getMonthValue());
    dateDay.setSelectedItem(eventDate.getDayOfMonth());
    dateYear.setSelectedItem(eventDate.getYear());

    if (!originalEvent.isAllDay()) {
      LocalDateTime start = originalEvent.getStart();
      LocalDateTime end = originalEvent.getEnd();

      setTimeFields(startHour, startMinute, startAmPm, start.toLocalTime());
      setTimeFields(endHour, endMinute, endAmPm, end.toLocalTime());
    }
  }

  /**
   * Sets time dropdown values from LocalTime.
   */
  private void setTimeFields(JComboBox<Integer> hourBox,
                             JComboBox<Integer> minuteBox,
                             JComboBox<String> amPmBox,
                             LocalTime time) {
    int hour24 = time.getHour();
    int minute = time.getMinute();

    final String amPm = hour24 >= 12 ? "PM" : "AM";
    int hour12 = hour24 % 12;
    if (hour12 == 0) {
      hour12 = 12;
    }

    hourBox.setSelectedItem(hour12);
    minuteBox.setSelectedItem(minute);
    amPmBox.setSelectedItem(amPm);
  }

  /**
   * Handles the Save Changes button click.
   */
  private void handleSave() {
    try {
      String newSubject = subjectField.getText().trim();
      if (newSubject.isEmpty()) {
        showError("Subject cannot be empty");
        return;
      }

      boolean hasChanges = applyChanges();

      if (hasChanges) {
        confirmed = true;
        dispose();
      } else {
        JOptionPane.showMessageDialog(this,
            "No changes detected",
            "Info",
            JOptionPane.INFORMATION_MESSAGE);
      }

    } catch (Exception ex) {
      showError("Error saving changes: " + ex.getMessage());
    }
  }

  /**
   * Applies changes to the event by calling appropriate controller methods.
   *
   * @return true if any changes were applied
   */
  private boolean applyChanges() {
    boolean hasChanges = false;

    EditScope scope = getEditScope();

    String newSubject = subjectField.getText().trim();
    final boolean subjectChanged = !newSubject.equals(originalEvent.getSubject());

    String newDescription = descriptionArea.getText().trim();
    String oldDescription = originalEvent.getDescription() != null
        ? originalEvent.getDescription() : "";
    boolean descriptionChanged = !newDescription.equals(oldDescription);

    String newLocation = locationField.getText().trim();
    String oldLocation = originalEvent.getLocation() != null
        ? originalEvent.getLocation() : "";
    boolean locationChanged = !newLocation.equals(oldLocation);

    String newStatus = (String) statusCombo.getSelectedItem();
    boolean statusChanged = !newStatus.equals(originalEvent.getStatus());

    final boolean dateTimeChanged = checkDateTimeChanged();

    if (!subjectChanged && !descriptionChanged && !locationChanged
        && !statusChanged && !dateTimeChanged) {
      return false;
    }

    try {
      validateAllChanges(newSubject, newDescription, newLocation, newStatus, dateTimeChanged);
    } catch (IllegalArgumentException ex) {
      showError(ex.getMessage());
      return false;
    }

    if (descriptionChanged) {
      applyEdit("description", newDescription, scope);
      hasChanges = true;
    }

    if (locationChanged) {
      applyEdit("location", newLocation, scope);
      hasChanges = true;
    }

    if (statusChanged) {
      applyEdit("status", newStatus.toLowerCase(), scope);
      hasChanges = true;
    }

    if (subjectChanged || dateTimeChanged) {
      applyIdentityChanges(subjectChanged, dateTimeChanged, newSubject, scope);
      hasChanges = true;
    }

    return hasChanges;
  }

  /**
   * Validates all changes upfront before applying any.
   * This minimizes partial updates by catching errors early.
   *
   * @param newSubject      new subject value
   * @param newDescription  new description value
   * @param newLocation     new location value
   * @param newStatus       new status value
   * @param dateTimeChanged whether date/time changed
   * @throws IllegalArgumentException if any validation fails
   */
  private void validateAllChanges(String newSubject, String newDescription,
                                  String newLocation, String newStatus,
                                  boolean dateTimeChanged)
      throws IllegalArgumentException {
    if (newSubject.isEmpty()) {
      throw new IllegalArgumentException("Subject cannot be empty");
    }
    if (newSubject.length() > 200) {
      throw new IllegalArgumentException("Subject too long (max 200 characters)");
    }

    if (newDescription.length() > 1000) {
      throw new IllegalArgumentException("Description too long (max 1000 characters)");
    }

    if (newLocation.length() > 500) {
      throw new IllegalArgumentException("Location too long (max 500 characters)");
    }

    if (!newStatus.equals("PUBLIC") && !newStatus.equals("PRIVATE")) {
      throw new IllegalArgumentException("Invalid status value");
    }

    if (dateTimeChanged && !originalEvent.isAllDay()) {
      LocalTime startTime = parseTime(startHour, startMinute, startAmPm);
      LocalTime endTime = parseTime(endHour, endMinute, endAmPm);

      if (!startTime.isBefore(endTime)) {
        throw new IllegalArgumentException("Start time must be before end time");
      }
    }
  }

  /**
   * Checks if date or time has changed.
   *
   * @return true if date or time changed
   */
  private boolean checkDateTimeChanged() {
    int newMonth = (int) dateMonth.getSelectedItem();
    int newDay = (int) dateDay.getSelectedItem();
    int newYear = (int) dateYear.getSelectedItem();
    java.time.LocalDate newDate = java.time.LocalDate.of(newYear, newMonth, newDay);
    java.time.LocalDate oldDate = originalEvent.getDate();

    if (!newDate.equals(oldDate)) {
      return true;
    }

    if (!originalEvent.isAllDay()) {
      LocalTime newStart = parseTime(startHour, startMinute, startAmPm);
      LocalTime newEnd = parseTime(endHour, endMinute, endAmPm);
      LocalTime oldStart = originalEvent.getStart().toLocalTime();
      LocalTime oldEnd = originalEvent.getEnd().toLocalTime();

      return !newStart.equals(oldStart) || !newEnd.equals(oldEnd);
    }

    return false;
  }

  /**
   * Applies identity property changes (subject, start, end).
   * These properties are part of event identity, so we must apply them in the correct order
   * and track the intermediate identity after each change.
   *
   * @param subjectChanged  whether subject changed
   * @param dateTimeChanged whether date or time changed
   * @param newSubject      the new subject
   * @param scope           the edit scope
   */
  private void applyIdentityChanges(boolean subjectChanged, boolean dateTimeChanged,
                                    String newSubject, EditScope scope) {
    String currentSubject = originalEvent.getSubject();
    LocalDateTime currentStart = originalEvent.getStart();
    LocalDateTime currentEnd = originalEvent.getEnd();

    if (subjectChanged) {
      applyEditWithIdentity("subject", newSubject, scope,
          currentSubject, currentStart, currentEnd);
      currentSubject = newSubject;
    }

    if (dateTimeChanged) {
      int newMonth = (int) dateMonth.getSelectedItem();
      int newDay = (int) dateDay.getSelectedItem();
      int newYear = (int) dateYear.getSelectedItem();
      java.time.LocalDate newDate = java.time.LocalDate.of(newYear, newMonth, newDay);

      LocalTime startTime;
      LocalTime endTime;

      if (originalEvent.isAllDay()) {
        startTime = LocalTime.of(8, 0);
        endTime = LocalTime.of(17, 0);
      } else {
        startTime = parseTime(startHour, startMinute, startAmPm);
        endTime = parseTime(endHour, endMinute, endAmPm);
      }

      LocalDateTime newStart = LocalDateTime.of(newDate, startTime);
      LocalDateTime newEnd = LocalDateTime.of(newDate, endTime);

      applyEditWithIdentity("end", newEnd.toString(), scope,
          currentSubject, currentStart, currentEnd);
      currentEnd = newEnd;

      applyEditWithIdentity("start", newStart.toString(), scope,
          currentSubject, currentStart, currentEnd);
    }
  }

  /**
   * Applies an edit using specific start/end for event identification.
   * This allows us to track intermediate states when multiple properties change.
   *
   * @param property the property to edit
   * @param newValue the new value
   * @param scope    the edit scope
   * @param subject  the event subject
   * @param start    the current start datetime for identification
   * @param end      the current end datetime for identification
   */
  private void applyEditWithIdentity(String property, String newValue, EditScope scope,
                                     String subject, LocalDateTime start, LocalDateTime end) {
    switch (scope) {
      case THIS_EVENT:
        features.editSingleEvent(subject, start, end, property, newValue);
        break;

      case FORWARD:
        features.editEventsForward(subject, start, property, newValue);
        break;

      default:
        features.editEntireSeries(subject, start, property, newValue);
        break;
    }
  }

  /**
   * Applies a single property edit using the controller.
   * Used for non-identity properties (description, location, status).
   *
   * @param property the property name
   * @param newValue the new value
   * @param scope    the edit scope
   */
  private void applyEdit(String property, String newValue, EditScope scope) {
    LocalDateTime start = originalEvent.getStart();
    LocalDateTime end = originalEvent.getEnd();

    switch (scope) {
      case THIS_EVENT:
        features.editSingleEvent(
            originalEvent.getSubject(),
            start,
            end,
            property,
            newValue
        );
        break;

      case FORWARD:
        features.editEventsForward(
            originalEvent.getSubject(),
            start,
            property,
            newValue
        );
        break;

      default:
        features.editEntireSeries(
            originalEvent.getSubject(),
            start,
            property,
            newValue
        );
        break;
    }
  }

  /**
   * Gets the selected edit scope.
   *
   * @return the edit scope
   */
  private EditScope getEditScope() {
    if (editForwardRadio.isSelected()) {
      return EditScope.FORWARD;
    } else if (editSeriesRadio.isSelected()) {
      return EditScope.ENTIRE_SERIES;
    } else {
      return EditScope.THIS_EVENT;
    }
  }

  /**
   * Parses time from dropdowns.
   */
  private LocalTime parseTime(JComboBox<Integer> hourBox,
                              JComboBox<Integer> minuteBox,
                              JComboBox<String> amPmBox) {
    int hour = (int) hourBox.getSelectedItem();
    int minute = (int) minuteBox.getSelectedItem();
    String amPm = (String) amPmBox.getSelectedItem();

    if (amPm.equals("PM") && hour != 12) {
      hour += 12;
    } else if (amPm.equals("AM") && hour == 12) {
      hour = 0;
    }

    return LocalTime.of(hour, minute);
  }

  /**
   * Formats LocalTime to HH:mm format for controller.
   */
  private String formatTime(LocalTime time) {
    return String.format("%02d:%02d", time.getHour(), time.getMinute());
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
   * Checks if the dialog was confirmed.
   *
   * @return true if Save was clicked, false if canceled
   */
  public boolean isConfirmed() {
    return confirmed;
  }

  /**
   * Enum for edit scope selection.
   */
  private enum EditScope {
    THIS_EVENT,
    FORWARD,
    ENTIRE_SERIES
  }
}
