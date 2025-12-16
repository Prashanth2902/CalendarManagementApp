package view;

import controller.CalendarFeatures;

/**
 * Interface for the GUI view component of the calendar application.
 * Defines the contract for GUI views that can be connected to a controller.
 * Follows the Features callback pattern where the controller provides
 * feature callbacks to the view via addFeatures().
 * This interface allows:
 * - Controller to depend on abstraction, not concrete implementation
 * - Easy creation of mock views for testing
 * - Multiple GUI implementations if needed
 * - Proper separation of concerns
 */
public interface IcalendarGuiView {

  /**
   * Connects this view to the controller via feature callbacks.
   * This is the key method that establishes the controller-view connection.
   * The view stores the features reference and distributes it to child components.
   * Called by the controller's setView() method.
   *
   * @param features the features callback interface implemented by the controller
   */
  void addFeatures(CalendarFeatures features);

  /**
   * Refreshes the entire view display with current data.
   * Called by the controller after model changes to update the UI.
   * This method should update all visible components including:
   * - Calendar selector
   * - Event lists
   * - Month/Week/Day view panels
   * - Navigation controls
   */
  void refreshDisplay();

  /**
   * Makes the view visible on screen.
   * Called by the main application after controller-view connection is established.
   *
   * @param visible true to show the view, false to hide it
   */
  void setVisible(boolean visible);

  /**
   * Resets the focus to the appropriate component.
   * Ensures keyboard events flow to the correct component.
   * Similar to resetFocus() in the reference IView interface.
   */
  void resetFocus();
}
