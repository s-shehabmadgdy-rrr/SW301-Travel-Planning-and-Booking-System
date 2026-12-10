package com.team118.travel.service;

import com.team118.travel.model.Entities.*;
import java.time.LocalDate;
import java.util.*;

// Owner: Yaseen. Trip and activity operations.
public class TripService {
    private final DataStore data;
    public TripService(DataStore data) { this.data = data; }
    public List<Trip> forTraveler(int travelerId) {
        List<Trip> result = new ArrayList<>();
        for (Trip t : data.trips) if (t.travelerId == travelerId) result.add(t);
        return result;
    }
    public Trip findOwned(int tripId, int travelerId) {
        for (Trip t : data.trips) if (t.id == tripId && t.travelerId == travelerId) return t;
        throw new IllegalArgumentException("Trip not found in your account.");
    }
    public Trip create(int travelerId, int destinationId, LocalDate start, LocalDate end) {
        validateDates(start, end);
        if (data.destinations.stream().noneMatch(d -> d.id == destinationId))
            throw new IllegalArgumentException("Destination not found.");
        Trip trip = new Trip(data.nextId(), travelerId, destinationId, start, end);
        data.trips.add(trip); return trip;
    }
    public void editDates(int tripId, int travelerId, LocalDate start, LocalDate end) {
        validateDates(start, end);
        Trip trip = findOwned(tripId, travelerId);
        for (Activity a : trip.activities)
            if (a.date.isBefore(start) || a.date.isAfter(end))
                throw new IllegalArgumentException("Move activities into the new trip date range first.");
        trip.startDate = start; trip.endDate = end;
    }
    public void delete(int tripId, int travelerId) {
        Trip trip = findOwned(tripId, travelerId);
        data.trips.remove(trip);
    }
    public Activity addActivity(int tripId, int travelerId, String name, LocalDate date) {
        Trip t = findOwned(tripId, travelerId);
        if (name.trim().isEmpty() || date.isBefore(t.startDate) || date.isAfter(t.endDate))
            throw new IllegalArgumentException("Enter an activity name and a date within the trip.");
        Activity a = new Activity(data.nextId(), name.trim(), date);
        t.activities.add(a); return a;
    }
    public void removeActivity(int tripId, int travelerId, int activityId) {
        Trip trip = findOwned(tripId, travelerId);
        trip.activities.removeIf(a -> a.id == activityId);
    }
    private void validateDates(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) throw new IllegalArgumentException("End date must be after or equal to start date.");
    }
}
