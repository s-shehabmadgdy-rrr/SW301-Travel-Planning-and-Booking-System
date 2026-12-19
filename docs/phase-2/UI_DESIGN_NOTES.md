# UI Design - Shehab Osama Magdy

## Screen layout

A Java-only Swing desktop interface with a navy left navigation sidebar, white top bar, teal-blue welcome banner, dashboard summary cards, striped data tables, and consistent action buttons. NOMAD uses a login-first entry, then Overview, Destinations, My Trips, My Bookings and a role-specific Admin workspace.

## Functional behavior

The design keeps the existing services and method calls for registration/login, destination search, trip/activity management, bookings, and administration. The main window refreshes its pages after successful operations, showing updated records. Date/number inputs remain validated by both the UI and service layer.

## Scope and constraints

No JavaFX, JavaScript, CSS framework or external Swing styling library. Uses Java 21 and built-in Swing/AWT only. No real payment gateway. The Admin demo account uses hard-coded local credentials (`admin@nomad.app` / `Admin123!`) and must **not** be treated as secure real-world authentication.

## Integration

Yaseen's merged `TripService` now supplies `editTrip()` and `editActivity()`. The UI uses these methods for trip updates and activity editing. The class diagram was updated accordingly.

## Final UI polish (December 2026)

Replaced the default Swing `JOptionPane` forms with branded Java Swing modal windows. Registration, login, trip dates, booking dates, activity creation/editing, and several admin forms use grouped labeled fields; selection uses a scrollable selection dialog; errors, confirmation messages and successful actions use a consistent visual design. All forms are native Java Swing, so no external CSS, JavaScript or Tailwind dependency is needed.

No team-owned service classes were edited. The project still requires an end-to-end interactive review after all teammates' branches are merged. This is a demonstration UI, not production-grade access control.
