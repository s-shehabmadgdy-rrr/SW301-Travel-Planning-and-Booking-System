package com.team118.travel.ui;

import com.team118.travel.model.Entities.*;
import com.team118.travel.service.*;
import java.awt.*;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Team 118 desktop interface. Owner: Shehab. Uses existing team service APIs. */
public class MainWindow extends JFrame {
    private static final Color NAVY = new Color(28, 47, 76);
    private static final Color BLUE = new Color(42, 98, 181);
    private static final Color BACKGROUND = new Color(245, 247, 251);
    private static final Color MUTED = new Color(92, 105, 122);
    private final DataStore data;
    private final AccountService accounts;
    private final DestinationService destinations;
    private final TripService trips;
    private final HotelService hotels;
    private final BookingService bookings;
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel sessionLabel = new JLabel("Guest");
    private Traveler currentUser;
    private boolean adminMode;
    private String searchText = "";

    public MainWindow(DataStore data) {
        super("Travel Planning and Booking System | Team 118");
        this.data = data;
        this.accounts = new AccountService(data);
        this.destinations = new DestinationService(data);
        this.trips = new TripService(data);
        this.hotels = new HotelService(data);
        this.bookings = new BookingService(data, hotels);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1130, 760);
        setMinimumSize(new Dimension(860, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout(12, 5));
        top.setBackground(NAVY);
        top.setBorder(BorderFactory.createEmptyBorder(16, 23, 15, 23));
        JLabel title = new JLabel("TRAVEL PLANNING  /  TEAM 118");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        top.add(title, BorderLayout.WEST);
        sessionLabel.setForeground(Color.WHITE);
        sessionLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        top.add(sessionLabel, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.setBackground(Color.WHITE);
        add(tabs, BorderLayout.CENTER);
        JLabel bottom = new JLabel("  SW301 · Java Swing desktop application · No real payments");
        bottom.setForeground(MUTED);
        bottom.setBorder(BorderFactory.createEmptyBorder(7, 14, 9, 10));
        add(bottom, BorderLayout.SOUTH);
        refresh();
    }

    private JPanel page(String heading, String subtitle) {
        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(BACKGROUND);
        page.setBorder(BorderFactory.createEmptyBorder(22, 25, 25, 25));
        JLabel headingLabel = new JLabel(heading);
        headingLabel.setForeground(NAVY);
        headingLabel.setFont(new Font("SansSerif", Font.BOLD, 23));
        addLeft(page, headingLabel);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setForeground(MUTED);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        addLeft(page, subtitleLabel);
        page.add(Box.createVerticalStrut(18));
        return page;
    }

    private void addLeft(JPanel container, JComponent item) {
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(item);
    }

    private JPanel actions() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 7));
        bar.setBackground(Color.WHITE);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        bar.setBorder(BorderFactory.createLineBorder(new Color(230, 235, 243)));
        return bar;
    }

    private void action(JPanel bar, String label, boolean enabled, Runnable operation) {
        JButton button = new JButton(label);
        button.setFont(new Font("SansSerif", Font.PLAIN, 12));
        button.setForeground(BLUE);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setEnabled(enabled);
        button.addActionListener(e -> perform(operation));
        bar.add(button);
    }

    private JTable table(String[] columns, Object[][] rows) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        for (Object[] row : rows) model.addRow(row);
        JTable table = new JTable(model);
        table.setRowHeight(29);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setAutoCreateRowSorter(true);
        return table;
    }

    private void addTable(JPanel page, JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(225, 230, 240)));
        scroll.setPreferredSize(new Dimension(900, 360));
        page.add(scroll);
    }

    private int selectedId(JTable table, String label) {
        int row = table.getSelectedRow();
        if (row < 0) throw new IllegalArgumentException("Select a " + label + " from the table first.");
        return ((Number) table.getValueAt(row, 0)).intValue();
    }

    private JScrollPane wrap(JPanel page) {
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private void refresh() {
        sessionLabel.setText(adminMode ? "Admin demo session" :
                currentUser == null ? "Guest · please log in" : "Signed in: " + currentUser.name);
        int selected = tabs.getSelectedIndex();
        tabs.removeAll();
        tabs.addTab("Account", accountPage());
        tabs.addTab("Destinations", destinationPage());
        tabs.addTab("My Trips", tripPage());
        tabs.addTab("My Bookings", bookingPage());
        tabs.addTab("Admin", adminPage());
        if (selected >= 0) tabs.setSelectedIndex(Math.min(selected, tabs.getTabCount() - 1));
    }

    private void perform(Runnable operation) {
        try {
            operation.run();
            data.save(Paths.get("data", "travel.ser"));
            refresh();
        } catch (CanceledAction ignored) {
            // Canceling a dialog is not an error.
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Could not complete action", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class CanceledAction extends RuntimeException { private static final long serialVersionUID = 1L; }

    private String input(String prompt, String initial) {
        String result = (String) JOptionPane.showInputDialog(this, prompt, "Travel Planner", JOptionPane.QUESTION_MESSAGE,
                null, null, initial);
        if (result == null) throw new CanceledAction();
        return result.trim();
    }

    private String required(String prompt, String initial) {
        String text = input(prompt, initial);
        if (text.isBlank()) throw new IllegalArgumentException(prompt + " cannot be empty.");
        return text;
    }

    private String password(String prompt) {
        JPasswordField field = new JPasswordField(20);
        int selected = JOptionPane.showConfirmDialog(this, field, prompt, JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (selected != JOptionPane.OK_OPTION) throw new CanceledAction();
        return new String(field.getPassword());
    }

    private LocalDate date(String label, LocalDate initial) {
        String value = required(label + " (YYYY-MM-DD)", initial == null ? LocalDate.now().toString() : initial.toString());
        try { return LocalDate.parse(value); }
        catch (Exception ex) { throw new IllegalArgumentException("Enter " + label.toLowerCase() + " as YYYY-MM-DD."); }
    }

    private double money(String label, double initial) {
        try { return Double.parseDouble(required(label, String.valueOf(initial))); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Enter a valid number for " + label + "."); }
    }

    private boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void info(String message) { JOptionPane.showMessageDialog(this, message, "Travel Planner", JOptionPane.INFORMATION_MESSAGE); }

    private void requireUser() {
        if (currentUser == null || adminMode) throw new IllegalArgumentException("Log in as a traveler first.");
    }

    private <T> T choose(String title, List<T> options) {
        if (options.isEmpty()) throw new IllegalArgumentException("No options available for " + title.toLowerCase() + ".");
        Object chosen = JOptionPane.showInputDialog(this, title, "Travel Planner", JOptionPane.QUESTION_MESSAGE,
                null, options.toArray(), options.get(0));
        if (chosen == null) throw new CanceledAction();
        @SuppressWarnings("unchecked") T selected = (T) chosen;
        return selected;
    }

    private JScrollPane accountPage() {
        JPanel page = page("Your Account", "Create a traveler account or sign in to plan and book your trips.");
        JPanel bar = actions();
        action(bar, "Register", true, () -> {
            String name = required("Full name", "");
            String email = required("Email", "");
            String pass = password("Choose password (6+ characters)");
            currentUser = accounts.register(name, email, pass);
            adminMode = false;
            info("Account created. Welcome, " + currentUser.name + "!");
        });
        action(bar, "Log in", true, () -> {
            String email = required("Email", "");
            String pass = password("Password");
            currentUser = accounts.login(email, pass);
            adminMode = false;
            info("Welcome back, " + currentUser.name + "!");
        });
        action(bar, "Log out", currentUser != null || adminMode, () -> {
            currentUser = null;
            adminMode = false;
            info("You are now logged out.");
        });
        addLeft(page, bar);
        page.add(Box.createVerticalStrut(20));
        String identity = adminMode ? "Admin demo mode" : currentUser == null ? "Not logged in" : currentUser.name + "  |  " + currentUser.email;
        JLabel status = new JLabel("Current session: " + identity);
        status.setFont(new Font("SansSerif", Font.BOLD, 15));
        status.setForeground(NAVY);
        addLeft(page, status);
        page.add(Box.createVerticalStrut(14));
        addLeft(page, new JLabel("Admin demo access is under the Admin tab. It does not use a real payment or online server."));
        return wrap(page);
    }

    private JScrollPane destinationPage() {
        JPanel page = page("Explore Destinations", "Search destinations, compare hotels, and find rooms for your trip.");
        JPanel bar = actions();
        action(bar, "Search", true, () -> searchText = input("Destination name (empty shows all)", searchText));
        action(bar, "Show all", true, () -> searchText = "");
        addLeft(page, bar);
        page.add(Box.createVerticalStrut(13));
        JLabel filter = new JLabel(searchText.isEmpty() ? "Showing all destinations" : "Search: " + searchText);
        filter.setForeground(MUTED);
        addLeft(page, filter);
        page.add(Box.createVerticalStrut(9));
        List<Destination> shown = destinations.search(searchText);
        Object[][] rows = new Object[shown.size()][];
        for (int i = 0; i < shown.size(); i++) {
            Destination d = shown.get(i);
            rows[i] = new Object[]{d.id, d.name, d.description, hotels.forDestination(d.id).size()};
        }
        JTable table = table(new String[]{"ID", "Destination", "Description", "Hotels"}, rows);
        addTable(page, table);
        page.add(Box.createVerticalStrut(11));
        JPanel bottomBar = actions();
        action(bottomBar, "View hotels and rooms", true, () -> {
            int id = selectedId(table, "destination");
            StringBuilder details = new StringBuilder();
            Destination dest = destinations.find(id);
            details.append(dest.name).append("\n").append(dest.description).append("\n\n");
            for (Hotel h : hotels.forDestination(id)) {
                details.append(h.name).append(" (#").append(h.id).append(") - ").append(h.location).append("\n");
                for (Room room : hotels.forHotel(h.id)) {
                    details.append("    Room #").append(room.id).append(" | ").append(room.type)
                            .append(" | EGP ").append(String.format("%.2f", room.pricePerNight))
                            .append("/night | ").append(room.enabled ? "Listed" : "Disabled").append("\n");
                }
            }
            JTextArea text = new JTextArea(details.toString(), 17, 60);
            text.setEditable(false);
            text.setCaretPosition(0);
            JOptionPane.showMessageDialog(this, new JScrollPane(text), "Destination details", JOptionPane.INFORMATION_MESSAGE);
        });
        addLeft(page, bottomBar);
        return wrap(page);
    }

    private JScrollPane tripPage() {
        JPanel page = page("My Trips", "Choose a destination, set travel dates, and organize your activities.");
        if (currentUser == null || adminMode) {
            addLeft(page, new JLabel("Please log in as a traveler from the Account tab to manage trips."));
            return wrap(page);
        }
        List<Trip> userTrips = trips.forTraveler(currentUser.id);
        Object[][] rows = new Object[userTrips.size()][];
        for (int i = 0; i < userTrips.size(); i++) {
            Trip t = userTrips.get(i);
            rows[i] = new Object[]{t.id, destinations.find(t.destinationId).name, t.startDate, t.endDate, t.activities.size()};
        }
        JTable table = table(new String[]{"Trip ID", "Destination", "Start", "End", "Activities"}, rows);
        JPanel bar = actions();
        action(bar, "Create trip", true, () -> {
            requireUser();
            Destination dest = choose("Choose a destination", destinations.getAll());
            LocalDate start = date("Start date", LocalDate.now().plusDays(1));
            LocalDate end = date("End date", start.plusDays(3));
            Trip trip = trips.create(currentUser.id, dest.id, start, end);
            info("Trip #" + trip.id + " created successfully.");
        });
        action(bar, "Edit dates", true, () -> {
            Trip t = trips.findOwned(selectedId(table, "trip"), currentUser.id);
            trips.editDates(t.id, currentUser.id, date("New start date", t.startDate), date("New end date", t.endDate));
        });
        action(bar, "Delete trip", true, () -> {
            int id = selectedId(table, "trip");
            if (confirm("Delete trip #" + id + " and its planned activities?")) trips.delete(id, currentUser.id);
        });
        addLeft(page, bar);
        page.add(Box.createVerticalStrut(12));
        addTable(page, table);
        page.add(Box.createVerticalStrut(12));
        JPanel activityBar = actions();
        action(activityBar, "View activities", true, () -> {
            Trip trip = trips.findOwned(selectedId(table, "trip"), currentUser.id);
            StringBuilder text = new StringBuilder("Activities for trip #" + trip.id + ":\n\n");
            for (Activity activity : trip.activities) text.append("#").append(activity.id).append("  ").append(activity).append("\n");
            if (trip.activities.isEmpty()) text.append("No activities yet.");
            info(text.toString());
        });
        action(activityBar, "Add activity", true, () -> {
            Trip trip = trips.findOwned(selectedId(table, "trip"), currentUser.id);
            String name = required("Activity name", "");
            LocalDate day = date("Activity date", trip.startDate);
            trips.addActivity(trip.id, currentUser.id, name, day);
        });
        action(activityBar, "Edit activity", true, () -> {
            Trip trip = trips.findOwned(selectedId(table, "trip"), currentUser.id);
            Activity activity = choose("Select activity to edit", trip.activities);
            String name = required("Activity name", activity.name);
            LocalDate day = date("Activity date", activity.date);
            if (day.isBefore(trip.startDate) || day.isAfter(trip.endDate))
                throw new IllegalArgumentException("Activity must be within the trip dates.");
            // Activities are editable model values in this starter version.
            // If TripService later adds editActivity(), move this update there.
            activity.name = name;
            activity.date = day;
        });
        action(activityBar, "Remove activity", true, () -> {
            Trip trip = trips.findOwned(selectedId(table, "trip"), currentUser.id);
            Activity activity = choose("Select activity to remove", trip.activities);
            if (confirm("Remove activity: " + activity.name + "?"))
                trips.removeActivity(trip.id, currentUser.id, activity.id);
        });
        addLeft(page, activityBar);
        return wrap(page);
    }

    private JScrollPane bookingPage() {
        JPanel page = page("My Bookings", "Reserve a hotel room and manage your reservations. No payment is collected.");
        if (currentUser == null || adminMode) {
            addLeft(page, new JLabel("Please log in as a traveler from the Account tab to manage bookings."));
            return wrap(page);
        }
        List<Booking> userBookings = bookings.forTraveler(currentUser.id);
        Object[][] rows = new Object[userBookings.size()][];
        for (int i = 0; i < userBookings.size(); i++) {
            Booking b = userBookings.get(i);
            // A historical canceled booking can outlive its room listing.
            String hotelName = "Removed hotel";
            String roomName = "Room #" + b.roomId;
            String totalText = "Not available";
            try {
                Room room = hotels.room(b.roomId);
                Hotel hotel = hotels.hotel(room.hotelId);
                hotelName = hotel.name;
                roomName = room.type + " (#" + room.id + ")";
                double total = room.pricePerNight * ChronoUnit.DAYS.between(b.checkIn, b.checkOut);
                totalText = String.format("EGP %.2f", total);
            } catch (IllegalArgumentException ignored) { }
            rows[i] = new Object[]{b.id, hotelName, roomName, b.checkIn, b.checkOut, b.status, totalText};
        }
        JTable table = table(new String[]{"Booking ID", "Hotel", "Room", "Check-in", "Check-out", "Status", "Estimated total"}, rows);
        JPanel bar = actions();
        action(bar, "Book a room", true, () -> {
            requireUser();
            Destination destination = choose("Choose destination", destinations.getAll());
            Hotel hotel = choose("Choose hotel", hotels.forDestination(destination.id));
            LocalDate checkIn = date("Check-in", LocalDate.now().plusDays(1));
            LocalDate checkOut = date("Check-out", checkIn.plusDays(2));
            Room room = choose("Available rooms for those dates", bookings.availableRooms(hotel.id, checkIn, checkOut));
            double total = room.pricePerNight * ChronoUnit.DAYS.between(checkIn, checkOut);
            if (!confirm("Confirm " + hotel.name + " - " + room.type + "?\n" + checkIn + " to " + checkOut
                    + "\nEstimated price: EGP " + String.format("%.2f", total) + "\n(No actual payment)")) return;
            Booking result = bookings.book(currentUser.id, room.id, checkIn, checkOut);
            info("Booking confirmed! Reference #" + result.id);
        });
        action(bar, "Cancel selected booking", true, () -> {
            int id = selectedId(table, "booking");
            Booking booking = bookings.findOwned(id, currentUser.id);
            if (confirm("Cancel booking #" + id + "?")) {
                bookings.cancel(booking.id, currentUser.id);
                info("Booking canceled.");
            }
        });
        addLeft(page, bar);
        page.add(Box.createVerticalStrut(12));
        addTable(page, table);
        return wrap(page);
    }

    private JScrollPane adminPage() {
        JPanel page = page("Admin Management", "Manage destinations, hotels, rooms, prices, and listings.");
        if (!adminMode) {
            addLeft(page, new JLabel("Admin access in this student project is a local demo mode, not production authentication."));
            page.add(Box.createVerticalStrut(10));
            JPanel bar = actions();
            action(bar, "Enter admin demo mode", true, () -> {
                String pin = System.getenv().getOrDefault("SW301_ADMIN_PIN", "1180");
                if (!pin.equals(password("Enter demo PIN"))) throw new IllegalArgumentException("Incorrect admin PIN.");
                adminMode = true;
                currentUser = null;
            });
            addLeft(page, bar);
            return wrap(page);
        }
        JPanel toolbar = actions();
        action(toolbar, "Leave admin", true, () -> adminMode = false);
        addLeft(page, toolbar);
        page.add(Box.createVerticalStrut(12));
        JPanel destinationBar = actions();
        action(destinationBar, "Add destination", true, () -> destinations.add(required("Destination name", ""), required("Description", "")));
        action(destinationBar, "Edit destination", true, () -> {
            Destination d = choose("Choose destination", destinations.getAll());
            destinations.edit(d.id, required("Destination name", d.name), required("Description", d.description));
        });
        action(destinationBar, "Remove destination", true, () -> {
            Destination d = choose("Choose destination", destinations.getAll());
            if (confirm("Remove destination " + d.name + "?")) destinations.remove(d.id);
        });
        addLeft(page, new JLabel("Destinations"));
        addLeft(page, destinationBar);
        page.add(Box.createVerticalStrut(14));
        JPanel hotelBar = actions();
        action(hotelBar, "Add hotel", true, () -> {
            Destination d = choose("Choose destination", destinations.getAll());
            hotels.addHotel(d.id, required("Hotel name", ""), required("Location", ""));
        });
        action(hotelBar, "Edit hotel", true, () -> {
            Hotel h = choose("Choose hotel", data.hotels);
            hotels.editHotel(h.id, required("Hotel name", h.name), required("Location", h.location));
        });
        action(hotelBar, "Remove hotel", true, () -> {
            Hotel h = choose("Choose hotel", data.hotels);
            if (confirm("Remove " + h.name + "?")) hotels.removeHotel(h.id);
        });
        addLeft(page, new JLabel("Hotels"));
        addLeft(page, hotelBar);
        page.add(Box.createVerticalStrut(14));
        JPanel roomBar = actions();
        action(roomBar, "Add room", true, () -> {
            Hotel h = choose("Choose hotel", data.hotels);
            hotels.addRoom(h.id, required("Room type", "Single"), money("Nightly price (EGP)", 800));
        });
        action(roomBar, "Update room", true, () -> {
            Room room = choose("Choose room", data.rooms);
            double price = money("Nightly price (EGP)", room.pricePerNight);
            int choice = JOptionPane.showConfirmDialog(this, "Keep room listed and available for bookings?",
                    "Room listing", JOptionPane.YES_NO_CANCEL_OPTION);
            if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) throw new CanceledAction();
            hotels.updateRoom(room.id, price, choice == JOptionPane.YES_OPTION);
        });
        action(roomBar, "Remove room", true, () -> {
            Room room = choose("Choose room", data.rooms);
            if (confirm("Remove room #" + room.id + "?")) hotels.removeRoom(room.id);
        });
        addLeft(page, new JLabel("Rooms"));
        addLeft(page, roomBar);
        page.add(Box.createVerticalStrut(18));
        Object[][] rows = new Object[data.rooms.size()][];
        for (int i = 0; i < data.rooms.size(); i++) {
            Room r = data.rooms.get(i);
            rows[i] = new Object[]{r.id, hotels.hotel(r.hotelId).name, r.type,
                    String.format("EGP %.2f", r.pricePerNight), r.enabled ? "Listed" : "Disabled"};
        }
        addTable(page, table(new String[]{"Room ID", "Hotel", "Type", "Price per night", "Status"}, rows));
        return wrap(page);
    }
}
