# Calendar Application

## Design Changes from Previous Iteration

### 1. **Added GUI Layer with MVC Separation**
- **Change:** Created complete graphical user interface with proper MVC separation
    - New package: `view/` with `CalendarGuiView`, view panels, and Swing components
    - New package: `view/swing/` for dialog boxes and UI panels
- **Justification:** Required by assignment specifications. Maintains clean separation between view concerns (Swing UI) and application logic. Allows for independent testing of view logic.

### 2. **Features Callback Pattern**
- **Change:** Added `CalendarFeatures` interface to define controller-view communication contract
- **Justification:** Implements the Features pattern from course material. Decouples view from controller implementation details. Allows view to call controller methods without tight coupling. Makes testing easier with mock controllers.

### 3. **GUI-Specific Controller**
- **Change:** Added `CalendarGuiControllerImpl` as separate controller for GUI mode
- **Justification:** Separates concerns between text-based and GUI controllers. GUI controller doesn't need `InputStream` processing and instead responds to feature callbacks. Keeps `CalendarControllerImpl` unchanged for backward compatibility.

### 4. **ViewModel Layer Introduction**
- **Change:** Created ViewModel layer with `EventViewModel` interface and `EventViewModelImpl`
- **Justification:** Prevents model leakage to the view layer. View receives only display data, not full model objects with business logic. Adheres to MVC principle of view-model separation. Makes it impossible for view to accidentally mutate model state.

### 5. **View Interface Hierarchy**
- **Change:** Created `IcalendarGuiView` interface separate from text-based `CalendarView`
- **Justification:** GUI views and text views have fundamentally different contracts. GUI views use feature callbacks and refresh mechanisms, while text views use message rendering. Keeping them separate follows Interface Segregation Principle.

### 6. **Mock Classes for GUI Testing**
- **Change:** Added `MockCalendarGuiController` and `MockCalendarGuiView` in testing packages
- **Justification:** Enables unit testing of GUI logic without rendering actual Swing components. Allows verification of controller-view interactions. Mock classes track method calls for assertions.

---

## Features Status

### ✅ **Fully Working Features**

1. **Create a new calendar for a particular timezone** - ✅ Working
    - GUI: "New Calendar" button opens dialog with name and timezone selection
    - Validates unique calendar names

2. **Select a calendar and create/edit/view events** - ✅ Working
    - Calendar dropdown allows switching between calendars
    - All operations apply to the selected calendar

3. **Visual indication of active calendar** - ✅ Working
    - Calendar name displayed in dropdown selector
    - Current calendar name shown prominently in UI

4. **Default calendar in system timezone** - ✅ Working
    - Default calendar created automatically on startup
    - Uses `ZoneId.systemDefault()` for timezone

5. **Select a day and view all events** - ✅ Working
    - Click any day in month view to select it
    - Event list panel (right side) displays all events for selected date
    - Events shown in calendar's timezone

6. **Create single events on selected day** - ✅ Working
    - "Create Event" button opens dialog
    - User enters subject, start/end times
    - Supports optional description, location, status

7. **Create all-day events** - ✅ Working
    - "All Day" checkbox in create event dialog
    - Sets event to 8:00 AM - 5:00 PM automatically

8. **Create recurring events** - ✅ Working
    - "Recurring" checkbox enables recurrence options
    - User selects weekdays (M, T, W, R, F, S, U)
    - Two termination options:
        - "Repeat N times" - specify number of occurrences
        - "Until date" - specify end date

9. **Edit single event** - ✅ Working
    - Select event from list, click "Edit Event"
    - "Edit this event only" option modifies single instance
    - Can edit all properties (subject, times, description, location, status)

10. **Edit future events in series** - ✅ Working
    - "Edit this and future events" option
    - Modifies selected event and all future occurrences
    - Implements series splitting for time changes

11. **Edit entire series** - ✅ Working
    - "Edit entire series" option
    - Modifies all events in the recurring series
    - Properly maintains series relationship

12. **Month View navigation** - ✅ Working
    - Previous/Next buttons navigate months
    - "Today" button returns to current month
    - Month grid shows all days with event indicators

13. **Week View** - ✅ Working (Extra Feature)
    - Shows 7 days with hourly time slots
    - Events displayed at correct time positions
    - Handles overlapping events

14. **Day View** - ✅ Working (Extra Feature)
    - Detailed single-day view with hour-by-hour breakdown
    - Full event details visible
    - Easier to see timing conflicts

15. **Text Mode (Interactive and Headless)** - ✅ Working
    - All previous iteration functionality preserved
    - Command parser handles all text commands
    - Script execution works correctly

16. **Export to CSV** - ✅ Working
    - Available via text commands
    - Google Calendar compatible format

17. **Export to iCal** - ✅ Working
    - Available via text commands
    - Standard .ics or .ical format

18. **Event Search** - ✅ Working
    - User can search for an event by typing the subject.
    - `CalendarFeatures` interface includes `searchEvents()` method
    - Backend implementation exists in controller

---

## Known Limitations (By Design)

1. **View Testing Coverage:** View classes have low test coverage because:
    - GUI rendering is not unit tested (per assignment guidelines)
    - View logic is tested separately where applicable

---