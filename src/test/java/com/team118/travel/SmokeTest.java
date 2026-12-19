package com.team118.travel;

import com.team118.travel.model.Entities.*;
import com.team118.travel.service.*;
import java.time.LocalDate;

// Run with scripts/test.ps1. Uses plain Java only, no third-party test library.
public class SmokeTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        DataStore store = DataStore.load(java.nio.file.Paths.get("build", "test-new-store.ser"));
        AccountService accounts = new AccountService(store);
        DestinationService destinations = new DestinationService(store);
        TripService trips = new TripService(store);
        HotelService hotels = new HotelService(store);
        BookingService bookings = new BookingService(store, hotels);
        Traveler user = accounts.register("Test User", "test@example.com", "secret123");
        Traveler other = accounts.register("Other User", "other@example.com", "secret123");
        check(accounts.login("test@example.com", "secret123").id == user.id, "Login failed");
        check(destinations.search("alex").size() == 1, "Search failed");
        Destination d = destinations.search("Alexandria").get(0);
        Trip trip = trips.create(user.id, d.id, LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 13));
        Activity activity = trips.addActivity(trip.id, user.id, "Library", LocalDate.of(2027, 1, 11));
        check(trip.activities.contains(activity), "Add activity failed");
        check(trips.forTraveler(other.id).isEmpty(), "Traveler privacy failed");
        trips.editActivity(trip.id, user.id, activity.id, "Museum", LocalDate.of(2027, 1, 12));
        check(activity.name.equals("Museum") && activity.date.equals(LocalDate.of(2027, 1, 12)), "Edit activity failed");
        boolean invalidActivityDate = false;
        try { trips.editActivity(trip.id, user.id, activity.id, "Museum", LocalDate.of(2027, 1, 14)); }
        catch (IllegalArgumentException e) { invalidActivityDate = true; }
        check(invalidActivityDate, "Activity outside trip dates was allowed");
        boolean foreignTripAccess = false;
        try { trips.editDates(trip.id, other.id, LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 13)); }
        catch (IllegalArgumentException e) { foreignTripAccess = true; }
        check(foreignTripAccess, "Traveler edited another user's trip");
        boolean invalidTripDates = false;
        try { trips.create(user.id, d.id, LocalDate.of(2027, 1, 14), LocalDate.of(2027, 1, 13)); }
        catch (IllegalArgumentException e) { invalidTripDates = true; }
        check(invalidTripDates, "Invalid trip date range was allowed");
        boolean activityOutsideEditedDates = false;
        try { trips.editDates(trip.id, user.id, LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 11)); }
        catch (IllegalArgumentException e) { activityOutsideEditedDates = true; }
        check(activityOutsideEditedDates, "Trip dates excluded an existing activity");
        Destination secondDestination = destinations.search("Cairo").get(0);
        trips.editTrip(trip.id, user.id, secondDestination.id, LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 13));
        check(trip.destinationId == secondDestination.id, "Trip destination edit failed");
        Room room = hotels.forHotel(hotels.forDestination(d.id).get(0).id).get(0);
        LocalDate start = LocalDate.of(2027, 1, 10), end = LocalDate.of(2027, 1, 12);
        Booking first = bookings.book(user.id, room.id, start, end);
        check(!bookings.isAvailable(room.id, start, end), "Overlap protection failed");
        boolean rejected = false;
        try { bookings.book(other.id, room.id, start, end); }
        catch (IllegalArgumentException e) { rejected = true; }
        check(rejected, "Double booking was allowed");
        bookings.cancel(first.id, user.id);
        check(bookings.isAvailable(room.id, start, end), "Canceled booking still blocks room");
        Booking second = bookings.book(other.id, room.id, start, end);
        check(second.status.equals("CONFIRMED"), "Second booking failed");
        trips.removeActivity(trip.id, user.id, activity.id);
        check(trip.activities.isEmpty(), "Remove activity failed");
        boolean foreignTripDelete = false;
        try { trips.delete(trip.id, other.id); }
        catch (IllegalArgumentException e) { foreignTripDelete = true; }
        check(foreignTripDelete, "Traveler deleted another user's trip");
        trips.delete(trip.id, user.id);
        check(trips.forTraveler(user.id).isEmpty(), "Delete trip failed");
        System.out.println("PASS: registration, login, search, trips, activities, privacy, booking, cancel.");
    }
}
