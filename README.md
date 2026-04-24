# Student Attendance Management System

A Java Swing desktop application for managing student attendance records. The project is built as an OOAD mini-project and demonstrates MVC architecture, GRASP principles, and common design patterns in a small but working attendance management system.

## Features

- Add students with generated student IDs.
- Search students by name or ID.
- Mark attendance for a selected date as `PRESENT` or `ABSENT`.
- View attendance records in a table.
- Calculate attendance percentage using selectable strategies.
- Export attendance reports as CSV or TXT files.
- Update the Swing UI automatically when student or attendance data changes.

## Tech Stack

- Java 17
- Maven
- Java Swing
- FlatLaf for modern UI styling
- LGoodDatePicker for date selection
- JUnit 5 for tests

## Project Structure

```text
src/
├── App.java                         # Application entry point
├── AppContext.java                  # Singleton dependency wiring
├── controller/                      # MVC controller
├── factory/                         # Student creation logic
├── model/                           # Student and attendance domain classes
├── patterns/
│   ├── factory/                     # Report exporter factories
│   └── strategy/                    # Attendance percentage strategies
├── repository/                      # Student repository abstraction
├── service/                         # Business logic and observer events
└── view/                            # Swing UI
```

## Requirements

- JDK 17 or later
- Maven 3.8 or later

Check installed versions:

```bash
java -version
mvn -version
```

## How to Run

Clone or open the project folder, then run:

```bash
mvn -q exec:java
```

The Swing application window will open with the student list, attendance table, attendance controls, calculation strategy selector, and report export options.

## How to Test

Run the unit tests with:

```bash
mvn -q test
```

The current test suite verifies the attendance calculation strategies.

## How to Use

1. Enter a student name and click **Add Student**.
2. Select a student from the list.
3. Choose a date and attendance status.
4. Click **Save Entry** to record attendance.
5. Use the calculation dropdown to switch between percentage strategies.
6. Choose CSV or TXT export and click **Export Report** to save a report.

## OOAD Concepts Used

### MVC Architecture

- **Model:** `Student`, `AttendanceRecord`, `AttendanceEntry`, `AttendanceStatus`
- **View:** `MainFrame`, `AttendanceTableModel`
- **Controller:** `AttendanceController`

### GRASP Principles

- **Controller:** `AttendanceController` handles UI requests and delegates work to the service layer.
- **Creator:** `StudentFactory` creates a `Student` along with its initial `AttendanceRecord`.
- **Information Expert:** `AttendanceRecord` owns attendance entries and calculates percentages through a strategy.
- **Low Coupling / Indirection:** `StudentRepository` separates persistence behavior from services and UI.

### Design Patterns

- **Singleton:** `AppContext` provides a single dependency wiring point.
- **Observer:** `AttendanceService` uses `PropertyChangeSupport`, and `MainFrame` listens for updates.
- **Strategy:** `AttendanceCalculatorStrategy` supports interchangeable attendance calculation methods.
- **Factory Method:** `ReportExporterFactory` creates CSV and TXT report exporters.

More details are available in [`docs/grasp-and-patterns.md`](docs/grasp-and-patterns.md).

## Main Classes

- `App.java` starts the application.
- `AppContext.java` wires repository, service, factory, strategy, and controller objects.
- `AttendanceController.java` coordinates user actions.
- `AttendanceService.java` contains business operations and event publishing.
- `MainFrame.java` builds the Swing interface.
- `InMemoryStudentRepository.java` stores students and attendance records during runtime.

## Notes

- Data is currently stored in memory, so records are reset when the application closes.
- Exported reports can be saved as `.csv` or `.txt` files.
- The project is intended for OOAD demonstration, documentation, and classroom evaluation.
