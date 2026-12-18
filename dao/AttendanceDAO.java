package dao;

import database.DatabaseConnection;
import models.Attendance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for performing CRUD operations on the attendance table.
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class AttendanceDAO {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Inserts a new Time-In record into the database.
     */
    public boolean insert(Attendance attendance) throws SQLException {
        String sql = """
            INSERT INTO attendance (
                employee_number, log_date, session, time_in, time_out, status, remarks
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, attendance.getEmployeeNumber());
            stmt.setString(2, attendance.getLogDate().toString());
            stmt.setString(3, attendance.getSession());
            stmt.setString(4, attendance.getTimeIn().format(TIME_FMT));

            if (attendance.getTimeOut() != null) {
                stmt.setString(5, attendance.getTimeOut().format(TIME_FMT));
            } else {
                stmt.setNull(5, java.sql.Types.VARCHAR);
            }

            stmt.setString(6, attendance.getStatus());
            stmt.setString(7, attendance.getRemarks());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        attendance.setId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    /**
     * Updates an existing attendance record (used when recording Time-Out).
     */
    public boolean update(Attendance attendance) throws SQLException {
        String sql = """
            UPDATE attendance SET
                time_out = ?,
                status = ?,
                remarks = ?
            WHERE id = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (attendance.getTimeOut() != null) {
                stmt.setString(1, attendance.getTimeOut().format(TIME_FMT));
            } else {
                stmt.setNull(1, java.sql.Types.VARCHAR);
            }
            stmt.setString(2, attendance.getStatus());
            stmt.setString(3, attendance.getRemarks());
            stmt.setInt(4, attendance.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Finds the currently open shift (time_out IS NULL) for an employee on a specific date.
     */
    public Attendance findOpenShift(String employeeNumber, LocalDate date) throws SQLException {
        String sql = """
            SELECT * FROM attendance
            WHERE employee_number = ? AND log_date = ? AND time_out IS NULL
            ORDER BY id DESC LIMIT 1
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, employeeNumber);
            stmt.setString(2, date.toString());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAttendance(rs);
                }
            }
        }
        return null;
    }

    /**
     * Retrieves all shifts for an employee on a specific date.
     */
    public Attendance[] getByEmployeeAndDate(String employeeNumber, LocalDate date) throws SQLException {
        String sql = """
            SELECT * FROM attendance
            WHERE employee_number = ? AND log_date = ?
            ORDER BY id ASC
        """;

        List<Attendance> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, employeeNumber);
            stmt.setString(2, date.toString());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAttendance(rs));
                }
            }
        }
        return list.toArray(new Attendance[0]);
    }

    /**
     * Retrieves all historical attendance records for a specific employee.
     */
    public Attendance[] getByEmployeeNumber(String employeeNumber) throws SQLException {
        String sql = """
            SELECT * FROM attendance
            WHERE employee_number = ?
            ORDER BY log_date DESC, id ASC
        """;

        List<Attendance> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, employeeNumber);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAttendance(rs));
                }
            }
        }
        return list.toArray(new Attendance[0]);
    }

    /**
     * Retrieves all attendance records for a specific date (used for the daily board).
     */
    public Attendance[] getByDate(LocalDate date) throws SQLException {
        String sql = """
            SELECT * FROM attendance
            WHERE log_date = ?
            ORDER BY id DESC
        """;

        List<Attendance> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, date.toString());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAttendance(rs));
                }
            }
        }
        return list.toArray(new Attendance[0]);
    }

    /**
     * Retrieves every attendance record in the database.
     */
    public Attendance[] getAll() throws SQLException {
        String sql = "SELECT * FROM attendance ORDER BY log_date DESC, id DESC";

        List<Attendance> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToAttendance(rs));
            }
        }
        return list.toArray(new Attendance[0]);
    }

    private Attendance mapResultSetToAttendance(ResultSet rs) throws SQLException {
        String timeOutStr = rs.getString("time_out");
        return new Attendance(
                rs.getInt("id"),
                rs.getString("employee_number"),
                LocalDate.parse(rs.getString("log_date")),
                rs.getString("session"),
                LocalTime.parse(rs.getString("time_in")),
                timeOutStr != null ? LocalTime.parse(timeOutStr) : null,
                rs.getString("status"),
                rs.getString("remarks")
        );
    }
}