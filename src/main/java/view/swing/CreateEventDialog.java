package view.swing;

import controller.CalendarFeatures;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import view.CalendarGuiView;

/**
 * Dialog for creating new calendar events.
 * Supports single events, all-day events, and recurring events
 * with flexible repeat patterns and termination options.
 */
public class CreateEventDialog extends JDialog {

  private final CalendarFeatures features;
  private final LocalDate preselectedDate;

  private JTextField subjectField;
  private JTextArea descriptionArea;
  private JTextField locationField;
  private JComboBox<String> statusCombo;
  private JComboBox<Integer> dateMonth;
  private JComboBox<Integer> dateDay;
  private JComboBox<Integer> dateYear;
  private JCheckBox allDayCheckbox;
  private JComboBox<Integer> startHour;
  private JComboBox<Integer> startMinute;
  private JComboBox<String> startAmPm;
  private JComboBox<Integer> endHour;
  private JComboBox<Integer> endMinute;
  private JComboBox<String> endAmPm;
  private JCheckBox recurringCheckbox;

  private JPanel recurringOptionsPanel;
  private JCheckBox[] weekdayCheckboxes;
  private JRadioButton repeatCountRadio;
  private JRadioButton repeatUntilRadio;
  private JTextField repeatCountField;
  private JComboBox<Integer> untilMonth;
  private JComboBox<Integer> untilDay;
  private JComboBox<Integer> untilYear;

  private boolean confirmed = false;

  /**
   * Constructor for CreateEventDialog.
   *
   * @param parent       the parent window
   * @param features     the GUI controller
   * @param selectedDate the pre-selected date from the calendar
   */
  public CreateEventDialog(CalendarGuiView parent,
                           CalendarFeatures features,
                           LocalDate selectedDate) {
    super(parent, "Create Event", true);
    this.features = features;
    this.preselectedDate = selectedDate;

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

    formPanel.add(createSubjectPanel());

    formPanel.add(createDescriptionPanel());

    formPanel.add(createLocationPanel());

    formPanel.add(createStatusPanel());

    formPanel.add(createDatePanel());

    JPanel allDayPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    allDayCheckbox = new JCheckBox("All-Day Event");
    allDayCheckbox.addActionListener(e -> toggleTimeFields());
    allDayPanel.add(allDayCheckbox);
    formPanel.add(allDayPanel);

    formPanel.add(createTimePanel());

    JPanel recurringPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    recurringCheckbox = new JCheckBox("Recurring Event");
    recurringCheckbox.addActionListener(e -> toggleRecurringOptions());
    recurringPanel.add(recurringCheckbox);
    formPanel.add(recurringPanel);

    recurringOptionsPanel = createRecurringOptionsPanel();
    formPanel.add(recurringOptionsPanel);

    add(formPanel, BorderLayout.CENTER);

    add(createButtonPanel(), BorderLayout.SOUTH);

    // Set minimum size to prevent clipping
    setMinimumSize(new java.awt.Dimension(550, 600));
  }

  /**
   * Creates the subject input panel.
   */
  private JPanel createSubjectPanel() {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    panel.add(new JLabel("Subject:"));
    subjectField = new JTextField(25);
    panel.add(subjectField);
    return panel;
  }

  /**
   * Creates the description input panel.
   */
  private JPanel createDescriptionPanel() {
    JPanel panel = new JPanel(new BorderLayout(5, 5));
    panel.add(new JLabel("Description:"), BorderLayout.NORTH);
    descriptionArea = new JTextArea(3, 25);
    descriptionArea.setLineWrap(true);
    descriptionArea.setWrapStyleWord(true);
    descriptionArea.setBorder(BorderFactory.createEtchedBorder());
    panel.add(new JScrollPane(descriptionArea), BorderLayout.CENTER);
    return panel;
  }

  /**
   * Creates the location input panel.
   */
  private JPanel createLocationPanel() {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    panel.add(new JLabel("Location:"));
    locationField = new JTextField(25);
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
    statusCombo.setSelectedItem("PUBLIC");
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
    dateMonth.setSelectedItem(preselectedDate.getMonthValue());

    Integer[] days = new Integer[31];
    for (int i = 0; i < 31; i++) {
      days[i] = i + 1;
    }
    dateDay = new JComboBox<>(days);
    dateDay.setSelectedItem(preselectedDate.getDayOfMonth());

    int currentYear = LocalDate.now().getYear();
    Integer[] years = new Integer[7];
    for (int i = 0; i < 7; i++) {
      years[i] = currentYear - 1 + i;
    }
    dateYear = new JComboBox<>(years);
    dateYear.setSelectedItem(preselectedDate.getYear());

    panel.add(dateMonth);
    panel.add(new JLabel("/"));
    panel.add(dateDay);
    panel.add(new JLabel("/"));
    panel.add(dateYear);

    return panel;
  }

