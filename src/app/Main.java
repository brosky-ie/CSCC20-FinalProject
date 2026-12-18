package app;

import database.DatabaseConnection;
import database.DatabaseInitializer;
import ui.AttendanceFrame;

import javax.swing.SwingUtilities;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Main entry point for the HRIS application.
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class Main {

    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            DatabaseInitializer.initialize(conn);
        } catch (SQLException e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
            return;
        }

        SwingUtilities.invokeLater(() -> {
            AttendanceFrame frame = new AttendanceFrame();
            frame.setVisible(true);
        });
    }
}