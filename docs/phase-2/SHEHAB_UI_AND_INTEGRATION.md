# Phase 2 - Shehab's UI and Integration

**Course:** SW301 | **Team:** 118 | **Owner:** Shehab Osama Magdy (202402196)

## Implemented in the UI

- Java Swing application with five tabs: Account, Destinations, My Trips, My Bookings, Admin.
- User registration and login with password field; logout and session indicator.
- Searchable destinations table and hotel/room detail view.
- Create, edit dates, and delete trips. View, add, edit, and remove planned activities.
- Booking flow: choose destination > hotel > dates > available room, see estimated price, confirm.
- Booking table shows owned bookings and permits cancellation.
- Admin demo mode supports destination/hotel/room management and room price/listing changes.
- Simple error messages, confirmation prompts, and local save after successful actions.
- Removed dependence on manual numeric ID typing for ordinary UI workflows.
- Added safe display of historical canceled bookings whose room listing was removed.

## Design-to-code mapping

| Requirement or design element | Java implementation | UI entry point |
|---|---|---|
| Account registration and login | `AccountService`, `Traveler` | `accountPage()` |
| Browse/search destinations | `DestinationService`, `Destination` | `destinationPage()` |
| Show hotels and rooms | `HotelService`, `Hotel`, `Room` | Destination detail action |
| Create, edit, delete trips | `TripService`, `Trip` | `tripPage()` |
| Add/remove trip activities | `TripService`, `Activity` | Trip activity actions |
| Edit activity display values | `Trip` and `Activity` | Edit activity action (see note below) |
| Room availability and booking | `BookingService`, `Booking`, `Room` | `bookingPage()` |
| Cancel booking | `BookingService.cancel()` | Booking cancel action |
| Admin destination management | `DestinationService` | `adminPage()` |
| Admin hotel and room management | `HotelService` | `adminPage()` |
| Persistent local data | `DataStore.save()/load()` | `App` and UI `perform()` |

**Yaseen integration note:** This UI uses the existing `TripService` method signatures from the merged `main` snapshot. If Yaseen adds new operations or changes signatures, the new branch should be merged into `main` first, then compile/test the UI against the merged service. The UI's activity edit action currently validates ownership through `TripService.findOwned()` and edits public `Activity` fields because the provided TripService has no `editActivity()` method. Once Yaseen provides it, this one action can delegate to the service for a cleaner design.

## UI scope

This is a **basic-to-moderate functional desktop GUI** built entirely in Java Swing. It uses tables, tab navigation, forms, validation feedback, confirmations, and no external web service. It is suitable for demonstrating the Phase 1 core features; it is not a production system. Admin demo authentication is only a local demonstration PIN (`SW301_ADMIN_PIN`; starter fallback `1180`) and is **not secure deployment authentication**.

## Run and test

In a PowerShell terminal opened in the Git repository:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
.\scripts\compile.ps1
.\scripts\test.ps1
.\scripts\run.ps1
```

For a fresh demo, back up `data/travel.ser` and then remove it; the application will seed example destinations on its next launch. Do not commit personal data files.

## Demonstration checklist

1. Register a traveler, log out, and log back in.
2. Search Alexandria and view its hotel rooms.
3. Create a trip, add and edit an activity, then check your trip list.
4. Reserve an available room and view the confirmed booking.
5. Try booking the same room for overlapping dates with another traveler; it must be rejected.
6. Cancel a booking, then verify the room can be booked again.
7. Enter admin demo mode, add a destination/hotel/room, then leave admin mode.
8. Close and reopen the application to confirm data persistence.

## Git workflow

The folder downloaded using GitHub's **Download ZIP** is **not a Git clone** and does not contain the `.git` directory. To push safely, clone the actual repository and copy only your assigned files into it, on `shehab-ui-integration`.
