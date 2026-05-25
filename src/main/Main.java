package main;

import database.DBConnection;
import gui.MainDashboard;

import javax.swing.*;
import java.awt.*;

/**
 * Main - Application entry point.
 * Sets look-and-feel, tests DB connection, and launches the dashboard.
 */
public class Main {

    public static void main(String[] args) {
        // Use system look and feel as base; our custom colors override it
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("Table.background",           new Color(30, 41, 59));
            UIManager.put("Table.foreground",           new Color(248, 250, 252));
            UIManager.put("TableHeader.background",     new Color(22, 33, 62));
            UIManager.put("TableHeader.foreground",     new Color(148, 163, 184));
            UIManager.put("ScrollPane.background",      new Color(30, 41, 59));
            UIManager.put("Viewport.background",        new Color(30, 41, 59));
            UIManager.put("ComboBox.background",        new Color(51, 65, 85));
            UIManager.put("ComboBox.foreground",        new Color(248, 250, 252));
            UIManager.put("ComboBox.selectionBackground", new Color(99, 102, 241));
            UIManager.put("ComboBox.selectionForeground", Color.WHITE);
            UIManager.put("OptionPane.background",      new Color(30, 41, 59));
            UIManager.put("Panel.background",           new Color(30, 41, 59));
            UIManager.put("OptionPane.messageForeground", new Color(248, 250, 252));
        } catch (Exception e) {
            System.err.println("L&F setup warning: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            boolean connected = false;
            try {
                DBConnection.getConnection();
                connected = true;
            } catch (Exception e) {
                // If standard connection fails, open our beautiful configuration wizard
                gui.DBConfigDialog configDialog = new gui.DBConfigDialog(null);
                configDialog.setVisible(true);
                if (configDialog.isSucceeded()) {
                    connected = true;
                }
            }

            if (connected) {
                MainDashboard dashboard = new MainDashboard();
                dashboard.setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}
