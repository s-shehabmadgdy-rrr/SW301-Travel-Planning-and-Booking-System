# Phase 2 — Design to Java code mapping (Team 118)

This document maps the final code to the UML and Phase 1 functionality. It was reviewed against the Java source supplied after the team merge.

| Requirement / behavior | Model class(es) | Service method(s) | User interface |
| --- | --- | --- | --- |
| Register / log in | `Traveler` | `AccountService.register`, `login` | `MainWindow.buildAuthScreen()` and registration form |
| Browse/search destinations | `Destination` | `DestinationService.getAll`, `search`, `find` | `destinationsPage()` |
| Create trip | `Trip` | `TripService.create` | `createTrip()` |
| Edit trip destination/dates | `Trip` | `TripService.editTrip` | `editTrip()` |
| Delete / list own trips | `Trip` | `TripService.delete`, `forTraveler`, `findOwned` | `tripsPage()` |
| Add activity | `Activity`, `Trip` | `TripService.addActivity` | `manageActivities()` |
| Edit activity | `Activity`, `Trip` | `TripService.editActivity` | `editActivity()` |
| Remove activity | `Activity`, `Trip` | `TripService.removeActivity` | `refreshActivities()` |
| Hotels and room types | `Hotel`, `Room` | `HotelService.forDestination`, `forHotel`, `room` | `showHotels()`, `showRooms()` |
| Book available room | `Booking`, `Room` | `BookingService.availableRooms`, `book`, `isAvailable` | `bookRoom()` |
| List/cancel own bookings | `Booking` | `BookingService.forTraveler`, `cancel` | `bookingsPage()` |
| Manage destination listings | `Destination` | `DestinationService.add`, `edit`, `remove` | `adminPage()` |
| Manage hotels and rooms | `Hotel`, `Room` | `HotelService.addHotel`, `editHotel`, `removeHotel`, `addRoom`, `updateRoom`, `removeRoom` | `adminPage()` |
| Persist local sample data | `Traveler`, `Trip`, `Booking`, etc. | `DataStore.load`, `save`; `DemoSeeder.seedIfNeeded` | `App.main()` and `MainWindow.save()` |

## OOAD decisions

- **Encapsulation of use cases:** Business operations are called through service objects, separate from Swing views. The shared entities are simple serializable data objects, with public fields in this introductory design.
- **Associations:** Traveler owns trips and bookings; trips contain activities; destinations contain hotel listings; hotels have rooms; bookings refer to rooms.
- **Composition:** A trip owns its activity collection, matching the class diagram.
- **State:** A booking is `CONFIRMED` or `CANCELED`. The trip state diagram represents a status calculated from its dates, not a stored `Trip.status` field.
- **UI:** The implementation is local Java Swing with no web frontend or real payment gateway. The admin account is a demo shortcut, not secure production authentication.

## Before submission

Run `scripts/compile.ps1` and `scripts/test.ps1`, then manually check login, trip/activity editing, hotel booking and cancellation, admin actions, and local persistence. Automated tests do not verify every Swing interaction.
