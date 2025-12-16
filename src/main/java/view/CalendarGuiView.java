package view;

import controller.CalendarFeatures;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import javax.swing.JFrame;
import javax.swing.JPanel;
import view.swing.CalendarSelectorPanel;
import view.swing.EventListPanel;
import view.swing.NavigationPanel;
import view.swing.ViewSwitcherPanel;

/**
 * Main GUI window for the calendar application.
 * Coordinates all UI components and manages view switching.
 * Follows component-based architecture with separate panels for different responsibilities.
 * Uses the Features callback pattern for communication with the controller.
 */
public class CalendarGuiView extends JFrame implements IcalendarGuiView {

  private CalendarFeatures features;

  private ViewMode currentViewMode;
  private LocalDate currentDate;

  private CalendarSelectorPanel calendarSelectorPanel;
  private ViewSwitcherPanel viewSwitcherPanel;
  private EventListPanel eventListPanel;
  private NavigationPanel navigationPanel;

  private JPanel viewContainer;
  private CardLayout cardLayout;
  private CalendarViewPanel monthViewPanel;
  private CalendarViewPanel weekViewPanel;
  private CalendarViewPanel dayViewPanel;

  /**
   * Constructor for CalendarGuiView.
   */
  public CalendarGuiView() {
    this.currentViewMode = ViewMode.MONTH;
    this.currentDate = LocalDate.now();

    initializeFrame();
    initializeComponents();
  }

  /**
   * Initializes the JFrame properties.
   */
  private void initializeFrame() {
    setTitle("Calendar Application");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(1200, 800);
    setLocationRelativeTo(null); // Center on screen
    setLayout(new BorderLayout(10, 10));
  }

  /**
   * Initializes all UI components and assembles the window.
   * Components are created without controller reference.
   * They will receive features callbacks via their own addFeatures() methods.
   */
  private void initializeComponents() {
    calendarSelectorPanel = new CalendarSelectorPanel(this);
    viewSwitcherPanel = new ViewSwitcherPanel(this);
    eventListPanel = new EventListPanel(this);
    navigationPanel = new NavigationPanel(this);

    viewContainer = createViewContainer();

    JPanel topPanel = new JPanel(new BorderLayout(10, 5));
    topPanel.add(calendarSelectorPanel, BorderLayout.WEST);
    topPanel.add(viewSwitcherPanel, BorderLayout.CENTER);

    add(topPanel, BorderLayout.NORTH);
    add(viewContainer, BorderLayout.CENTER);
    add(eventListPanel, BorderLayout.EAST);
    add(navigationPanel, BorderLayout.SOUTH);
  }

  /**
   * Creates the view container with CardLayout and view panels.
   *
   * @return the view container panel
   */
  private JPanel createViewContainer() {
    JPanel container = new JPanel();
    cardLayout = new CardLayout();
    container.setLayout(cardLayout);

    monthViewPanel = new MonthViewPanel(this);
    dayViewPanel = new DayViewPanel(this);
    weekViewPanel = new WeekViewPanel(this);

    container.add(monthViewPanel, ViewMode.MONTH.name());
    container.add(weekViewPanel, ViewMode.WEEK.name());
    container.add(dayViewPanel, ViewMode.DAY.name());

    cardLayout.show(container, ViewMode.MONTH.name());

    return container;
  }

  /**
   * Connects the controller to this view via the Features callback pattern.
   * Called by the controller after view construction.
   * Passes features to all child components that need controller access.
   *
   * @param features the features callback interface implemented by controller
   */
  @Override
  public void addFeatures(CalendarFeatures features) {
    this.features = features;

    calendarSelectorPanel.addFeatures(features);
    eventListPanel.addFeatures(features);
    monthViewPanel.addFeatures(features);
    weekViewPanel.addFeatures(features);
    dayViewPanel.addFeatures(features);

    refreshDisplay();
  }


  /**
   * Called when view mode is changed via ViewSwitcherPanel.
   *
   * @param newMode the new view mode
   */
  public void onViewModeChanged(ViewMode newMode) {
    currentViewMode = newMode;
    cardLayout.show(viewContainer, newMode.name());
    refreshDisplay();
  }

