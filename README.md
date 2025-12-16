# Calendar Application - User Guide

## Table of Contents
1. [Running the Application](#running-the-application)
2. [GUI Mode - Feature Guide](#gui-mode---feature-guide)
3. [Text Mode Commands](#text-mode-commands)
4. [Examples](#examples)

---

## Running the Application


### Mode 1: GUI Mode (Default)
**Launch the graphical user interface:**

```bash
# From project root
java -jar build/libs/calendar-1.0.jar
```


---

### Mode 2: Interactive Text Mode
**Launch interactive text-based mode:**

```bash
java -jar build/libs/calendar-1.0.jar --mode interactive
```

This opens a command-line interface where you can type commands one at a time. Type `exit` to quit.

**Example Session:**
```
> create calendar "Work" "America/New_York"
Calendar 'Work' created successfully.
> use calendar "Work"
Now using calendar: Work (America/New_York)
> create event "Team Meeting" from 2025-12-01T14:00 to 2025-12-01T15:00
Event created successfully.
> exit
```

---

### Mode 3: Headless (Script) Mode
**Execute a script file containing commands:**

```bash
java -jar build/libs/calendar-1.0.jar --mode headless res/commands.txt
```

The program will:
1. Read all commands from the specified file
2. Execute them sequentially
3. Display results/errors for each command
4. Exit automatically when finished

**Example script file (`commands.txt`):**
```
create calendar "Personal" "America/Los_Angeles"
use calendar "Personal"
create event "Dentist Appointment" from 2025-12-15T10:00 to 2025-12-15T11:00
print events on 2025-12-15
export to csv "my_calendar.csv"
```

---

## GUI Mode - Feature Guide

### 1. Creating a New Calendar
**Purpose:** Create additional calendars for different purposes (Work, Personal, etc.) with specific timezones.

**Steps:**
1. Click the **"New Calendar"** button in the top-left section
2. Enter a **calendar name** (e.g., "Work", "Personal", "Family")
3. Select a **timezone** from the dropdown list (e.g., "America/New_York", "Europe/London")
4. Click **"Create"**

**Result:** The new calendar appears in the calendar selector dropdown.

---

### 2. Switching Between Calendars
**Purpose:** Change which calendar you're viewing and editing.

**Steps:**
1. Locate the **calendar dropdown** in the top-left corner
2. Click the dropdown to see all available calendars
3. Select the calendar you want to use

**Result:** The view updates to show events from the selected calendar. All operations (create, edit) now apply to this calendar.

---

### 3. Navigating the Calendar

#### Changing Months/Weeks/Days
**Steps:**
1. Use the **"Previous"** and **"Next"** buttons at the bottom of the window
2. Or use the **"Today"** button to jump to the current date

**Result:** The calendar view shifts to show the requested time period.

#### Switching View Modes
**Options:** Month View, Week View, Day View

**Steps:**
1. Locate the **view switcher** buttons in the top-center area
2. Click **"Month"**, **"Week"**, or **"Day"**

**Views:**
- **Month View:** Shows all days of the current month in a grid
- **Week View:** Shows 7 days with hourly time slots
- **Day View:** Shows a single day with detailed hourly breakdown

---

### 4. Creating a Single Event

#### Creating a Timed Event
**Steps:**
1. Select a **date** by clicking on a day in the calendar view
2. Click the **"Create Event"** button
3. In the dialog that appears:
    - Enter **event subject/title** (e.g., "Team Meeting")
    - Enter **start time** (e.g., 14:00)
    - Enter **end time** (e.g., 15:00)
    - *(Optional)* Add description, location, or status (defaults to "PUBLIC")
4. Click **"Create"**

**Result:** The event appears on the selected date at the specified time.

#### Creating an All-Day Event
**Steps:**
1. Select a **date** by clicking on a day
2. Click **"Create Event"**
3. In the dialog:
    - Enter **event subject**
    - Check the **"All Day"** checkbox
4. Click **"Create"**

**Result:** The event appears as an all-day event (8:00 AM - 5:00 PM) on the selected date.

---

### 5. Creating Recurring Events

**Purpose:** Create events that repeat on specific days of the week.

**Steps:**
1. Click on a date and select **"Create Event"**
2. In the dialog:
    - Enter **event subject** (e.g., "Weekly Standup")
    - Enter **start and end times**
    - Check the **"Recurring"** checkbox
3. **Configure recurrence:**
    - Select **days of the week** (e.g., Monday, Wednesday, Friday)
    - Choose recurrence end condition:
        - **"Repeat N times":** Enter number of occurrences (e.g., 10)
        - **"Until date":** Select an end date
4. Click **"Create"**

**Result:** Multiple event instances are created on the selected weekdays.

**Example:** "Standup" on Mon/Wed/Fri for 10 times creates 10 meetings across ~3-4 weeks.

---

### 6. Viewing Events on a Specific Date

**Method 1: Click on a Day**
- Click any day in Month View
- The **event list panel** (right side) shows all events for that day

**Method 2: Select in Week/Day View**
- Events are displayed directly in the time grid
- Hover over an event to see full details

**Event List Panel Shows:**
- Event subject
- Start and end times
- Whether it's part of a recurring series
- Description, location, status (if set)

---

### 7. Editing Events

#### Editing a Single Event Instance
**Steps:**
1. Click on a day to view its events
2. In the **event list panel**, click on the event you want to edit
3. Click the **"Edit Event"** button
4. In the dialog:
    - Select **"Edit this event only"**
    - Modify any field (subject, time, description, location, status)
5. Click **"Save"**

**Result:** Only the selected event instance is modified.

#### Editing Future Events in a Series
**Purpose:** Change an event and all future occurrences (but not past ones).

**Steps:**
1. Select an event that's part of a recurring series
2. Click **"Edit Event"**
3. In the dialog:
    - Select **"Edit this and future events"**
    - Make your changes
4. Click **"Save"**

**Result:** The selected event and all future instances in the series are updated.

**Example:** Change "Standup" from 9:00 AM to 10:00 AM starting next Monday (past meetings stay at 9:00 AM).

#### Editing an Entire Series
**Purpose:** Apply changes to all instances of a recurring event.

**Steps:**
1. Select any event in the series
2. Click **"Edit Event"**
3. Select **"Edit entire series"**
4. Make your changes
5. Click **"Save"**

**Result:** All events in the series (past and future) are updated.

---

### 8. Viewing Event Details

**Steps:**
1. Click on an event in the event list or calendar grid
2. Click the **"View Details"** button (or double-click the event)

**Details Shown:**
- Subject
- Start date and time
- End date and time
- Description
- Location
- Status (Busy, Available, Tentative)
- Whether it's an all-day event
- Whether it's part of a recurring series

---

### 10. Exporting Calendar Data

**Note:** Export is currently available via text mode commands (see Text Mode Commands section below).

**To export from GUI:**
1. Switch to **interactive mode**
2. Use the `export to csv`, `export to ics` or `export to ical` commands

---

## Text Mode Commands

### Calendar Management

```bash
# Create a new calendar
create calendar --name "<name>" --timezone "<timezone>"
Example: create calendar --name "Work" --timezone "America/New_York"

# Use/switch to a calendar
use calendar --name "<name>"
Example: use calendar "Work"

# Edit calendar properties
edit calendar --name "<calendarName>" --property <propertyName> "<newValue>"
Example: edit calendar --name WorkCalendar --property name WorkCal_2025

# Show all calendars
show calendars
```

### Event Creation

```bash
# Create a single event
create event "<subject>" from <start_datetime> to <end_datetime>
Example: create event "Meeting" from 2025-12-01T14:00 to 2025-12-01T15:00

# Create an all-day event
create event "<subject>" on <date>
Example: create event "Conference" on 2025-12-15

# Create recurring event (by count)
create event "<subject>" from <start> to <end> repeats <days> for <N> times
Example: create event "Standup" from 2025-12-01T09:00 to 2025-12-01T09:30 repeats MWF for 10 times

# Create recurring event (until date)
create event "<subject>" from <start> to <end> repeats <days> until <date>
Example: create event "Training" from 2025-12-01T14:00 to 2025-12-01T15:00 repeats TR until 2025-12-31

# Create all-day recurring event
create event "<subject>" on <date> repeats <days> for <N> times
Example: create event "Holiday" on 2025-12-25 repeats U for 4 times
```

**Day Codes:**
- M = Monday, T = Tuesday, W = Wednesday, R = Thursday
- F = Friday, S = Saturday, U = Sunday

### Event Editing

```bash
# Edit a single event
edit event "<subject>" <start> <property> "<new_value>"
Example: edit event "Meeting" 2025-12-01T14:00 subject "Team Meeting"

# Edit future events in a series
edit events "<subject>" <start> <property> "<new_value>"
Example: edit events "Standup" 2025-12-01T09:00 start "10:00"

# Edit entire series
edit series "<subject>" <start> <property> "<new_value>"
Example: edit series "Training" 2025-12-01T14:00 location "Room 302"
```

**Editable Properties:**
- `subject` - Event title
- `start` - Start time (format: YYYY-MM-DDTHH:MM)
- `end` - End time (format: YYYY-MM-DDTHH:MM)
- `description` - Event description
- `location` - Event location
- `status` - PUBLIC or PRIVATE

### Event Queries

```bash
# View events on a specific date
print events on <date>
Example: print events on 2025-12-01

# View events in a date range
print events from <start> to <end>
Example: print events from 2025-12-01T00:00 to 2025-12-31T23:59

# Check if busy at a specific time
show status on <datetime>
Example: show status on 2025-12-01T14:30
```

### Exporting

```bash
# Export to CSV
export cal "<filename>.csv"
Example: export cal "calendar.csv"

# Export to iCal format
export cal "<filename>.ical"
Example: export cal "calendar.ical"
#or
export cal "<filename>.ics"
Example: export cal "calendar.ics"
```

### System Commands

```bash
# Exit the program
exit
```

---

## Examples

### Example 1: Personal Calendar Setup

**Goal:** Create a personal calendar and add a doctor's appointment.

**GUI Steps:**
1. Launch GUI: `java -jar build/libs/calendar-1.0.jar`
2. Click **"New Calendar"**
3. Name: "Personal", Timezone: "America/Los_Angeles"
4. Click **"Create"**
5. Select "Personal" from the calendar dropdown
6. Navigate to December 15, 2025
7. Click **"Create Event"**
8. Subject: "Doctor Appointment", Time: 10:00 - 11:00
9. Location: "Main St Clinic"
10. Click **"Create"**

---

### Example 2: Work Calendar with Recurring Meeting

**Goal:** Set up weekly team meetings every Monday and Wednesday for 2 months.

**GUI Steps:**
1. Create calendar: "Work", timezone: "America/New_York"
2. Switch to "Work" calendar
3. Navigate to December 1, 2025 (a Monday)
4. Click **"Create Event"**
5. Subject: "Team Sync"
6. Time: 14:00 - 15:00
7. Check **"Recurring"**
8. Select days: Monday, Wednesday
9. Choose "Until date": 2026-01-31
10. Click **"Create"**

---

### Example 3: Editing a Recurring Event Series

**Goal:** Change the location of all future standups (but keep past ones unchanged).

**GUI Steps:**
1. Navigate to a future standup meeting
2. Click on the event in the event list
3. Click **"Edit Event"**
4. Select **"Edit this and future events"**
5. Change Location to "Conference Room B"
6. Click **"Save"**

---

### Example 5: Checking Multiple Calendars

**Goal:** View events from both work and personal calendars on the same day.

**Steps:**
1. Switch to "Work" calendar via dropdown
2. Navigate to December 10, 2025
3. Note events in the event list
4. Switch to "Personal" calendar via dropdown
5. Same date - note different events
6. (Currently, viewing merged events requires viewing each calendar separately)

---

## Tips and Best Practices

### Naming Conventions
- **Calendar names:** Keep them short and descriptive (e.g., "Work", "Personal", "Family")
- **Event subjects:** Use clear, searchable titles (e.g., "Team Meeting - Q4 Planning" instead of just "Meeting")

### Timezone Management
- Create separate calendars for different timezones if you work across regions
- Event times are always displayed in the calendar's timezone
- System default timezone is used for the "Default" calendar

### Recurring Events
- Use recurring events for regular meetings to save time
- Edit "this and future events" when schedules change mid-series
- Edit "entire series" only when changing something fundamental (like the meeting title)

### Performance
- The application handles thousands of events efficiently
- Large recurring series (100+ instances) are fully supported

### Error Prevention
- Events with overlapping times are allowed (you can be double-booked)
- Duplicate events (same subject, start, and end time) are prevented
- Invalid date/time formats will show clear error messages

---

## Troubleshooting
### Calendar Not Switching
**Cause:** May need to refresh view after switching.

**Solution:**
- Click on a different date to refresh
- Or navigate to next/previous month and back
