package com.team118.travel.service;

import com.team118.travel.model.Entities.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;


public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;
    public List<Traveler> travelers = new ArrayList<>();
    public List<Destination> destinations = new ArrayList<>();
    public List<Hotel> hotels = new ArrayList<>();
    public List<Room> rooms = new ArrayList<>();
    public List<Trip> trips = new ArrayList<>();
    public List<Booking> bookings = new ArrayList<>();
    private int nextId = 1;

    public synchronized int nextId() { return nextId++; }

    public static DataStore load(Path file) {
        if (Files.exists(file)) {
            try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(file))) {
                return (DataStore) input.readObject();
            } catch (IOException | ClassNotFoundException | ClassCastException ex) {
                throw new IllegalStateException("Could not read saved data: " + ex.getMessage(), ex);
            }
        }
        DataStore store = new DataStore();
        Destination alex = new Destination(store.nextId(), "Alexandria", "Mediterranean coast and historical attractions.");
        Destination cairo = new Destination(store.nextId(), "Cairo", "Museums, culture, and famous landmarks.");
        store.destinations.add(alex);
        store.destinations.add(cairo);
        Hotel h1 = new Hotel(store.nextId(), alex.id, "Sea View Hotel", "Alexandria");
        Hotel h2 = new Hotel(store.nextId(), cairo.id, "City Center Hotel", "Cairo");
        store.hotels.add(h1);
        store.hotels.add(h2);
        store.rooms.add(new Room(store.nextId(), h1.id, "Single", 800, true));
        store.rooms.add(new Room(store.nextId(), h1.id, "Double", 1200, true));
        store.rooms.add(new Room(store.nextId(), h2.id, "Double", 1100, true));
        return store;
    }

    public synchronized void save(Path file) {
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(temp))) {
                output.writeObject(this);
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save data: " + ex.getMessage(), ex);
        }
    }
}
