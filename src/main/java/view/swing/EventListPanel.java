package view.swing;

import controller.CalendarFeatures;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import view.CalendarGuiView;
import viewmodel.EventViewModel;

/**
 * Panel component for displaying events and event actions.
 * Shows a list of events for a selected date and provides
 * buttons for creating and editing events.
 */
public class EventListPanel extends JPanel {

  private final CalendarGuiView parentView;

  private CalendarFeatures features;
  private JLabel headerLabel;
  private JTextField searchField;
  private JButton searchBtn;
  private JButton clearSearchBtn;
  private JList<String> eventList;
  private DefaultListModel<String> eventListModel;
  private JButton createEventBtn;
  private JButton editEventBtn;

  private LocalDate currentDisplayDate;
  private List<EventViewModel> currentEvents;
  private boolean isSearchMode = false;

  /**
   * Constructor for EventListPanel.
   *
   * @param parentView the parent view
   */
  public EventListPanel(CalendarGuiView parentView) {
    this.parentView = parentView;
    this.currentDisplayDate = LocalDate.now();
    initializeComponents();
  }

  /**
   * Connects this panel to the controller via features callbacks.
   * Called by CalendarGuiView after controller connection.
   */
  public void addFeatures(CalendarFeatures features) {
    this.features = features;
  }

