package com.team118.travel.service;

import com.team118.travel.model.Entities.*;
import java.time.LocalDate;

/**
 * Adds optional coursework demo content while preserving all existing data.
 * Every sample record is checked before it is inserted so repeat launches are safe.
 */
public final class DemoSeeder {
    private DemoSeeder() { }

    public static boolean seedIfNeeded(DataStore data) {
        boolean changed = false;
        Traveler demo = null;
        for (Traveler t : data.travelers) {
            if ("demo@nomad.app".equalsIgnoreCase(t.email)) { demo = t; break; }
        }
        boolean newDemo = demo == null;
        if (newDemo) {
            demo = new AccountService(data).register("Alex Morgan", "demo@nomad.app", "Demo123!");
            changed = true;
        }
        Destination luxor = findOrAddDestination(data, "Luxor", "Ancient temples, the Nile and unforgettable sunsets.");
        Destination aswan = findOrAddDestination(data, "Aswan", "Peaceful islands, Nubian culture and river escapes.");
        Destination dahab = findOrAddDestination(data, "Dahab", "Laid-back beach days, diving and mountain adventures.");
        Destination siwa = findOrAddDestination(data, "Siwa Oasis", "Salt lakes, desert landscapes and hidden springs.");
        changed |= newDemo;
        for (Destination d : new Destination[]{luxor,aswan,dahab,siwa}) {
            // If these sample destinations are new or missing hotels, the catalog is expanded.
            changed |= addHotelIfMissing(data,d,switch(d.name){
                case "Luxor" -> "Nile Heritage House";
                case "Aswan" -> "Palm River Lodge";
                case "Dahab" -> "Blue Lagoon Retreat";
                default -> "Desert Moon Eco Lodge";},
                switch(d.name){case "Luxor" -> "East Bank";case "Aswan" -> "Elephantine Island";case "Dahab" -> "Lighthouse";default -> "Siwa Center";},
                switch(d.name){case "Luxor" -> 1400;case "Aswan" -> 1250;case "Dahab" -> 1100;default -> 950;});
        }
        changed |= addHotelIfMissing(data,luxor,"Temple View Suites","Karnak",1750);
        // If the demo user is new, add two itineraries and a confirmed booking for an instant tour.
        if(newDemo) {
            LocalDate now = LocalDate.now();
            Trip t1 = new Trip(data.nextId(), demo.id, luxor.id, now.plusDays(12), now.plusDays(16));
            t1.activities.add(new Activity(data.nextId(), "Explore Karnak Temple", now.plusDays(13)));
            t1.activities.add(new Activity(data.nextId(), "Sunset felucca ride", now.plusDays(14)));
            Trip t2 = new Trip(data.nextId(), demo.id, dahab.id, now.plusDays(35), now.plusDays(39));
            t2.activities.add(new Activity(data.nextId(), "Snorkeling at Blue Hole", now.plusDays(36)));
            data.trips.add(t1); data.trips.add(t2);
            for(Hotel h : data.hotels) {
                if(h.destinationId==luxor.id && h.name.equals("Nile Heritage House")) {
                    for(Room r:data.rooms) if(r.hotelId==h.id){data.bookings.add(new Booking(data.nextId(),demo.id,r.id,now.plusDays(12),now.plusDays(16)));break;}
                    break;
                }
            }
            changed = true;
        }
        return changed;
    }

    private static Destination findOrAddDestination(DataStore data,String name,String desc){
        for(Destination d:data.destinations)if(d.name.equalsIgnoreCase(name))return d;
        Destination d=new Destination(data.nextId(),name,desc);data.destinations.add(d);return d;
    }
    private static boolean addHotelIfMissing(DataStore data,Destination d,String name,String location,int price){
        for(Hotel h:data.hotels)if(h.destinationId==d.id && h.name.equalsIgnoreCase(name))return false;
        Hotel h=new Hotel(data.nextId(),d.id,name,location);data.hotels.add(h);
        data.rooms.add(new Room(data.nextId(),h.id,"Deluxe Room",price,true));
        data.rooms.add(new Room(data.nextId(),h.id,"Premium Suite",price*1.6,true));
        return true;
    }
}