  /**
   * Called when calendar is changed via CalendarSelectorPanel.
   */
  public void onCalendarChanged() {
    refreshDisplay();
  }

  /**
   * Called when Previous button is clicked in NavigationPanel.
   */
  public void onNavigatePrevious() {
    switch (currentViewMode) {
      case MONTH:
        currentDate = currentDate.minusMonths(1);
        break;
      case WEEK:
        currentDate = currentDate.minusWeeks(1);
        break;
      case DAY:
        currentDate = currentDate.minusDays(1);
        break;
      default:
        break;
    }
    refreshDisplay();
  }

  /**
   * Called when Next button is clicked in NavigationPanel.
   */
  public void onNavigateNext() {
    switch (currentViewMode) {
      case MONTH:
        currentDate = currentDate.plusMonths(1);
        break;
      case WEEK:
        currentDate = currentDate.plusWeeks(1);
        break;
      case DAY:
        currentDate = currentDate.plusDays(1);
        break;
      default:
        break;
    }
    refreshDisplay();
  }

  /**
   * Called when Today button is clicked in NavigationPanel.
   */
  public void onNavigateToday() {
    currentDate = LocalDate.now();
    refreshDisplay();
  }

  /**
   * Called when a day is selected in MonthViewPanel.
   *
   * @param date the selected date
   */
  public void onDaySelected(LocalDate date) {
    currentDate = date;
    eventListPanel.refresh(currentDate);
  }


  /**
   * Refreshes all UI components with current state.
   * Can be called by controller after model changes.
   */
  @Override
  public void refreshDisplay() {
    if (features == null) {
      return;
    }

    calendarSelectorPanel.refresh();
    viewSwitcherPanel.setSelectedMode(currentViewMode);
    eventListPanel.refresh(currentDate);
    navigationPanel.updateDateRangeLabel(getDateRangeText());

    CalendarViewPanel currentPanel = getCurrentViewPanel();
    currentPanel.setFocusDate(currentDate);
    currentPanel.refresh();
  }

  /**
   * Gets the current view panel based on view mode.
   *
   * @return the active view panel
   */
  private CalendarViewPanel getCurrentViewPanel() {
    switch (currentViewMode) {
      case MONTH:
        return monthViewPanel;
      case WEEK:
        return weekViewPanel;
      case DAY:
        return dayViewPanel;
      default:
        return monthViewPanel;
    }
  }

  /**
   * Gets formatted date range text based on current view mode.
   *
   * @return formatted date range string
   */
  private String getDateRangeText() {
    DateTimeFormatter formatter;

    switch (currentViewMode) {
      case MONTH:
        formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
        return YearMonth.from(currentDate).format(formatter);

      case WEEK:
        LocalDate weekStart = currentDate.with(
            java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        LocalDate weekEnd = weekStart.plusDays(6);
        formatter = DateTimeFormatter.ofPattern("MMM d");
        return weekStart.format(formatter) + " - " + weekEnd.format(formatter)
            + ", " + weekStart.getYear();

      case DAY:
        formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");
        return currentDate.format(formatter);

      default:
        return "";
    }
  }

  /**
   * Gets the current date being displayed.
   * Used by child components to know what date context they're in.
   *
   * @return the current focus date
   */
  public LocalDate getCurrentDate() {
    return currentDate;
  }

  /**
   * Gets the current view mode.
   * Used by child components to adapt their display.
   *
   * @return the current view mode
   */
  public ViewMode getCurrentViewMode() {
    return currentViewMode;
  }

  /**
   * Clears the event list panel.
   * Called after create/edit operations to provide a clean slate.
   */
  public void clearEventList() {
    eventListPanel.clear();
  }

  /**
   * Resets the focus to this view component.
   * Ensures keyboard events flow to the correct component.
   * Required by ICalendarGuiView interface.
   */
  @Override
  public void resetFocus() {
    this.setFocusable(true);
    this.requestFocus();
  }
}
