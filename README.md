# Travel Planning and Booking System - Team 118

SW301 - Object-Oriented Analysis and Design, Phase 2 (Java).

## Team

- Shehab Osama Magdy - 202402196: Java Swing UI, integration, documentation.
- Maya Sameh Aboamer - 202401080: Account and destination services.
- Yaseen Mohammed Bilal - 202400463: Trip and activity services (merged).
- Abdelrhman Khaled - 202400161: Hotel and booking services.

## Run on Windows (JDK 21)

From the VS Code PowerShell terminal in the repository root:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
.\scripts\compile.ps1
.\scripts\test.ps1
.\scripts\run.ps1
```

NOMAD launches on a login-first screen, followed by an Overview, Destinations, My Trips, My Bookings and role-specific Admin workspace. Local demo credentials: traveler `demo@nomad.app` / `Demo123!` and admin `admin@nomad.app` / `Admin123!` (classroom demo only, not production authentication). No real payment processing.

## Repository structure

- `src/main/java/com/team118/travel/ui/MainWindow.java`: styled Java Swing interface (Shehab).
- `src/main/java/com/team118/travel/service/`: core business rules, owned by teammates.
- `src/main/java/com/team118/travel/model/`: shared data objects.
- `src/test/`: smoke tests.
- `docs/phase-2/uml/`: class, sequence and state diagrams.
- `docs/phase-2/README.md`: documentation index and diagram owners.

## Git contribution rules

Use a personal branch, change your owned files, run compile/test, then open a Pull Request to `main`. Shared service/model changes require team agreement. Update class diagrams when public methods change.
