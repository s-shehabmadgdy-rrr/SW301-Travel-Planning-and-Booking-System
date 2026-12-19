package com.team118.travel;
import com.team118.travel.service.*;
import com.team118.travel.model.Entities.*;
public class DemoSeedSmokeTest {
  public static void main(String[] args) {
    DataStore fresh=new DataStore();
    if(!DemoSeeder.seedIfNeeded(fresh))throw new AssertionError("Fresh demo data not added");
    int beforeUsers=fresh.travelers.size(),beforeRooms=fresh.rooms.size(),beforeBookings=fresh.bookings.size();
    if(DemoSeeder.seedIfNeeded(fresh))throw new AssertionError("Repeat seed changed the same store");
    if(fresh.travelers.size()!=beforeUsers||fresh.rooms.size()!=beforeRooms||fresh.bookings.size()!=beforeBookings)throw new AssertionError("Duplicate sample data");
    Traveler t=new AccountService(fresh).login("demo@nomad.app","Demo123!");
    if(new TripService(fresh).forTraveler(t.id).size()!=2)throw new AssertionError("Missing demo trips");
    if(new BookingService(fresh,new HotelService(fresh)).forTraveler(t.id).size()!=1)throw new AssertionError("Missing demo bookings");
    DataStore existing=new DataStore();new AccountService(existing).register("Real User","real@example.com","pass1234");
    DemoSeeder.seedIfNeeded(existing);
    if(new AccountService(existing).login("real@example.com","pass1234")==null)throw new AssertionError("Existing data damaged");
    System.out.println("PASS: demo data, repeat launch, sample sign-in, existing account preservation.");
  }
}
