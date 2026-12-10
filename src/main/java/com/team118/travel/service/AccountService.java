package com.team118.travel.service;

import com.team118.travel.model.Entities.Traveler;
import com.team118.travel.util.Passwords;

// Owner: Maya. Auth and traveler accounts. Admin access uses a local demo PIN.
public class AccountService {
    private final DataStore data;
    public AccountService(DataStore data) { this.data = data; }
    public Traveler register(String name, String email, String password) {
        name = name.trim(); email = email.trim().toLowerCase();
        if (name.isEmpty() || !email.contains("@") || password.length() < 6)
            throw new IllegalArgumentException("Enter a name, valid email and password (6+ characters).");
        for (Traveler t : data.travelers) if (t.email.equals(email))
            throw new IllegalArgumentException("Email already registered.");
        Traveler t = new Traveler(data.nextId(), name, email, Passwords.hash(password));
        data.travelers.add(t);
        return t;
    }
    public Traveler login(String email, String password) {
        for (Traveler t : data.travelers)
            if (t.email.equalsIgnoreCase(email.trim()) && Passwords.matches(password, t.passwordHash)) return t;
        throw new IllegalArgumentException("Incorrect email or password.");
    }
}