  /**
   * Creates the time selection panel.
   */
  private JPanel createTimePanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

    JPanel startPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    startPanel.add(new JLabel("Start Time:"));

    Integer[] hours = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
    Integer[] minutes = {0, 15, 30, 45};

    startHour = new JComboBox<>(hours);
    startHour.setSelectedItem(9);
    startMinute = new JComboBox<>(minutes);
    startMinute.setSelectedItem(0);
    startAmPm = new JComboBox<>(new String[] {"AM", "PM"});
    startAmPm.setSelectedItem("AM");

    startPanel.add(startHour);
    startPanel.add(new JLabel(":"));
    startPanel.add(startMinute);
    startPanel.add(startAmPm);

    JPanel endPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    endPanel.add(new JLabel("End Time:  "));

    endHour = new JComboBox<>(hours);
    endHour.setSelectedItem(10);
    endMinute = new JComboBox<>(minutes);
    endMinute.setSelectedItem(0);
    endAmPm = new JComboBox<>(new String[] {"AM", "PM"});
    endAmPm.setSelectedItem("AM");

    endPanel.add(endHour);
    endPanel.add(new JLabel(":"));
    endPanel.add(endMinute);
    endPanel.add(endAmPm);

    panel.add(startPanel);
    panel.add(endPanel);

