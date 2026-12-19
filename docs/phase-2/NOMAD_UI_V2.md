# NOMAD — Team 118 | Phase 2 UI upgrade

This is a **Java Swing desktop application** for SW301. No browser, CSS, Tailwind, JavaScript, server or external dependencies are needed. The UI talks to the existing team service classes.

## What has changed

- **Login-first entry:** the traveler/admin must sign in to reach the main workspace.
- Split-screen login screen with registration, error feedback and demo sign-in shortcuts.
- Traveler and administrator have **separate navigation and privileges in the desktop UI**.
- Traveler dashboard with feature cards, featured destinations and personalized totals.
- Destination cards, search, hotel/room details and booking flow.
- Trip and activity management using the existing TripService.
- Booking overview with status, pricing and cancellation.
- Administrator console for destinations, hotels and rooms.
- New styled forms, confirmations, and alerts; no standard `JOptionPane` input popups.
- Adds sample Egypt destinations, hotels, rooms, two trips, three activities, and one booking for the demo user.
- Existing `data/travel.ser` is **not deleted or reset**. Demo content is appended only when missing.

## Demo login credentials (coursework demonstration only)

| Role | Email | Password |
| --- | --- | --- |
| Traveler | `demo@nomad.app` | `Demo123!` |
| Admin | `admin@nomad.app` | `Admin123!` |

The **Admin password is intentionally hard-coded for a local classroom demonstration**, not a secure authentication system. Do not use this approach for a deployed application. Real admin accounts would require a persisted admin role, secure password storage and server-side authorization.

The original `AccountService` has not been modified. The demo traveler goes through its normal registration and login methods. Only the admin demo is handled inside the UI. The application does **not** process real payments.

## Run

From the repository root in Windows PowerShell:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
.\scripts\compile.ps1
.\scripts\test.ps1
.\scripts\run.ps1
```

You can also run the new sample-data test:

```powershell
java -cp build/classes com.team118.travel.DemoSeedSmokeTest
```

The tester is compiled by `scripts/test.ps1`, which includes all `src/test/java` files.

## Safe installation in your Git branch

The small ZIP contains only:

- `src/main/java/com/team118/travel/ui/MainWindow.java`
- `src/main/java/com/team118/travel/App.java`
- `src/main/java/com/team118/travel/service/DemoSeeder.java` (NEW class)
- `src/test/java/com/team118/travel/DemoSeedSmokeTest.java` (NEW test)
- `docs/phase-2/NOMAD_UI_V2.md`

Your teammates' `AccountService.java`, `DestinationService.java`, `TripService.java`, `HotelService.java`, `BookingService.java`, `DataStore.java` and `Entities.java` are **not replaced by the small ZIP**.

## Important testing notes

- Existing automated service tests still pass on the supplied snapshot.
- The auth screen and dashboard were launched and visually captured on a virtual display.
- UI buttons, booking flows and all dialogs should also be manually clicked on the Windows workstation before the final merge.
- Later TripService API changes made by Yaseen may require an adjustment to this UI.
