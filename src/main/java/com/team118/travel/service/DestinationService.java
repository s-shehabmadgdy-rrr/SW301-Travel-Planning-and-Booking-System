
package com.team118.travel.service;

import com.team118.travel.model.Entities.*;
import java.util.*;

public class DestinationService {

    private final DataStore data;

    public DestinationService(DataStore data) {
        if (data == null) {
            throw new IllegalArgumentException("Data store is required.");
        }
        this.data = data;
    }

    public List<Destination> getAll() {
        return Collections.unmodifiableList(
                new ArrayList<>(data.destinations)
        );
    }

    public List<Destination> search(String query) {
        List<Destination> result = new ArrayList<>();

        String searchTerm = query == null
                ? ""
                : query.trim().toLowerCase(Locale.ROOT);

        for (Destination d : data.destinations) {
            if (d != null && d.name != null
                    && (searchTerm.isEmpty()
                    || d.name.toLowerCase(Locale.ROOT).contains(searchTerm))) {
                result.add(d);
            }
        }

        return result;
    }

    public Destination find(int id) {
        for (Destination d : data.destinations) {
            if (d != null && d.id == id) {
                return d;
            }
        }

        throw new IllegalArgumentException("Destination not found.");
    }

    public Destination add(String name, String description) {
        validate(name, description);

        Destination destination = new Destination(
                data.nextId(),
                name.trim(),
                description.trim()
        );

        data.destinations.add(destination);

        return destination;
    }

    public void edit(int id, String name, String description) {
        Destination destination = find(id);

        validate(name, description);

        destination.name = name.trim();
        destination.description = description.trim();
    }

    public void remove(int id) {
        Destination destination = find(id);

        for (Trip trip : data.trips) {
            if (trip.destinationId == id) {
                throw new IllegalArgumentException(
                        "Cannot remove a destination used by a saved trip."
                );
            }
        }

        for (Hotel hotel : data.hotels) {
            if (hotel.destinationId == id) {
                throw new IllegalArgumentException(
                        "Remove its hotels first."
                );
            }
        }

        data.destinations.remove(destination);
    }

    private void validate(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Destination name is required."
            );
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Destination description is required."
            );
        }
    }
}
