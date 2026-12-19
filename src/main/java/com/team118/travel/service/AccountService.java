
package com.team118.travel.service;

import com.team118.travel.model.Entities.Traveler;
import com.team118.travel.util.Passwords;
import java.util.Locale;
import java.util.regex.Pattern;

public class AccountService {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final DataStore data;

    public AccountService(DataStore data) {
        if (data == null) {
            throw new IllegalArgumentException("Data store is required.");
        }
        this.data = data;
    }

    public Traveler register(String name, String email, String password) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }

        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }

        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must contain at least 6 characters.");
        }

        name = name.trim();
        email = email.trim().toLowerCase(Locale.ROOT);

        for (Traveler t : data.travelers) {
            if (t.email != null && t.email.equalsIgnoreCase(email)) {
                throw new IllegalArgumentException("Email already registered.");
            }
        }

        Traveler traveler = new Traveler(
                data.nextId(),
                name,
                email,
                Passwords.hash(password)
        );

        data.travelers.add(traveler);

        return traveler;
    }

    public Traveler login(String email, String password) {

        if (email == null || email.isBlank()
                || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Incorrect email or password.");
        }

        email = email.trim();

        for (Traveler t : data.travelers) {
            if (t.email != null
                    && t.email.equalsIgnoreCase(email)
                    && Passwords.matches(password, t.passwordHash)) {
                return t;
            }
        }

        throw new IllegalArgumentException("Incorrect email or password.");
    }
}
