package com.team118.travel.service;

import com.team118.travel.model.Entities.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Owner: Yaseen. Trip and activity operations.
public class TripService {
    private final DataStore data;

    public TripService(DataStore data) {
        this.data = Objects.requireNonNull(data, "data");
    }

    public List<Trip> forTraveler(int travelerId) {
        List<Trip> result = new ArrayList<>();
        for (Trip trip : data.trips) {
            if (trip.travelerId == travelerId) result.add(trip);
        }
        return result;
    }

    public Trip findOwned(int tripId, int travelerId) {
        for (Trip trip : data.trips) {
            if (trip.id == tripId && trip.travelerId == travelerId) return trip;
        }
        throw new IllegalArgumentException("Trip not found in your account.");
    }

    public Trip create(int travelerId, int destinationId, LocalDate start, LocalDate end) {
        validateDates(start, end);
        validateDestination(destinationId);
        Trip trip = new Trip(data.nextId(), travelerId, destinationId, start, end);
        data.trips.add(trip);
        return trip;
    }

    public void editDates(int tripId, int travelerId, LocalDate start, LocalDate end) {
        Trip trip = findOwned(tripId, travelerId);
        editTrip(trip, trip.destinationId, start, end);
    }

    public void editTrip(int tripId, int travelerId, int destinationId, LocalDate start, LocalDate end) {
        Trip trip = findOwned(tripId, travelerId);
        editTrip(trip, destinationId, start, end);
    }

    public void delete(int tripId, int travelerId) {
        Trip trip = findOwned(tripId, travelerId);
        data.trips.remove(trip);
    }

    public Activity addActivity(int tripId, int travelerId, String name, LocalDate date) {
        Trip trip = findOwned(tripId, travelerId);
        validateActivity(name, date, trip);
        Activity activity = new Activity(data.nextId(), name.trim(), date);
        trip.activities.add(activity);
        return activity;
    }

    public void editActivity(int tripId, int travelerId, int activityId, String name, LocalDate date) {
        Trip trip = findOwned(tripId, travelerId);
        validateActivity(name, date, trip);
        Activity activity = findActivity(trip, activityId);
        activity.name = name.trim();
        activity.date = date;
    }

    public void removeActivity(int tripId, int travelerId, int activityId) {
        Trip trip = findOwned(tripId, travelerId);
        trip.activities.remove(findActivity(trip, activityId));
    }

    private void editTrip(Trip trip, int destinationId, LocalDate start, LocalDate end) {
        validateDates(start, end);
        validateDestination(destinationId);
        for (Activity activity : trip.activities) {
            if (activity.date.isBefore(start) || activity.date.isAfter(end)) {
                throw new IllegalArgumentException("Move activities into the new trip date range first.");
            }
        }
        trip.destinationId = destinationId;
        trip.startDate = start;
        trip.endDate = end;
    }

    private Activity findActivity(Trip trip, int activityId) {
        for (Activity activity : trip.activities) {
            if (activity.id == activityId) return activity;
        }
        throw new IllegalArgumentException("Activity not found in this trip.");
    }

    private void validateActivity(String name, LocalDate date, Trip trip) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Activity name is required.");
        }
        if (date == null || date.isBefore(trip.startDate) || date.isAfter(trip.endDate)) {
            throw new IllegalArgumentException("Activity date must be within the trip dates.");
        }
    }

    private void validateDestination(int destinationId) {
        if (data.destinations.stream().noneMatch(destination -> destination.id == destinationId)) {
            throw new IllegalArgumentException("Destination not found.");
        }
    }

    private void validateDates(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Trip start and end dates are required.");
        }
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date must be after or equal to start date.");
        }
    }
}
