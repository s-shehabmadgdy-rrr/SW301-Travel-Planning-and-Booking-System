
package com.team118.travel;

import com.team118.travel.model.Entities.*;
import com.team118.travel.service.*;
import java.time.LocalDate;

// Run with scripts/test.ps1. Uses plain Java only, no third-party test library.
public class SmokeTest {

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void expectRejected(Runnable action, String message) {
        boolean rejected = false;

        try {
            action.run();
        } catch (IllegalArgumentException e) {
            rejected = true;
        }

        check(rejected, message);
    }

    public static void main(String[] args) {

        DataStore store = DataStore.load(java.nio.file.Paths.get("build", "test-new-store.ser"));
        AccountService accounts = new AccountService(store);
        DestinationService destinations = new DestinationService(store);
        TripService trips = new TripService(store);
        HotelService hotels = new HotelService(store);
        BookingService bookings = new BookingService(store, hotels);

        Traveler user = accounts.register(" Test User ", " TEST@example.com ", "secret123");
        Traveler other = accounts.register("Other User", "other@example.com", "secret123");

        check(user.name.equals("Test User"), "Name trimming failed");
        check(user.email.equals("test@example.com"), "Email normalization failed");
        check(!user.passwordHash.equals("secret123"), "Password was stored as plain text");

        check(accounts.login("test@example.com", "secret123").id == user.id, "Login failed");

        expectRejected(
                () -> accounts.register("Duplicate", "TEST@example.com", "secret123"),
                "Duplicate email was accepted"
        );

        expectRejected(
                () -> accounts.register("", "new@example.com", "secret123"),
                "Empty name was accepted"
        );

        expectRejected(
                () -> accounts.register("Invalid", "not-an-email", "secret123"),
                "Invalid email was accepted"
        );

        expectRejected(
                () -> accounts.register("Invalid", "new@example.com", "123"),
                "Short password was accepted"
        );

        expectRejected(
                () -> accounts.register(null, "new@example.com", "secret123"),
                "Null name was accepted"
        );

        expectRejected(
                () -> accounts.register("User", null, "secret123"),
                "Null email was accepted"
        );

        expectRejected(
                () -> accounts.register("User", "new@example.com", null),
                "Null password was accepted"
        );

        expectRejected(
                () -> accounts.login("test@example.com", "wrongpass"),
                "Incorrect password was accepted"
        );

        expectRejected(
                () -> accounts.login(null, "secret123"),
                "Null email was accepted during login"
        );

        check(destinations.search("alex").size() == 1, "Search failed");

        check(destinations.getAll().size() >= 2, "Get all destinations failed");

        check(destinations.search(null).size() == destinations.getAll().size(),
                "Empty search failed");

        check(destinations.search("no-such-place").isEmpty(),
                "No-result search failed");

        Destination added = destinations.add(
                "  Test Destination  ",
                "  Test description  "
        );

        check(added.name.equals("Test Destination"),
                "Destination name trimming failed");

        check(added.description.equals("Test description"),
                "Destination description trimming failed");

        check(destinations.find(added.id) == added,
                "Find destination failed");

        check(destinations.search("test dest").contains(added),
                "Case-insensitive destination search failed");

        destinations.edit(
                added.id,
                "Updated Destination",
                "Updated description"
        );

        check(added.name.equals("Updated Destination"),
                "Destination edit failed");

        check(added.description.equals("Updated description"),
                "Destination description edit failed");

        destinations.remove(added.id);

        expectRejected(
                () -> destinations.find(added.id),
                "Removed destination was found"
        );

        expectRejected(
                () -> destinations.add(" ", "Description"),
                "Empty destination name was accepted"
        );

        expectRejected(
                () -> destinations.add("Valid Name", " "),
                "Empty destination description was accepted"
        );

        expectRejected(
                () -> destinations.edit(-1, "Name", "Description"),
                "Editing nonexistent destination was accepted"
        );

        expectRejected(
                () -> destinations.remove(-1),
                "Removing nonexistent destination was accepted"
        );

        Destination d = destinations.search("Alexandria").get(0);

        Trip trip = trips.create(
                user.id,
                d.id,
                LocalDate.of(2027, 1, 10),
                LocalDate.of(2027, 1, 13)
        );

        expectRejected(
                () -> destinations.remove(d.id),
                "Destination used by a trip was removed"
        );

        Destination cairo = destinations.search("Cairo").get(0);

        expectRejected(
                () -> destinations.remove(cairo.id),
                "Destination with existing hotels was removed"
        );

        Activity activity = trips.addActivity(
                trip.id,
                user.id,
                "Library",
                LocalDate.of(2027, 1, 11)
        );

        check(trip.activities.contains(activity), "Add activity failed");
        check(trips.forTraveler(other.id).isEmpty(), "Traveler privacy failed");

        trips.editActivity(
                trip.id,
                user.id,
                activity.id,
                "Museum",
                LocalDate.of(2027, 1, 12)
        );
        check(activity.name.equals("Museum")
                        && activity.date.equals(LocalDate.of(2027, 1, 12)),
                "Edit activity failed");

        expectRejected(
                () -> trips.editActivity(
                        trip.id,
                        user.id,
                        activity.id,
                        "Museum",
                        LocalDate.of(2027, 1, 14)
                ),
                "Activity outside trip dates was allowed"
        );

        expectRejected(
                () -> trips.editDates(
                        trip.id,
                        other.id,
                        LocalDate.of(2027, 1, 10),
                        LocalDate.of(2027, 1, 13)
                ),
                "Traveler edited another user's trip"
        );

        expectRejected(
                () -> trips.create(
                        user.id,
                        d.id,
                        LocalDate.of(2027, 1, 14),
                        LocalDate.of(2027, 1, 13)
                ),
                "Invalid trip date range was allowed"
        );

        expectRejected(
                () -> trips.editDates(
                        trip.id,
                        user.id,
                        LocalDate.of(2027, 1, 10),
                        LocalDate.of(2027, 1, 11)
                ),
                "Trip dates excluded an existing activity"
        );

        trips.editTrip(
                trip.id,
                user.id,
                cairo.id,
                LocalDate.of(2027, 1, 10),
                LocalDate.of(2027, 1, 13)
        );
        check(trip.destinationId == cairo.id, "Trip destination edit failed");

        Room room = hotels.forHotel(hotels.forDestination(d.id).get(0).id).get(0);

        LocalDate start = LocalDate.of(2027, 1, 10);
        LocalDate end = LocalDate.of(2027, 1, 12);

        Booking first = bookings.book(user.id, room.id, start, end);

        check(!bookings.isAvailable(room.id, start, end),
                "Overlap protection failed");

        boolean rejected = false;

        try {
            bookings.book(other.id, room.id, start, end);
        } catch (IllegalArgumentException e) {
            rejected = true;
        }

        check(rejected, "Double booking was allowed");

        bookings.cancel(first.id, user.id);

        check(bookings.isAvailable(room.id, start, end),
                "Canceled booking still blocks room");

        Booking second = bookings.book(other.id, room.id, start, end);

        check(second.status.equals("CONFIRMED"), "Second booking failed");

        trips.removeActivity(trip.id, user.id, activity.id);
        check(trip.activities.isEmpty(), "Remove activity failed");

        expectRejected(
                () -> trips.delete(trip.id, other.id),
                "Traveler deleted another user's trip"
        );

        trips.delete(trip.id, user.id);
        check(trips.forTraveler(user.id).isEmpty(), "Delete trip failed");

        System.out.println(
                "PASS: accounts, validation, destinations, CRUD, trips, activities, privacy, booking, cancel."
        );
    }
}
