package com.team118.travel.service;

import com.team118.travel.model.Entities.*;
import java.util.*;

// Owner: Maya. Destination catalog and simple admin management.
public class DestinationService {
    private final DataStore data;
    public DestinationService(DataStore data) { this.data = data; }
    public List<Destination> search(String query) {
        List<Destination> result = new ArrayList<>();
        for (Destination d : data.destinations)
            if (d.name.toLowerCase().contains(query.trim().toLowerCase())) result.add(d);
        return result;
    }
    public Destination find(int id) {
        for (Destination d : data.destinations) if (d.id == id) return d;
        throw new IllegalArgumentException("Destination not found.");
    }
    public Destination add(String name, String description) {
        if (name.trim().isEmpty()) throw new IllegalArgumentException("Destination name is required.");
        Destination d = new Destination(data.nextId(), name.trim(), description.trim());
        data.destinations.add(d); return d;
    }
    public void edit(int id, String name, String description) {
        if (name.trim().isEmpty()) throw new IllegalArgumentException("Destination name is required.");
        Destination d = find(id); d.name = name.trim(); d.description = description.trim();
    }
    public void remove(int id) {
        for (Trip t : data.trips) if (t.destinationId == id)
            throw new IllegalArgumentException("Cannot remove a destination used by a saved trip.");
        for (Hotel h : data.hotels) if (h.destinationId == id)
            throw new IllegalArgumentException("Remove its hotels first.");
        data.destinations.removeIf(d -> d.id == id);
    }
}