    return panel;
  }

  /**
   * Creates the recurring options panel.
   */
  private JPanel createRecurringOptionsPanel() {
    JPanel panel = new JPanel();
    panel.setBorder(BorderFactory.createTitledBorder("Repeat Options"));
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

    JPanel weekdayPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    weekdayPanel.add(new JLabel("Repeat on:"));

    String[] dayLabels = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    weekdayCheckboxes = new JCheckBox[7];
    for (int i = 0; i < 7; i++) {
      weekdayCheckboxes[i] = new JCheckBox(dayLabels[i]);
      weekdayCheckboxes[i].setEnabled(false);
      weekdayPanel.add(weekdayCheckboxes[i]);
    }
    panel.add(weekdayPanel);

    final ButtonGroup terminationGroup = new ButtonGroup();

    final JPanel countPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    repeatCountRadio = new JRadioButton("Repeat");
    repeatCountRadio.setSelected(true);
    repeatCountRadio.setEnabled(false);
    terminationGroup.add(repeatCountRadio);

    repeatCountField = new JTextField("10", 5);
    repeatCountField.setEnabled(false);

    countPanel.add(repeatCountRadio);
    countPanel.add(repeatCountField);
    countPanel.add(new JLabel("times"));
    panel.add(countPanel);

    final JPanel untilPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    repeatUntilRadio = new JRadioButton("Repeat until");
    repeatUntilRadio.setEnabled(false);
    terminationGroup.add(repeatUntilRadio);

    Integer[] months = new Integer[12];
    for (int i = 0; i < 12; i++) {
      months[i] = i + 1;
    }
    untilMonth = new JComboBox<>(months);
    untilMonth.setEnabled(false);

    Integer[] days = new Integer[31];
    for (int i = 0; i < 31; i++) {
      days[i] = i + 1;
    }
    untilDay = new JComboBox<>(days);
    untilDay.setEnabled(false);

    int currentYear = LocalDate.now().getYear();
    Integer[] years = new Integer[7];
    for (int i = 0; i < 7; i++) {
      years[i] = currentYear - 1 + i;
    }
    untilYear = new JComboBox<>(years);
    untilYear.setEnabled(false);

    untilPanel.add(repeatUntilRadio);
    untilPanel.add(untilMonth);
    untilPanel.add(new JLabel("/"));
    untilPanel.add(untilDay);
    untilPanel.add(new JLabel("/"));
    untilPanel.add(untilYear);
    panel.add(untilPanel);

    return panel;
  }

  /**
   * Creates the button panel.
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
   * Toggles time field availability based on all-day checkbox.
   */
  private void toggleTimeFields() {
    boolean enabled = !allDayCheckbox.isSelected();
    startHour.setEnabled(enabled);
    startMinute.setEnabled(enabled);
    startAmPm.setEnabled(enabled);
    endHour.setEnabled(enabled);
    endMinute.setEnabled(enabled);
    endAmPm.setEnabled(enabled);
  }

  /**
   * Toggles recurring options based on recurring checkbox.
   */
  private void toggleRecurringOptions() {
    boolean enabled = recurringCheckbox.isSelected();

    for (JCheckBox cb : weekdayCheckboxes) {
      cb.setEnabled(enabled);
    }
    repeatCountRadio.setEnabled(enabled);
    repeatUntilRadio.setEnabled(enabled);
    repeatCountField.setEnabled(enabled);
    untilMonth.setEnabled(enabled);
    untilDay.setEnabled(enabled);
    untilYear.setEnabled(enabled);
  }

  /**
   * Handles the Create button click.
   */
  private void handleCreate() {
    try {
      String subject = subjectField.getText().trim();
      if (subject.isEmpty()) {
        showError("Subject cannot be empty");
        return;
      }

      int month = (int) dateMonth.getSelectedItem();
      int day = (int) dateDay.getSelectedItem();
      int year = (int) dateYear.getSelectedItem();
      LocalDate eventDate = LocalDate.of(year, month, day);

      boolean success;
      if (allDayCheckbox.isSelected()) {
        success = createAllDayEvent(subject, eventDate);
      } else {
        success = createTimedEvent(subject, eventDate);
      }

      if (success) {
        confirmed = true;
        dispose();
      }

    } catch (Exception ex) {
      showError("Error creating event: " + ex.getMessage());
    }
  }

  /**
   * Creates an all-day event (single or recurring).
   *
   * @return true if event was successfully created, false if validation failed
   */
  private boolean createAllDayEvent(String subject, LocalDate date) {
    if (recurringCheckbox.isSelected()) {
      Set<DayOfWeek> repeatDays = getSelectedWeekdays();

      if (repeatDays.isEmpty()) {
        showError("Please select at least one day to repeat on");
        return false;
      }

      if (repeatCountRadio.isSelected()) {
        try {
          int count = Integer.parseInt(repeatCountField.getText().trim());
          if (count <= 0) {
            showError("Repeat count must be greater than 0");
            return false;
          }
          features.createAllDayRecurringEventByCount(subject, date, repeatDays, count);
        } catch (NumberFormatException ex) {
          showError("Invalid repeat count. Please enter a number.");
          return false;
        }
      } else {
        int month = (int) untilMonth.getSelectedItem();
        int day = (int) untilDay.getSelectedItem();
        int year = (int) untilYear.getSelectedItem();
        LocalDate untilDate = LocalDate.of(year, month, day);

        if (untilDate.isBefore(date)) {
          showError("Until date cannot be before start date");
          return false;
        }

        features.createAllDayRecurringEventUntilDate(subject, date, repeatDays, untilDate);
      }
    } else {
      features.createAllDayEvent(subject, date);
    }

    applyAdditionalProperties(subject, date.atTime(8, 0), date.atTime(17, 0));
    return true;
  }

  /**
   * Creates a timed event (single or recurring).
   *
   * @return true if event was successfully created, false if validation failed
   */
  private boolean createTimedEvent(String subject, LocalDate date) {
    LocalTime startTime = parseTime(startHour, startMinute, startAmPm);
    LocalTime endTime = parseTime(endHour, endMinute, endAmPm);

    if (!startTime.isBefore(endTime)) {
      showError("Start time must be before end time");
      return false;
    }

    LocalDateTime start = LocalDateTime.of(date, startTime);
    LocalDateTime end = LocalDateTime.of(date, endTime);

    if (recurringCheckbox.isSelected()) {
      boolean success = createRecurringEvent(subject, start, end);
      if (!success) {
        return false;
      }
    } else {
      features.createEvent(subject, start, end);
    }

    applyAdditionalProperties(subject, start, end);
    return true;
  }

  /**
   * Creates a recurring event with weekday pattern and termination.
   *
   * @return true if event was successfully created, false if validation failed
   */
  private boolean createRecurringEvent(String subject, LocalDateTime start, LocalDateTime end) {
    Set<DayOfWeek> repeatDays = getSelectedWeekdays();

    if (repeatDays.isEmpty()) {
      showError("Please select at least one day to repeat on");
      return false;
    }

    if (repeatCountRadio.isSelected()) {
      try {
        int count = Integer.parseInt(repeatCountField.getText().trim());
        if (count <= 0) {
          showError("Repeat count must be greater than 0");
          return false;
        }
        features.createRecurringEventByCount(subject, start, end, repeatDays, count);
      } catch (NumberFormatException ex) {
        showError("Invalid repeat count. Please enter a number.");
        return false;
      }
    } else {
      int month = (int) untilMonth.getSelectedItem();
      int day = (int) untilDay.getSelectedItem();
      int year = (int) untilYear.getSelectedItem();
      LocalDate untilDate = LocalDate.of(year, month, day);
      LocalDate startDate = start.toLocalDate();

      if (untilDate.isBefore(startDate)) {
        showError("Until date cannot be before start date");
        return false;
      }

      features.createRecurringEventUntilDate(subject, start, end, repeatDays, untilDate);
    }

    return true;
  }

  /**
   * Gets the set of selected weekdays from checkboxes.
   *
   * @return set of selected DayOfWeek values
   */
  private Set<DayOfWeek> getSelectedWeekdays() {
    Set<DayOfWeek> days = new HashSet<>();

    DayOfWeek[] dayMapping = {
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY,
        DayOfWeek.SATURDAY,
        DayOfWeek.SUNDAY
    };

    for (int i = 0; i < 7; i++) {
      if (weekdayCheckboxes[i].isSelected()) {
        days.add(dayMapping[i]);
      }
    }

    return days;
  }

  /**
   * Parses time from hour, minute, and AM/PM dropdowns.
   *
   * @param hourBox   the hour dropdown (1-12)
   * @param minuteBox the minute dropdown
   * @param amPmBox   the AM/PM dropdown
   * @return LocalTime in 24-hour format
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
   * @return true if Create was clicked, false if canceled
   */
  public boolean isConfirmed() {
    return confirmed;
  }

  /**
   * Applies additional properties (description, location, status) to a created event.
   * This is called after the event is created to set optional properties.
   * Validates all properties BEFORE applying any to minimize partial updates.
   *
   * @param subject the event subject
   * @param start   the start datetime
   * @param end     the end datetime
   */
  private void applyAdditionalProperties(String subject, LocalDateTime start, LocalDateTime end) {
    String description = descriptionArea.getText().trim();
    String location = locationField.getText().trim();
    String status = (String) statusCombo.getSelectedItem();

    LocalDateTime actualStart = start;
    if (recurringCheckbox.isSelected()) {
      Set<DayOfWeek> repeatDays = getSelectedWeekdays();
      actualStart = findFirstOccurrence(start, repeatDays);
    }

    try {
      validateAdditionalProperties(description, location, status);
    } catch (IllegalArgumentException ex) {
      showError("Event created but properties could not be set: " + ex.getMessage());
      return;
    }

    try {
      if (!description.isEmpty()) {
        if (recurringCheckbox.isSelected()) {
          features.editEntireSeries(subject, actualStart, "description", description);
        } else {
          features.editSingleEvent(subject, start, end, "description", description);
        }
      }

      if (!location.isEmpty()) {
        if (recurringCheckbox.isSelected()) {
          features.editEntireSeries(subject, actualStart, "location", location);
        } else {
          features.editSingleEvent(subject, start, end, "location", location);
        }
      }

      if (recurringCheckbox.isSelected()) {
        features.editEntireSeries(subject, actualStart, "status", status.toLowerCase());
      } else {
        features.editSingleEvent(subject, start, end, "status", status.toLowerCase());
      }
    } catch (IllegalArgumentException ex) {
      if (ex.getMessage() != null && ex.getMessage().contains("Invalid events count")) {
        return;
      }

      showError("Event created but some properties could not be set: " + ex.getMessage());
    }
  }

  /**
   * Validates additional properties before applying them.
   * This is part of the upfront validation strategy to minimize partial updates.
   *
   * @param description the description to validate
   * @param location    the location to validate
   * @param status      the status to validate
   * @throws IllegalArgumentException if any validation fails
   */
  private void validateAdditionalProperties(String description, String location, String status)
      throws IllegalArgumentException {
    if (!description.isEmpty() && description.length() > 1000) {
      throw new IllegalArgumentException("Description too long (max 1000 characters)");
    }

    if (!location.isEmpty() && location.length() > 500) {
      throw new IllegalArgumentException("Location too long (max 500 characters)");
    }

    if (status == null || (!status.equals("PUBLIC") && !status.equals("PRIVATE"))) {
      throw new IllegalArgumentException("Invalid status value");
    }
  }

  /**
   * Finds the first occurrence date for a recurring event.
   * Starting from the given date, finds the first date whose day of week
   * is in the repeatDays set.
   *
   * @param start      the initial start datetime
   * @param repeatDays the set of days to repeat on
   * @return the datetime of the first actual occurrence
   * @throws IllegalArgumentException if repeatDays is empty
   */
  private LocalDateTime findFirstOccurrence(LocalDateTime start, Set<DayOfWeek> repeatDays) {
    if (repeatDays == null || repeatDays.isEmpty()) {
      throw new IllegalArgumentException("Repeat days cannot be empty");
    }

    LocalDate currentDate = start.toLocalDate();
    LocalTime time = start.toLocalTime();

    int daysChecked = 0;
    while (!repeatDays.contains(currentDate.getDayOfWeek()) && daysChecked < 7) {
      currentDate = currentDate.plusDays(1);
      daysChecked++;
    }

    if (daysChecked >= 7) {
      throw new IllegalArgumentException("No matching repeat day found in next 7 days");
    }

    return LocalDateTime.of(currentDate, time);
  }
}
