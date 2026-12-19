package com.team118.travel.service;

import com.team118.travel.model.Entities.*;
import java.util.*;

public class HotelService {
    private final DataStore data;
    public HotelService(DataStore data) { this.data = data; }

    public List<Hotel> forDestination(int destinationId) {
        List<Hotel> result = new ArrayList<>();
        for (Hotel h : data.hotels) if (h.destinationId == destinationId) result.add(h);
        return result;
    }

    public Hotel hotel(int id) {
        for (Hotel h : data.hotels) if (h.id == id) return h;
        throw new IllegalArgumentException("Hotel not found.");
    }

    public List<Room> forHotel(int hotelId) {
        hotel(hotelId);
        List<Room> result = new ArrayList<>();
        for (Room r : data.rooms) if (r.hotelId == hotelId) result.add(r);
        return result;
    }

    public List<Room> availableRooms(int hotelId) {
        hotel(hotelId);
        List<Room> result = new ArrayList<>();
        for (Room r : data.rooms) if (r.hotelId == hotelId && r.enabled) result.add(r);
        return result;
    }

    public Room room(int id) {
        for (Room r : data.rooms) if (r.id == id) return r;
        throw new IllegalArgumentException("Room not found.");
    }

    public Hotel addHotel(int destinationId, String name, String location) {
        if (data.destinations.stream().noneMatch(d -> d.id == destinationId))
            throw new IllegalArgumentException("Destination not found.");
        String cleanName = requireText(name, "Hotel name is required.");
        String cleanLocation = location == null ? "" : location.trim();
        if (cleanLocation.isEmpty()) throw new IllegalArgumentException("Hotel location is required.");
        Hotel hotel = new Hotel(data.nextId(), destinationId, cleanName, cleanLocation);
        data.hotels.add(hotel);
        return hotel;
    }

    public void editHotel(int hotelId, String name, String location) {
        Hotel h = hotel(hotelId);
        String cleanName = requireText(name, "Hotel name is required.");
        String cleanLocation = location == null ? "" : location.trim();
        if (cleanLocation.isEmpty()) throw new IllegalArgumentException("Hotel location is required.");
        h.name = cleanName;
        h.location = cleanLocation;
    }

    public void removeHotel(int hotelId) {
        hotel(hotelId);
        for (Room r : data.rooms) if (r.hotelId == hotelId) {
            ensureNoConfirmedBookings(r.id, "Cancel active room bookings for this hotel first.");
        }
        data.rooms.removeIf(r -> r.hotelId == hotelId);
        data.hotels.removeIf(h -> h.id == hotelId);
    }

    public Room addRoom(int hotelId, String type, double price) {
        hotel(hotelId);
        String cleanType = requireText(type, "Room type is required.");
        validatePrice(price);
        Room room = new Room(data.nextId(), hotelId, cleanType, price, true);
        data.rooms.add(room);
        return room;
    }

    public void updateRoom(int roomId, double price, boolean enabled) {
        validatePrice(price);
        Room r = room(roomId);
        if (!enabled) ensureNoConfirmedBookings(roomId, "Cancel active room bookings before disabling this room.");
        r.pricePerNight = price;
        r.enabled = enabled;
    }

    public void removeRoom(int roomId) {
        room(roomId);
        ensureNoConfirmedBookings(roomId, "Cancel active room bookings first.");
        data.rooms.removeIf(r -> r.id == roomId);
    }

    private void ensureNoConfirmedBookings(int roomId, String message) {
        for (Booking b : data.bookings) {
            if (b.roomId == roomId && "CONFIRMED".equals(b.status))
                throw new IllegalArgumentException(message);
        }
    }

    private void validatePrice(double price) {
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
        if (Double.isNaN(price) || Double.isInfinite(price))
            throw new IllegalArgumentException("Enter a valid room price.");
    }

    private String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
