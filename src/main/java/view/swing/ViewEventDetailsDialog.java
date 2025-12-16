package view.swing;

import controller.CalendarFeatures;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import view.CalendarGuiView;
import viewmodel.EventViewModel;

/**
 * Dialog for viewing event details in read-only mode.
 * Displays all event properties including subject, date/time, location,
 * description, and status in a clean, organized layout.
 * Provides options to close the dialog or open the edit dialog.
 */
public class ViewEventDetailsDialog extends JDialog {

  private final CalendarGuiView parentView;
  private final CalendarFeatures features;
  private final EventViewModel event;

  /**
   * Constructor for ViewEventDetailsDialog.
   *
   * @param parent   the parent window
   * @param features the features callback interface
   * @param event    the event to display
   */
  public ViewEventDetailsDialog(CalendarGuiView parent, CalendarFeatures features,
                                EventViewModel event) {
    super(parent, "Event Details", true);
    this.parentView = parent;
    this.features = features;
    this.event = event;

    initializeComponents();
    pack();
    setLocationRelativeTo(parent);
  }

  /**
   * Initializes all dialog components.
   */
  private void initializeComponents() {
    setLayout(new BorderLayout(10, 10));

    JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
    contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    JPanel detailsPanel = createDetailsPanel();
    contentPanel.add(detailsPanel, BorderLayout.CENTER);

    add(contentPanel, BorderLayout.CENTER);

    add(createButtonPanel(), BorderLayout.SOUTH);

    setMinimumSize(new java.awt.Dimension(500, 400));
  }

  /**
   * Creates the details panel showing all event information.
   */
  private JPanel createDetailsPanel() {
    JPanel panel = new JPanel(new BorderLayout(10, 10));

    JLabel subjectLabel = new JLabel(event.getSubject());
    subjectLabel.setFont(new Font("Arial", Font.BOLD, 20));
    subjectLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
    panel.add(subjectLabel, BorderLayout.NORTH);

    JPanel gridPanel = new JPanel(new GridLayout(0, 2, 10, 10));
    gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

    addDetailRow(gridPanel, "Date:", formatDate());
    addDetailRow(gridPanel, "Time:", formatTime());

    if (event.getLocation() != null && !event.getLocation().trim().isEmpty()) {
      addDetailRow(gridPanel, "Location:", event.getLocation());
    }

    if (event.getStatus() != null && !event.getStatus().trim().isEmpty()) {
      addDetailRow(gridPanel, "Status:", event.getStatus());
    }

    panel.add(gridPanel, BorderLayout.CENTER);

    if (event.getDescription() != null && !event.getDescription().trim().isEmpty()) {
      JPanel descPanel = new JPanel(new BorderLayout(5, 5));
      descPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

      JLabel descLabel = new JLabel("Description:");
      descLabel.setFont(new Font("Arial", Font.BOLD, 12));
      descPanel.add(descLabel, BorderLayout.NORTH);

      JTextArea descArea = new JTextArea(event.getDescription());
      descArea.setEditable(false);
      descArea.setLineWrap(true);
      descArea.setWrapStyleWord(true);
      descArea.setRows(5);
      descArea.setBackground(panel.getBackground());
      descArea.setBorder(BorderFactory.createEtchedBorder());

      JScrollPane scrollPane = new JScrollPane(descArea);
      descPanel.add(scrollPane, BorderLayout.CENTER);

      panel.add(descPanel, BorderLayout.SOUTH);
    }

    return panel;
  }

  /**
   * Adds a detail row to the grid panel.
   */
  private void addDetailRow(JPanel gridPanel, String label, String value) {
    JLabel labelComponent = new JLabel(label);
    labelComponent.setFont(new Font("Arial", Font.BOLD, 12));
    gridPanel.add(labelComponent);

    JLabel valueComponent = new JLabel(value);
    valueComponent.setFont(new Font("Arial", Font.PLAIN, 12));
    gridPanel.add(valueComponent);
  }

  /**
   * Formats the event date for display.
   */
  private String formatDate() {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");
    return event.getDate().format(formatter);
  }

  /**
   * Formats the event time for display.
   */
  private String formatTime() {
    if (event.isAllDay()) {
      return "All Day";
    } else {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mm a");
      return event.getStartTime().format(formatter)
          + " - " + event.getEndTime().format(formatter);
    }
  }

  /**
   * Creates the button panel.
   */
  private JPanel createButtonPanel() {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

    JButton editBtn = new JButton("Edit Event");
    editBtn.addActionListener(e -> handleEdit());

    JButton closeBtn = new JButton("Close");
    closeBtn.addActionListener(e -> dispose());

    panel.add(editBtn);
    panel.add(closeBtn);

    return panel;
  }

  /**
   * Handles the Edit button click.
   * Opens the EditEventDialog for this event.
   */
  private void handleEdit() {
    dispose();

    EditEventDialog editDialog = new EditEventDialog(parentView, features, event);
    editDialog.setVisible(true);

    if (editDialog.isConfirmed()) {
      parentView.refreshDisplay();
      parentView.clearEventList();
    }
  }
}
