package model;

/**
 * Enum representing the various properties that can be modified in a calendar.
 * Used for validation and type-safe property updates.
 */
public enum CalendarProperty {
  NAME("name"),
  TIMEZONE("timezone");

  private final String propertyName;

  CalendarProperty(String propertyName) {
    this.propertyName = propertyName;
  }

  /**
   * Gets the string representation of the property name.
   *
   * @return the property name as a string
   */
  public String getPropertyName() {
    return propertyName;
  }

  /**
   * Converts a string to the corresponding CalendarProperty enum.
   * Case-insensitive comparison.
   *
   * @param propertyName the string value of the property
   * @return the CalendarProperty enum, or null if not found
   */
  public static CalendarProperty fromString(String propertyName) {
    if (propertyName == null) {
      return null;
    }

    for (CalendarProperty prop : CalendarProperty.values()) {
      if (prop.propertyName.equalsIgnoreCase(propertyName)) {
        return prop;
      }
    }
    return null;
  }
}
