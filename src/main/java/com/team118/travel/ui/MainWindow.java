package com.team118.travel.ui;

import com.team118.travel.model.Entities.*;
import com.team118.travel.service.*;
import java.awt.*;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;

// Owner: Shehab. Integrates the team services into a simple desktop GUI.

public class MainWindow extends JFrame {
    private final DataStore data;
    private final AccountService accounts;
    private final DestinationService destinations;
    private final TripService trips;
    private final HotelService hotels;
    private final BookingService bookings;
    private Traveler currentUser;
    private boolean adminMode;
    private final JLabel session = new JLabel("Not logged in");
    private final JTabbedPane tabs = new JTabbedPane();

    public MainWindow(DataStore data) {
        super("Team 118 | Travel Planning and Booking System");
        this.data = data;
        accounts = new AccountService(data);
        destinations = new DestinationService(data);
        trips = new TripService(data);
        hotels = new HotelService(data);
        bookings = new BookingService(data, hotels);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 640);
        setMinimumSize(new Dimension(780, 500));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));
        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("  Travel Planning and Booking System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 19f));
        header.add(title, BorderLayout.WEST);
        header.add(session, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        refresh();
    }

    private void refresh() {
        session.setText(adminMode ? "Admin demo mode  " :
                (currentUser == null ? "Not logged in  " : "Traveler: " + currentUser.name + "  "));
        int chosen = tabs.getSelectedIndex();
        tabs.removeAll();
        tabs.addTab("Account", accountPanel());
        tabs.addTab("Destinations", destinationsPanel());
        tabs.addTab("Trips", tripsPanel());
        tabs.addTab("Bookings", bookingsPanel());
        tabs.addTab("Admin", adminPanel());
        tabs.setSelectedIndex(Math.max(0, Math.min(chosen, tabs.getTabCount() - 1)));
        revalidate(); repaint();
    }

    private JPanel panel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        return p;
    }
    private JScrollPane scroll(JPanel p) { return new JScrollPane(p); }
    private void line(JPanel p, String value) {
        JLabel label = new JLabel(value);
        label.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(label);
    }
    private void button(JPanel p, String label, Runnable task) {
        JButton b = new JButton(label);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addActionListener(e -> run(task));
        p.add(b);
        p.add(Box.createVerticalStrut(6));
    }
    private void run(Runnable task) {
        try { task.run(); save(); refresh(); }
        catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage(), "Action could not complete", JOptionPane.ERROR_MESSAGE); }
    }
    private void save() { data.save(Paths.get("data", "travel.ser")); }
    private String ask(String question) {
        String text = JOptionPane.showInputDialog(this, question);
        if (text == null) throw new IllegalArgumentException("Action canceled.");
        return text.trim();
    }
    private LocalDate date(String question) {
        try { return LocalDate.parse(ask(question + " (YYYY-MM-DD)")); }
        catch (Exception e) { throw new IllegalArgumentException("Enter a valid date, for example 2027-01-15."); }
    }
    private int number(String question) {
        try { return Integer.parseInt(ask(question)); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Enter a valid number."); }
    }
    private double price(String question) {
        try { return Double.parseDouble(ask(question)); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Enter a valid price."); }
    }
    private void needUser() { if (currentUser == null) throw new IllegalArgumentException("Log in as a traveler first."); }
    private void needAdmin() { if (!adminMode) throw new IllegalArgumentException("Enter admin demo mode first."); }
    private void info(String message) { JOptionPane.showMessageDialog(this, message); }

    private JScrollPane accountPanel() {
        JPanel p = panel();
        line(p, "Create a traveler account, log in, or log out.");
        button(p, "Register traveler", () -> {
            String name = ask("Full name");
            String email = ask("Email");
            String pass = ask("Password (6+ characters)");
            currentUser = accounts.register(name, email, pass); adminMode = false;
            info("Account created. Welcome " + currentUser.name + "!");
        });
        button(p, "Log in as traveler", () -> {
            String email = ask("Email");
            String pass = ask("Password");
            currentUser = accounts.login(email, pass); adminMode = false;
            info("Welcome back, " + currentUser.name + "!");
        });
        button(p, "Log out", () -> { currentUser = null; adminMode = false; });
        line(p, "Admin access is available in the Admin tab (local demo only).");
        return scroll(p);
    }

    private JScrollPane destinationsPanel() {
        JPanel p = panel();
        line(p, "Browse destinations and their hotels. Search uses the destination name.");
        button(p, "Search destinations", () -> {
            String term = ask("Search by name (leave blank for all)");
            StringBuilder out = new StringBuilder();
            for (Destination d : destinations.search(term)) out.append(d.id).append(" - ").append(d.name).append("\n");
            info(out.length() == 0 ? "No destinations found." : out.toString());
        });
        for (Destination d : destinations.search("")) {
            line(p, "Destination #" + d.id + ": " + d.name + " - " + d.description);
            for (Hotel h : hotels.forDestination(d.id)) {
                line(p, "      Hotel #" + h.id + ": " + h.name + " (" + h.location + ")");
                for (Room r : hotels.forHotel(h.id))
                    line(p, "             Room #" + r.id + ": " + r.type + " | EGP " + r.pricePerNight + " | " + (r.enabled ? "Listed" : "Disabled"));
            }
        }
        return scroll(p);
    }

    private JScrollPane tripsPanel() {
        JPanel p = panel();
        if (currentUser == null) { line(p, "Log in first to create and manage your trips."); return scroll(p); }
        button(p, "Create trip", () -> {
            int dest = number("Destination ID (see Destinations tab)");
            LocalDate start = date("Start date");
            LocalDate end = date("End date");
            Trip t = trips.create(currentUser.id, dest, start, end);
            info("Trip created: #" + t.id);
        });
        button(p, "Edit trip dates", () -> {
            int id = number("Your Trip ID");
            trips.editDates(id, currentUser.id, date("New start date"), date("New end date"));
        });
        button(p, "Delete trip", () -> {
            int id = number("Your Trip ID");
            if (JOptionPane.showConfirmDialog(this, "Delete Trip #" + id + "?") == JOptionPane.YES_OPTION)
                trips.delete(id, currentUser.id);
        });
        button(p, "Add activity", () -> {
            int id = number("Your Trip ID");
            trips.addActivity(id, currentUser.id, ask("Activity name"), date("Activity date"));
        });
        button(p, "Remove activity", () -> trips.removeActivity(number("Your Trip ID"), currentUser.id, number("Activity ID")));
        for (Trip t : trips.forTraveler(currentUser.id)) {
            line(p, "Trip #" + t.id + ": " + destinations.find(t.destinationId).name + " | " + t.startDate + " to " + t.endDate);
            for (Activity a : t.activities) line(p, "      Activity #" + a.id + ": " + a);
        }
        return scroll(p);
    }

    private JScrollPane bookingsPanel() {
        JPanel p = panel();
        if (currentUser == null) { line(p, "Log in first to book hotel rooms."); return scroll(p); }
        line(p, "See the Destinations tab for room IDs. No real payment is collected.");
        button(p, "Book hotel room", () -> {
            int roomId = number("Room ID");
            LocalDate start = date("Check-in date");
            LocalDate end = date("Check-out date");
            Booking b = bookings.book(currentUser.id, roomId, start, end);
            info("Booking confirmed! Reference #" + b.id);
        });
        button(p, "Cancel booking", () -> bookings.cancel(number("Your Booking ID"), currentUser.id));
        for (Booking b : bookings.forTraveler(currentUser.id))
            line(p, b + " | " + b.checkIn + " to " + b.checkOut);
        return scroll(p);
    }

    private JScrollPane adminPanel() {
        JPanel p = panel();
        if (!adminMode) {
            line(p, "Local admin demo mode. This is not production authentication.");
            button(p, "Enter admin demo mode", () -> {
                String pin = System.getenv().getOrDefault("SW301_ADMIN_PIN", "1180");
                if (!ask("Admin demo PIN").equals(pin)) throw new IllegalArgumentException("Incorrect demo PIN.");
                adminMode = true; currentUser = null;
            });
            return scroll(p);
        }
        button(p, "Add destination", () -> destinations.add(ask("Destination name"), ask("Description")));
        button(p, "Edit destination", () -> {
            int id = number("Destination ID");
            destinations.edit(id, ask("New name"), ask("New description"));
        });
        button(p, "Remove destination", () -> destinations.remove(number("Destination ID")));
        button(p, "Add hotel", () -> hotels.addHotel(number("Destination ID"), ask("Hotel name"), ask("Location")));
        button(p, "Edit hotel", () -> {
            int id = number("Hotel ID"); hotels.editHotel(id, ask("New hotel name"), ask("Location"));
        });
        button(p, "Remove hotel", () -> hotels.removeHotel(number("Hotel ID")));
        button(p, "Add room", () -> hotels.addRoom(number("Hotel ID"), ask("Room type"), price("Price per night (EGP)")));
        button(p, "Update room price and availability", () -> {
            int id = number("Room ID");
            double value = price("Price per night (EGP)");
            String enabled = ask("Enabled? yes/no");
            if (!enabled.equalsIgnoreCase("yes") && !enabled.equalsIgnoreCase("no"))
                throw new IllegalArgumentException("Answer yes or no.");
            hotels.updateRoom(id, value, enabled.equalsIgnoreCase("yes"));
        });
        button(p, "Remove room", () -> hotels.removeRoom(number("Room ID")));
        button(p, "Leave admin mode", () -> adminMode = false);
        return scroll(p);
    }
}
