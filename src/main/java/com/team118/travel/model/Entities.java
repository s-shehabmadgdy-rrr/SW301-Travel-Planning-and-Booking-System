package com.team118.travel.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Shared data classes. Agree on changes in a pull request before editing this file.
public final class Entities {
    private Entities() {}

    public static class Traveler implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id;
        public String name, email, passwordHash;
        public Traveler(int id, String name, String email, String passwordHash) {
            this.id = id; this.name = name; this.email = email; this.passwordHash = passwordHash;
        }
        @Override public String toString() { return name + " (" + email + ")"; }
    }

    public static class Destination implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id;
        public String name, description;
        public Destination(int id, String name, String description) {
            this.id = id; this.name = name; this.description = description;
        }
        @Override public String toString() { return name; }
    }

    public static class Hotel implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id, destinationId;
        public String name, location;
        public Hotel(int id, int destinationId, String name, String location) {
            this.id = id; this.destinationId = destinationId; this.name = name; this.location = location;
        }
        @Override public String toString() { return name + " - " + location; }
    }

    public static class Room implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id, hotelId;
        public String type;
        public double pricePerNight;
        public boolean enabled;
        public Room(int id, int hotelId, String type, double pricePerNight, boolean enabled) {
            this.id = id; this.hotelId = hotelId; this.type = type;
            this.pricePerNight = pricePerNight; this.enabled = enabled;
        }
        @Override public String toString() { return type + " (#" + id + ") - EGP " + pricePerNight + "/night"; }
    }

    public static class Activity implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id;
        public String name;
        public LocalDate date;
        public Activity(int id, String name, LocalDate date) {
            this.id = id; this.name = name; this.date = date;
        }
        @Override public String toString() { return date + " - " + name; }
    }

    public static class Trip implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id, travelerId, destinationId;
        public LocalDate startDate, endDate;
        public List<Activity> activities = new ArrayList<>();
        public Trip(int id, int travelerId, int destinationId, LocalDate startDate, LocalDate endDate) {
            this.id = id; this.travelerId = travelerId; this.destinationId = destinationId;
            this.startDate = startDate; this.endDate = endDate;
        }
        @Override public String toString() { return "Trip #" + id + " (" + startDate + " to " + endDate + ")"; }
    }

    public static class Booking implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id, travelerId, roomId;
        public LocalDate checkIn, checkOut;
        public String status;
        public Booking(int id, int travelerId, int roomId, LocalDate checkIn, LocalDate checkOut) {
            this.id = id; this.travelerId = travelerId; this.roomId = roomId;
            this.checkIn = checkIn; this.checkOut = checkOut; this.status = "CONFIRMED";
        }
        @Override public String toString() { return "Booking #" + id + " - Room #" + roomId + " - " + status; }
    }
}
