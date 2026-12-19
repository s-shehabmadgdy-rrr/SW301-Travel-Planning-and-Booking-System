# UI Design - Shehab Osama Magdy

## Screen layout

A Java-only Swing desktop interface with a navy left navigation sidebar, white top bar, teal-blue welcome banner, dashboard summary cards, striped data tables, and consistent action buttons. The six sections are Overview, Account, Destinations, My Trips, My Bookings, and Admin.

## Functional behavior

The design keeps the existing services and method calls for registration/login, destination search, trip/activity management, bookings, and administration. The main window refreshes its pages after successful operations, showing updated records. Date/number inputs remain validated by both the UI and service layer.

## Scope and constraints

No JavaFX, JavaScript, CSS framework or external Swing styling library. Uses Java 21 and built-in Swing/AWT only. No real payment gateway. The Admin page uses a demo PIN (`SW301_ADMIN_PIN`, default `1180`) and must **not** be treated as secure real-world authentication.

## Integration

Yaseen's revised TripService may introduce API changes. After his PR merges, compile, run tests, and manually exercise create/edit/delete trip and activity features. If the API changes, update `MainWindow.java` and `RefinedClassDiagram.puml` together.
