# Cancel Booking Sequence Diagram

This diagram shows the booking cancellation flow implemented in `BookingService.cancel(...)`.

```mermaid
sequenceDiagram
    autonumber
    actor Traveler
    participant UI as MainWindow (UI)
    participant BS as BookingService
    participant DS as DataStore

    Traveler->>UI: Click "Cancel booking"
    UI->>UI: Prompt for Booking ID
    Traveler->>UI: Enter bookingId

    UI->>BS: cancel(bookingId, travelerId)

    BS->>DS: Verify traveler exists
    alt Traveler not found / not logged in
        BS-->>UI: IllegalArgumentException("Please log in first.")
        UI-->>Traveler: Show error message
    else Traveler exists
        BS->>DS: Find booking by bookingId
        alt Booking ID does not exist
            BS-->>UI: IllegalArgumentException("Booking not found in your account.")
            UI-->>Traveler: Show error message
        else Booking belongs to another traveler
            BS-->>UI: IllegalArgumentException("You can only access your own bookings.")
            UI-->>Traveler: Show error message
        else Booking belongs to traveler
            alt Booking status is already CANCELED
                BS-->>UI: IllegalArgumentException("Booking is already canceled.")
                UI-->>Traveler: Show error message
            else Booking status is CONFIRMED
                BS->>DS: Set booking.status = "CANCELED"
                note right of BS: Room availability is derived from<br/>CONFIRMED bookings, so cancellation<br/>frees the room for those dates.
                BS-->>UI: Success
                UI->>UI: save() data to travel.ser
                UI-->>Traveler: Bookings list refreshed (status CANCELED)
            end
        end
    end
```
