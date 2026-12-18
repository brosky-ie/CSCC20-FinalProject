package database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Initializes the SQLite database schema for the Human Resource Information System (HRIS).
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.1
 */
public class DatabaseInitializer {

    /**
     * Initializes the database by creating the required tables and indexes, if they don't already exist.
     *
     * @param conn active SQLite connection
     * @throws SQLException if a database access error occurs
     */
    public static void initialize(Connection conn) throws SQLException {

        String createPersonnelTable = """
            CREATE TABLE IF NOT EXISTS personnel (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                employee_number TEXT NOT NULL UNIQUE,
                position TEXT NOT NULL,
                department TEXT NOT NULL,
                hire_date TEXT NOT NULL,
                employment_status TEXT NOT NULL,
                first_name TEXT NOT NULL,
                last_name TEXT NOT NULL,
                middle_name TEXT,
                suffix TEXT,
                prefix TEXT,
                sex TEXT NOT NULL,
                birth_date TEXT NOT NULL,
                civil_status TEXT NOT NULL,
                email TEXT,
                primary_contact_number TEXT NOT NULL,
                secondary_contact_number TEXT,
                address1 TEXT NOT NULL,
                address2 TEXT,
                city_municipality TEXT NOT NULL,
                sss_number TEXT,
                tin_number TEXT,
                philhealth_number TEXT,
                pagibig_number TEXT,
                government_id_number TEXT,
                emergency_contact_name TEXT,
                emergency_contact_relationship TEXT,
                emergency_contact_number TEXT,
                is_active INTEGER NOT NULL DEFAULT 1,
                last_active_date TEXT,
                notes TEXT,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP
            );
        """;

        String createAttendanceTable = """
            CREATE TABLE IF NOT EXISTS attendance (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                employee_number TEXT NOT NULL,
                log_date TEXT NOT NULL,
                session TEXT NOT NULL,
                time_in TEXT NOT NULL,
                time_out TEXT,
                status TEXT NOT NULL,
                remarks TEXT,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (employee_number) REFERENCES personnel(employee_number)
            );
        """;

        String createIndexes = """
            CREATE INDEX IF NOT EXISTS idx_personnel_employee_number ON personnel(employee_number);
            CREATE INDEX IF NOT EXISTS idx_personnel_department ON personnel(department);
            CREATE INDEX IF NOT EXISTS idx_personnel_last_name ON personnel(last_name);
            CREATE INDEX IF NOT EXISTS idx_attendance_employee_number ON attendance(employee_number);
            CREATE INDEX IF NOT EXISTS idx_attendance_log_date ON attendance(log_date);
        """;

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createPersonnelTable);
            stmt.execute(createAttendanceTable);
            stmt.execute(createIndexes);
            System.out.println("Database initialization successful: 'personnel' and 'attendance' tables verified.");
        }
    }

    /**
     * Drops existing tables and reinitializes the database schema.
     *
     * @param conn active SQLite connection
     * @throws SQLException if a database access error occurs
     */
    public static void resetDatabase(Connection conn) throws SQLException {
        String[] tables = { "attendance", "personnel" };

        try (Statement stmt = conn.createStatement()) {
            for (String table : tables) {
                stmt.executeUpdate("DROP TABLE IF EXISTS " + table);
            }
        }

        initialize(conn);
    }
}