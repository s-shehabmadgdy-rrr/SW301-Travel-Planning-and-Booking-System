package com.team118.travel.service;

import com.team118.travel.model.Entities.*;
import java.time.LocalDate;
import java.util.*;

// Owner: Abdelrhman. Confirmed and canceled booking states.
public class BookingService {
    private final DataStore data;
    private final HotelService hotels;
    public BookingService(DataStore data, HotelService hotels) { this.data = data; this.hotels = hotels; }
    public List<Booking> forTraveler(int travelerId) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : data.bookings) if (b.travelerId == travelerId) result.add(b);
        return result;
    }
    public boolean isAvailable(int roomId, LocalDate checkIn, LocalDate checkOut) {
        Room room = hotels.room(roomId);
        if (!room.enabled || !checkIn.isBefore(checkOut)) return false;
        for (Booking b : data.bookings) {
            if (b.roomId == roomId && b.status.equals("CONFIRMED")
                    && checkIn.isBefore(b.checkOut) && b.checkIn.isBefore(checkOut)) return false;
        }
        return true;
    }
    public Booking book(int travelerId, int roomId, LocalDate checkIn, LocalDate checkOut) {
        if (data.travelers.stream().noneMatch(t -> t.id == travelerId))
            throw new IllegalArgumentException("Please log in first.");
        if (!checkIn.isBefore(checkOut)) throw new IllegalArgumentException("Check-out must be after check-in.");
        if (!isAvailable(roomId, checkIn, checkOut))
            throw new IllegalArgumentException("Room is not available for those dates.");
        Booking b = new Booking(data.nextId(), travelerId, roomId, checkIn, checkOut);
        data.bookings.add(b); return b;
    }
    public void cancel(int bookingId, int travelerId) {
        for (Booking b : data.bookings) if (b.id == bookingId && b.travelerId == travelerId) {
            if (!b.status.equals("CONFIRMED")) throw new IllegalArgumentException("Booking is already canceled.");
            b.status = "CANCELED"; return;
        }
        throw new IllegalArgumentException("Booking not found in your account.");
    }
}
