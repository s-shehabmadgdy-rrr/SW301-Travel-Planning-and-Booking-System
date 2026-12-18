# Hotel Booking Sequence Diagram

This diagram shows the hotel room booking flow implemented in `BookingService.book(...)`.

```mermaid
sequenceDiagram
    autonumber
    actor Traveler
    participant UI as MainWindow (UI)
    participant BS as BookingService
    participant HS as HotelService
    participant DS as DataStore

    Traveler->>UI: Click "Book hotel room"
    UI->>UI: Prompt for Room ID, check-in, check-out
    Traveler->>UI: Enter roomId, checkIn, checkOut

    UI->>BS: book(travelerId, roomId, checkIn, checkOut)

    BS->>DS: Verify traveler exists
    alt Traveler not found
        BS-->>UI: IllegalArgumentException("Please log in first.")
        UI-->>Traveler: Show error message
    else Traveler exists
        BS->>BS: validateDates(checkIn, checkOut)
        alt Dates missing or invalid
            BS-->>UI: IllegalArgumentException("Check-in/check-out dates are required" / "Check-out must be after check-in.")
            UI-->>Traveler: Show error message
        else Dates valid
            BS->>HS: room(roomId)
            alt Room not found
                HS-->>BS: IllegalArgumentException("Room not found.")
                BS-->>UI: Propagate error
                UI-->>Traveler: Show error message
            else Room found
                HS-->>BS: Room
                alt Room is disabled
                    BS-->>UI: IllegalArgumentException("This room is not currently available.")
                    UI-->>Traveler: Show error message
                else Room enabled
                    BS->>DS: Check confirmed bookings for overlaps
                    note right of BS: Overlap rule:<br/>checkIn < existing.checkOut<br/>AND existing.checkIn < checkOut
                    alt Overlapping CONFIRMED booking exists
                        BS-->>UI: IllegalArgumentException("Room is not available for those dates.")
                        UI-->>Traveler: Show error message
                    else No overlap
                        BS->>DS: nextId()
                        BS->>DS: Save new Booking(status=CONFIRMED)
                        BS-->>UI: Booking (CONFIRMED)
                        UI->>UI: save() data to travel.ser
                        UI-->>Traveler: "Booking confirmed! Reference #..."
                    end
                end
            end
        end
    end
```
