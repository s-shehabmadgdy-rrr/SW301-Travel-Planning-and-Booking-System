# Booking State Diagram

This diagram shows the booking lifecycle states used by the system (`Booking.status`).

```mermaid
stateDiagram-v2
    [*] --> CONFIRMED: book() validates traveler,\n dates, room, and availability

    CONFIRMED --> CANCELED: cancel(bookingId, travelerId)\nby owning traveler
    CONFIRMED --> CONFIRMED: cancel() rejected\n(wrong traveler / not owner)

    CANCELED --> CANCELED: cancel() rejected\n("Booking is already canceled.")

    CANCELED --> [*]
```

## Notes
- **CONFIRMED**: Booking is active and blocks the room for overlapping date ranges.
- **CANCELED**: Booking is no longer active; it does not block room availability.
- Availability is calculated from `CONFIRMED` bookings (`BookingService.isAvailable` / overlap check), so canceling immediately frees the room for the same dates.
- Booking ownership is enforced: only the traveler who owns the booking can cancel it.
