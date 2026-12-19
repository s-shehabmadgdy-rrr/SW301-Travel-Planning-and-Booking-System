package com.team118.travel;

import com.team118.travel.service.*;
import com.team118.travel.ui.MainWindow;
import java.nio.file.Paths;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) { }
        DataStore data = DataStore.load(Paths.get("data", "travel.ser"));
        if (DemoSeeder.seedIfNeeded(data)) data.save(Paths.get("data", "travel.ser"));
        SwingUtilities.invokeLater(() -> new MainWindow(data).setVisible(true));
    }
}
