package model;

/**
 * This represents the event status property.
 */
public enum EventStatus {
  PUBLIC("public"),
  PRIVATE("private");

  private final String statusName;

  EventStatus(String statusName) {
    this.statusName = statusName;
  }

  public String getStatusName() {
    return statusName;
  }

  /**
   * This static helper method returns the enum value of status.
   *
   * @param statusName The status of event.
   * @return The eventStatus enum.
   */
  public static EventStatus fromString(String statusName) {
    EventStatus result = null;
    for (EventStatus status : EventStatus.values()) {
      if (status.statusName.equalsIgnoreCase(statusName)) {
        result = status;
        break;
      }
    }
    return result;
  }
}
