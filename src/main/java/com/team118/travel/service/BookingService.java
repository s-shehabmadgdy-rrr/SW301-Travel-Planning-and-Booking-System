package com.team118.travel.service;

import com.team118.travel.model.Entities.*;
import java.time.LocalDate;
import java.util.*;

public class BookingService {
    private final DataStore data;
    private final HotelService hotels;

    public BookingService(DataStore data, HotelService hotels) {
        this.data = data;
        this.hotels = hotels;
    }

    public List<Booking> forTraveler(int travelerId) {
        requireTraveler(travelerId);
        List<Booking> result = new ArrayList<>();
        for (Booking b : data.bookings) if (b.travelerId == travelerId) result.add(b);
        return result;
    }

    public Booking findOwned(int bookingId, int travelerId) {
        requireTraveler(travelerId);
        for (Booking b : data.bookings) {
            if (b.id == bookingId) {
                if (b.travelerId != travelerId)
                    throw new IllegalArgumentException("You can only access your own bookings.");
                return b;
            }
        }
        throw new IllegalArgumentException("Booking not found in your account.");
    }

    public boolean isAvailable(int roomId, LocalDate checkIn, LocalDate checkOut) {
        Room room = hotels.room(roomId);
        if (!room.enabled || !validDates(checkIn, checkOut)) return false;
        return !hasOverlap(roomId, checkIn, checkOut);
    }

    public List<Room> availableRooms(int hotelId, LocalDate checkIn, LocalDate checkOut) {
        validateDates(checkIn, checkOut);
        List<Room> result = new ArrayList<>();
        for (Room room : hotels.availableRooms(hotelId)) {
            if (!hasOverlap(room.id, checkIn, checkOut)) result.add(room);
        }
        return result;
    }

    public Booking book(int travelerId, int roomId, LocalDate checkIn, LocalDate checkOut) {
        requireTraveler(travelerId);
        validateDates(checkIn, checkOut);
        Room room = hotels.room(roomId);
        if (!room.enabled) throw new IllegalArgumentException("This room is not currently available.");
        if (hasOverlap(roomId, checkIn, checkOut))
            throw new IllegalArgumentException("Room is not available for those dates.");
        Booking b = new Booking(data.nextId(), travelerId, roomId, checkIn, checkOut);
        data.bookings.add(b);
        return b;
    }

    public void cancel(int bookingId, int travelerId) {
        Booking b = findOwned(bookingId, travelerId);
        if (!"CONFIRMED".equals(b.status))
            throw new IllegalArgumentException("Booking is already canceled.");
        b.status = "CANCELED";
    }

    private boolean hasOverlap(int roomId, LocalDate checkIn, LocalDate checkOut) {
        for (Booking b : data.bookings) {
            if (b.roomId == roomId && "CONFIRMED".equals(b.status)
                    && checkIn.isBefore(b.checkOut) && b.checkIn.isBefore(checkOut)) {
                return true;
            }
        }
        return false;
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null)
            throw new IllegalArgumentException("Check-in and check-out dates are required.");
        if (!checkIn.isBefore(checkOut))
            throw new IllegalArgumentException("Check-out must be after check-in.");
    }

    private boolean validDates(LocalDate checkIn, LocalDate checkOut) {
        return checkIn != null && checkOut != null && checkIn.isBefore(checkOut);
    }

    private void requireTraveler(int travelerId) {
        if (data.travelers.stream().noneMatch(t -> t.id == travelerId))
            throw new IllegalArgumentException("Please log in first.");
    }
}