  /**
   * Initializes all UI components and sets up layout.
   */
  private void initializeComponents() {
    setLayout(new BorderLayout(5, 5));
    setPreferredSize(new Dimension(300, 0));

    JPanel topPanel = new JPanel(new BorderLayout(5, 5));

    headerLabel = new JLabel("Events:");
    headerLabel.setFont(headerLabel.getFont().deriveFont(14f));
    topPanel.add(headerLabel, BorderLayout.NORTH);

    JPanel searchPanel = createSearchPanel();
    topPanel.add(searchPanel, BorderLayout.SOUTH);

    add(topPanel, BorderLayout.NORTH);

    eventListModel = new DefaultListModel<>();
    eventList = new JList<>(eventListModel);
    eventList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

    eventList.addMouseListener(new java.awt.event.MouseAdapter() {
      @Override
      public void mouseClicked(java.awt.event.MouseEvent evt) {
        if (evt.getClickCount() == 2) {
          int index = eventList.locationToIndex(evt.getPoint());
          if (index >= 0 && currentEvents != null && index < currentEvents.size()) {
            EventViewModel selectedEvent = currentEvents.get(index);
            openEventDetailsDialog(selectedEvent);
          }
        }
      }
    });

    add(new JScrollPane(eventList), BorderLayout.CENTER);

    JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 5, 5));

    createEventBtn = new JButton("Create Event");
    createEventBtn.addActionListener(e -> handleCreateEvent());
    buttonPanel.add(createEventBtn);

    JButton viewDetailsBtn = new JButton("View Details");
    viewDetailsBtn.addActionListener(e -> handleViewDetails());
    buttonPanel.add(viewDetailsBtn);

    editEventBtn = new JButton("Edit Event");
    editEventBtn.addActionListener(e -> handleEditEvent());
    buttonPanel.add(editEventBtn);

    add(buttonPanel, BorderLayout.SOUTH);
  }

  /**
   * Creates the search panel with search field and buttons.
   */
  private JPanel createSearchPanel() {
    JPanel panel = new JPanel(new BorderLayout(3, 3));
    panel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

    JPanel fieldPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
    fieldPanel.add(new JLabel("Search:"));

    searchField = new JTextField(12);
    searchField.addActionListener(e -> handleSearch());
    fieldPanel.add(searchField);

    panel.add(fieldPanel, BorderLayout.CENTER);

    final JPanel btnPanel = new JPanel(new GridLayout(1, 2, 3, 0));

    searchBtn = new JButton("🔍");
    searchBtn.setToolTipText("Search events by subject");
    searchBtn.addActionListener(e -> handleSearch());
    btnPanel.add(searchBtn);

    clearSearchBtn = new JButton("✕");
    clearSearchBtn.setToolTipText("Clear search and return to date view");
    clearSearchBtn.addActionListener(e -> handleClearSearch());
    clearSearchBtn.setEnabled(false);
    btnPanel.add(clearSearchBtn);

    panel.add(btnPanel, BorderLayout.EAST);

    return panel;
  }

  /**
   * Handles create event button click.
   * Opens CreateEventDialog with current date pre-filled.
   */
  private void handleCreateEvent() {
    CreateEventDialog
        dialog = new CreateEventDialog(parentView, features, currentDisplayDate);
    dialog.setVisible(true);

    if (dialog.isConfirmed()) {
      parentView.refreshDisplay();
      parentView.clearEventList();

      JOptionPane.showMessageDialog(this,
          "Event created successfully!",
          "Success",
          JOptionPane.INFORMATION_MESSAGE);
    }
  }

  /**
   * Handles view details button click.
   * Opens ViewEventDetailsDialog for the selected event.
   */
  private void handleViewDetails() {
    int selectedIndex = eventList.getSelectedIndex();
    if (selectedIndex == -1) {
      JOptionPane.showMessageDialog(this,
          "Please select an event to view details",
          "No Event Selected",
          JOptionPane.WARNING_MESSAGE);
      return;
    }

    EventViewModel selectedEvent = currentEvents.get(selectedIndex);

    openEventDetailsDialog(selectedEvent);
  }

  /**
   * Handles edit event button click.
   * Opens EditEventDialog for the selected event.
   */
  private void handleEditEvent() {
    int selectedIndex = eventList.getSelectedIndex();
    if (selectedIndex == -1) {
      JOptionPane.showMessageDialog(this,
          "Please select an event to edit",
          "No Event Selected",
          JOptionPane.WARNING_MESSAGE);
      return;
    }

    EventViewModel selectedEvent = currentEvents.get(selectedIndex);

    EditEventDialog
        dialog = new EditEventDialog(parentView, features, selectedEvent);
    dialog.setVisible(true);

    if (dialog.isConfirmed()) {
      parentView.refreshDisplay();
      parentView.clearEventList();

      JOptionPane.showMessageDialog(this,
          "Event updated successfully!",
          "Success",
          JOptionPane.INFORMATION_MESSAGE);
    }
  }

  /**
   * Refreshes the event list for the given date.
   * If in search mode, maintains search results.
   *
   * @param date the date to display events for
   */
  public void refresh(LocalDate date) {
    this.currentDisplayDate = date;

    if (isSearchMode) {
      return;
    }

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM d, yyyy");
    headerLabel.setText("Events for: " + date.format(formatter));

    eventListModel.clear();

    currentEvents = features.getEventsOnDate(date);

    for (EventViewModel event : currentEvents) {
      eventListModel.addElement(event.toString());
    }

    if (currentEvents.isEmpty()) {
      headerLabel.setText("Events for: " + date.format(formatter) + " (None)");
    } else {
      headerLabel.setText("Events for: " + date.format(formatter)
          + " (" + currentEvents.size() + ")");
    }
  }

  /**
   * Handles search button click or Enter key in search field.
   */
  private void handleSearch() {
    String query = searchField.getText().trim();

    if (query.isEmpty()) {
      JOptionPane.showMessageDialog(this,
          "Please enter a search term",
          "Empty Search",
          JOptionPane.WARNING_MESSAGE);
      return;
    }

    List<EventViewModel> results = features.searchEvents(query);

    displaySearchResults(results, query);

    clearSearchBtn.setEnabled(true);
    isSearchMode = true;
  }

  /**
   * Handles clear search button click.
   * Returns to date view mode.
   */
  private void handleClearSearch() {
    searchField.setText("");
    isSearchMode = false;
    clearSearchBtn.setEnabled(false);

    refresh(currentDisplayDate);
  }

  /**
   * Displays search results in the event list.
   *
   * @param results the search results
   * @param query   the search query
   */
  private void displaySearchResults(List<EventViewModel> results, String query) {
    headerLabel.setText("Search: \"" + query + "\" (" + results.size() + " found)");
    currentEvents = results;

    eventListModel.clear();

    if (results.isEmpty()) {
      eventListModel.addElement("No events found");
    } else {
      for (EventViewModel event : results) {
        String display = formatEventWithDate(event);
        eventListModel.addElement(display);
      }
    }
  }

  /**
   * Formats an event for display with date and time information.
   *
   * @param event the event to format
   * @return formatted string with subject, date, and time
   */
  private String formatEventWithDate(EventViewModel event) {
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy");
    DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("h:mm a");

    String dateStr = event.getDate().format(dateFormatter);
    String timeStr;

    if (event.isAllDay()) {
      timeStr = "All Day";
    } else {
      timeStr = event.getStartTime().format(timeFormatter)
          + "-" + event.getEndTime().format(timeFormatter);
    }

    return event.getSubject() + " | " + dateStr + " | " + timeStr;
  }

  /**
   * Clears the event list panel.
   * Resets the header and removes all events from display.
   * Called after create/edit operations to give users a clean slate.
   */
  public void clear() {
    isSearchMode = false;
    searchField.setText("");
    clearSearchBtn.setEnabled(false);
    eventListModel.clear();
    currentEvents = null;
    headerLabel.setText("Events:");
    eventList.clearSelection();
  }

  /**
   * Gets the currently selected EventViewModel.
   *
   * @return the selected EventViewModel, or null if none selected
   */
  public EventViewModel getSelectedEvent() {
    int selectedIndex = eventList.getSelectedIndex();
    if (selectedIndex == -1 || currentEvents == null || selectedIndex >= currentEvents.size()) {
      return null;
    }
    return currentEvents.get(selectedIndex);
  }

  /**
   * Opens the event details dialog for a given event.
   *
   * @param event the event to display details for
   */
  private void openEventDetailsDialog(EventViewModel event) {
    view.swing.ViewEventDetailsDialog
        detailsDialog = new view.swing.ViewEventDetailsDialog(parentView, features, event);
    detailsDialog.setVisible(true);
  }
}
