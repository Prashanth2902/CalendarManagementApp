package model;

/**
 * This enum stores the various properties that can be held in an event.
 */
public enum EventProperty {
  SUBJECT("subject"),
  START_DATE_TIME("start"),
  END_DATE_TIME("end"),
  DESCRIPTION("description"),
  LOCATION("location"),
  STATUS("status");

  private final String eventPropertyName;

  EventProperty(String eventPropertyName) {
    this.eventPropertyName = eventPropertyName;
  }

  /**
   * This static method returns the event property enum from the string.
   *
   * @param propertyName The string value of the property enum
   * @return The eventProperty enum.
   */
  public static EventProperty fromString(String propertyName) {
    EventProperty eventProperty = null;
    for (EventProperty prop : EventProperty.values()) {
      if (prop.eventPropertyName.equalsIgnoreCase(propertyName)) {
        eventProperty = prop;
        break;
      }
    }
    return eventProperty;
  }
}