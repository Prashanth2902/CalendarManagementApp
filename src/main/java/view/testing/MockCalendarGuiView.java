package view.testing;

import controller.CalendarFeatures;
import java.io.IOException;
import java.util.Objects;
import view.IcalendarGuiView;

/**
 * Mock implementation of ICalendarGuiView for testing controller classes.
 * Logs all method calls to an Appendable for verification in tests.
 * Follows the same pattern as MockCalendarGuiController.
 */
public class MockCalendarGuiView implements IcalendarGuiView {

  private final Appendable log;
  private CalendarFeatures features;
  private boolean isVisible = false;
  private int refreshCount = 0;
  private boolean setVisibleCalled = false;
  private Boolean visibilityValue = null;

  /**
   * Constructor for MockCalendarGuiView.
   *
   * @param log Appendable to log method calls for verification in tests
   * @throws NullPointerException if log is null
   */
  public MockCalendarGuiView(Appendable log) {
    this.log = Objects.requireNonNull(log, "Log cannot be null");
  }

  /**
   * Connects this view to the controller via feature callbacks.
   * Logs the call and stores the features reference.
   *
   * @param features the features callback interface implemented by controller
   */
  @Override
  public void addFeatures(CalendarFeatures features) {
    try {
      log.append("addFeatures(").append(features != null ? "features" : "null").append(")");
      this.features = features;
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  /**
   * Refreshes the view display.
   * Logs the call for verification.
   */
  @Override
  public void refreshDisplay() {
    try {
      refreshCount++;
      log.append("refreshDisplay()");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  /**
   * Sets the visibility of the view.
   * Logs the call and tracks visibility state.
   *
   * @param visible true to show, false to hide
   */
  @Override
  public void setVisible(boolean visible) {
    try {
      setVisibleCalled = true;
      visibilityValue = visible;
      log.append("setVisible(").append(String.valueOf(visible)).append(")");
      this.isVisible = visible;
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }

  /**
   * Resets the focus to the view component.
   * Logs the call for verification.
   */
  @Override
  public void resetFocus() {
    try {
      log.append("resetFocus()");
    } catch (IOException e) {
      throw new IllegalStateException("Could not write to log.");
    }
  }


  /**
   * Gets the stored features reference.
   * Useful for verifying that addFeatures was called with the correct object.
   *
   * @return the features callback interface, or null if not set
   */
  public CalendarFeatures getFeatures() {
    return features;
  }

  /**
   * Checks if the view is currently visible.
   * Useful for verifying visibility state in tests.
   *
   * @return true if visible, false otherwise
   */
  public boolean isVisible() {
    return isVisible;
  }

  /**
   * Gets the number of times refreshDisplay was called.
   *
   * @return the refresh count
   */
  public int getRefreshCount() {
    return refreshCount;
  }

  /**
   * Resets the refresh count to zero.
   * Useful for testing specific operations.
   */
  public void clearRefreshCount() {
    refreshCount = 0;
  }

  /**
   * Checks if setVisible was called.
   *
   * @return true if setVisible was called, false otherwise
   */
  public boolean wasSetVisibleCalled() {
    return setVisibleCalled;
  }

  /**
   * Gets the value passed to setVisible.
   *
   * @return the visibility value, or null if setVisible was never called
   */
  public Boolean getVisibilityValue() {
    return visibilityValue;
  }
}
