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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.border.EmptyBorder;

/** Team 118 desktop interface. Owner: Shehab. Uses existing team service APIs. */
public class MainWindow extends JFrame {
    private static final Color NAVY = new Color(17, 32, 57);
    private static final Color SIDEBAR = new Color(17, 32, 57);
    private static final Color ACCENT = new Color(24, 175, 156);
    private static final Color BORDER = new Color(221, 229, 239);
    private static final Color BLUE = new Color(35, 101, 191);
    private static final Color BACKGROUND = new Color(243, 247, 251);
    private static final Color MUTED = new Color(92, 105, 122);
    private final DataStore data;
    private final AccountService accounts;
    private final DestinationService destinations;
    private final TripService trips;
    private final HotelService hotels;
    private final BookingService bookings;
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel sessionLabel = new JLabel("Guest");
    private final JButton[] navButtons = new JButton[6];
    private final JLabel sidebarUser = new JLabel("GUEST SESSION");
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
        setSize(1250, 820);
        setMinimumSize(new Dimension(980, 650));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        // A fixed sidebar makes navigating the desktop application straightforward.
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(234, 0));
        sidebar.setBackground(SIDEBAR);
        sidebar.setBorder(new EmptyBorder(26, 15, 18, 15));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel("N O M A D");
        logo.setFont(new Font("SansSerif", Font.BOLD, 25));
        logo.setForeground(Color.WHITE);
        addLeft(brand, logo);
        JLabel brandSub = new JLabel("TRAVEL  /  TEAM 118");
        brandSub.setFont(new Font("SansSerif", Font.BOLD, 10));
        brandSub.setForeground(new Color(151, 178, 203));
        addLeft(brand, brandSub);
        brand.add(Box.createVerticalStrut(42));
        JLabel menuLabel = new JLabel("WORKSPACE");
        menuLabel.setForeground(new Color(124, 150, 179));
        menuLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        addLeft(brand, menuLabel);
        brand.add(Box.createVerticalStrut(12));
        String[] labels = {"Overview", "Account", "Destinations", "My Trips", "My Bookings", "Admin"};
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            JButton button = new JButton(labels[i]);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setBorder(new EmptyBorder(13, 17, 13, 12));
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 47));
            button.setFont(new Font("SansSerif", Font.BOLD, 13));
            button.setFocusPainted(false);
            button.setContentAreaFilled(true);
            button.setOpaque(true);
            button.setBorderPainted(false);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.addActionListener(e -> tabs.setSelectedIndex(index));
            navButtons[i] = button;
            addLeft(brand, button);
            brand.add(Box.createVerticalStrut(6));
        }
        sidebar.add(brand, BorderLayout.NORTH);
        JPanel sideFoot = new JPanel();
        sideFoot.setLayout(new BoxLayout(sideFoot, BoxLayout.Y_AXIS));
        sideFoot.setOpaque(false);
        sidebarUser.setForeground(new Color(170, 194, 218));
        sidebarUser.setFont(new Font("SansSerif", Font.BOLD, 11));
        addLeft(sideFoot, sidebarUser);
        sideFoot.add(Box.createVerticalStrut(9));
        JLabel course = new JLabel("SW301  •  JAVA 21");
        course.setForeground(new Color(111, 143, 175));
        course.setFont(new Font("SansSerif", Font.PLAIN, 11));
        addLeft(sideFoot, course);
        sidebar.add(sideFoot, BorderLayout.SOUTH);
        add(sidebar, BorderLayout.WEST);

        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(BACKGROUND);
        JPanel top = new JPanel(new BorderLayout(12, 5));
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
            new EmptyBorder(17, 30, 17, 30)));
        JLabel title = new JLabel("TRAVEL PLANNING & BOOKING");
        title.setForeground(NAVY);
        title.setFont(new Font("SansSerif", Font.BOLD, 13));
        top.add(title, BorderLayout.WEST);
        sessionLabel.setForeground(MUTED);
        sessionLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        top.add(sessionLabel, BorderLayout.EAST);
        mainArea.add(top, BorderLayout.NORTH);
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override protected int calculateTabAreaHeight(int placement, int runCount, int maxTabHeight) { return 0; }
            @Override protected void paintTabArea(Graphics g, int placement, int selectedIndex) { }
        });
        tabs.setBackground(BACKGROUND);
        tabs.addChangeListener(e -> updateNavigation());
        mainArea.add(tabs, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
            new EmptyBorder(9, 28, 9, 28)));
        JLabel bottom = new JLabel("TEAM 118   •   LOCAL DESKTOP DEMO   •   NO REAL PAYMENTS");
        bottom.setFont(new Font("SansSerif", Font.PLAIN, 10));
        bottom.setForeground(MUTED);
        footer.add(bottom, BorderLayout.WEST);
        mainArea.add(footer, BorderLayout.SOUTH);
        add(mainArea, BorderLayout.CENTER);
        refresh();
    }

    private void updateNavigation() {
        int selected = tabs.getSelectedIndex();
        for (int i = 0; i < navButtons.length; i++) {
            JButton b = navButtons[i];
            if (b == null) continue;
            boolean active = selected == i;
            b.setBackground(active ? new Color(37, 65, 94) : SIDEBAR);
            b.setForeground(active ? Color.WHITE : new Color(184, 202, 221));
        }
    }

    private JPanel page(String heading, String subtitle) {
        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(BACKGROUND);
        page.setBorder(BorderFactory.createEmptyBorder(29, 32, 32, 32));
        JLabel eyebrow = new JLabel("YOUR TRAVEL WORKSPACE  /  TEAM 118");
        eyebrow.setForeground(ACCENT);
        eyebrow.setFont(new Font("SansSerif", Font.BOLD, 11));
        addLeft(page, eyebrow);
        page.add(Box.createVerticalStrut(9));
        JLabel headingLabel = new JLabel(heading);
        headingLabel.setForeground(NAVY);
        headingLabel.setFont(new Font("SansSerif", Font.BOLD, 29));
        addLeft(page, headingLabel);
        page.add(Box.createVerticalStrut(5));
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setForeground(MUTED);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        addLeft(page, subtitleLabel);
        page.add(Box.createVerticalStrut(23));
        return page;
    }

    private JPanel panelCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1), new EmptyBorder(18, 20, 18, 20)));
        return card;
    }

    private JPanel metric(String label, String value, String hint) {
        JPanel card = panelCard();
        card.setPreferredSize(new Dimension(215, 116));
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Color.WHITE);
        JLabel name = new JLabel(label.toUpperCase());
        name.setForeground(MUTED);
        name.setFont(new Font("SansSerif", Font.BOLD, 11));
        addLeft(inner, name);
        inner.add(Box.createVerticalStrut(8));
        JLabel number = new JLabel(value);
        number.setForeground(NAVY);
        number.setFont(new Font("SansSerif", Font.BOLD, 30));
        addLeft(inner, number);
        inner.add(Box.createVerticalStrut(5));
        JLabel sub = new JLabel(hint);
        sub.setForeground(ACCENT);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        addLeft(inner, sub);
        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    private JScrollPane overviewPage() {
        JPanel page = page("Where to next?", "Plan memorable trips, find places to stay, and keep every detail together.");
        JPanel hero = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(30, 88, 133), getWidth(), getHeight(), new Color(26, 164, 147)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillOval(getWidth() - 185, -90, 340, 340);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        hero.setOpaque(false);
        hero.setBorder(new EmptyBorder(27, 30, 27, 30));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));
        JLabel welcome = new JLabel(currentUser == null ? "YOUR NEXT ADVENTURE STARTS HERE" : "WELCOME BACK, " + currentUser.name.toUpperCase());
        welcome.setFont(new Font("SansSerif", Font.BOLD, 20));
        welcome.setForeground(Color.WHITE);
        addLeft(heroText, welcome);
        heroText.add(Box.createVerticalStrut(10));
        JLabel message = new JLabel("Explore destinations, create plans and manage reservations in one place.");
        message.setForeground(new Color(229, 246, 247));
        message.setFont(new Font("SansSerif", Font.PLAIN, 12));
        addLeft(heroText, message);
        hero.add(heroText, BorderLayout.CENTER);
        addLeft(page, hero);
        page.add(Box.createVerticalStrut(22));
        JLabel section = new JLabel("AT A GLANCE");
        section.setForeground(NAVY);
        section.setFont(new Font("SansSerif", Font.BOLD, 13));
        addLeft(page, section);
        page.add(Box.createVerticalStrut(13));
        int personalTrips = currentUser == null ? 0 : trips.forTraveler(currentUser.id).size();
        long activeBookings = currentUser == null ? 0 : bookings.forTraveler(currentUser.id).stream().filter(b -> "CONFIRMED".equals(b.status)).count();
        JPanel numbers = new JPanel(new GridLayout(1, 3, 14, 0));
        numbers.setOpaque(false);
        numbers.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        numbers.add(metric("Destinations", String.valueOf(destinations.getAll().size()), "Places to explore"));
        numbers.add(metric("Your trips", String.valueOf(personalTrips), "Saved plans"));
        numbers.add(metric("Bookings", String.valueOf(activeBookings), "Active reservations"));
        addLeft(page, numbers);
        page.add(Box.createVerticalStrut(25));
        JLabel quick = new JLabel("QUICK ACTIONS");
        quick.setForeground(NAVY);
        quick.setFont(new Font("SansSerif", Font.BOLD, 13));
        addLeft(page, quick);
        page.add(Box.createVerticalStrut(11));
        JPanel shortcuts = actions();
        action(shortcuts, "Explore destinations", true, () -> tabs.setSelectedIndex(2));
        action(shortcuts, "Plan a trip", true, () -> tabs.setSelectedIndex(3));
        action(shortcuts, "Manage bookings", true, () -> tabs.setSelectedIndex(4));
        addLeft(page, shortcuts);
        return wrap(page);
    }

    private void addLeft(JPanel container, JComponent item) {
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(item);
    }

    private JPanel actions() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 9));
        bar.setBackground(Color.WHITE);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1), new EmptyBorder(5, 9, 5, 9)));
        return bar;
    }

    private void action(JPanel bar, String label, boolean enabled, Runnable operation) {
        JButton button = new JButton(label);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(BLUE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setBorder(new EmptyBorder(11, 15, 11, 15));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
        table.setRowHeight(43);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(237, 241, 247));
        table.setSelectionBackground(new Color(217, 242, 237));
        table.setSelectionForeground(NAVY);
        table.setBackground(Color.WHITE);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setIntercellSpacing(new Dimension(10, 0));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(235, 242, 249));
        table.getTableHeader().setForeground(NAVY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 43));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                     boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!selected) { setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 251, 253)); setForeground(NAVY); }
                return this;
            }
        });
        table.setAutoCreateRowSorter(true);
        return table;
    }

    private void addTable(JPanel page, JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.setPreferredSize(new Dimension(900, 355));
        scroll.getViewport().setBackground(Color.WHITE);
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
        tabs.addTab("Overview", overviewPage());
        tabs.addTab("Account", accountPage());
        tabs.addTab("Destinations", destinationPage());
        tabs.addTab("My Trips", tripPage());
        tabs.addTab("My Bookings", bookingPage());
        tabs.addTab("Admin", adminPage());
        if (selected >= 0) tabs.setSelectedIndex(Math.min(selected, tabs.getTabCount() - 1));
        sidebarUser.setText(adminMode ? "ADMIN DEMO" : currentUser == null ? "GUEST SESSION" : currentUser.name.toUpperCase());
        updateNavigation();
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
