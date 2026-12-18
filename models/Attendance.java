package models;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single attendance shift record (Time-In and Time-Out) for a Personnel member.
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class Attendance {

    private int id;
    private String employeeNumber;
    private LocalDate logDate;
    private String session; // e.g., "FULL_DAY", "MORNING", "AFTERNOON"
    private LocalTime timeIn;
    private LocalTime timeOut;
    private String status;  // e.g., "Timed In", "Completed"
    private String remarks;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Constructor for creating a new Time-In record (timeOut starts as null).
     *
     * @param employeeNumber employee identifier (e.g., "EMP-2026-001")
     * @param logDate        date of the shift
     * @param session        shift session label ("FULL_DAY", "MORNING", "AFTERNOON")
     * @param timeIn         clock-in timestamp
     * @param remarks        optional remarks
     */
    public Attendance(String employeeNumber, LocalDate logDate, String session, LocalTime timeIn, String remarks) {
        this.employeeNumber = employeeNumber;
        this.logDate = logDate;
        this.session = session;
        this.timeIn = timeIn;
        this.timeOut = null;
        this.status = "Timed In";
        this.remarks = remarks;
    }

    /**
     * Full constructor used when loading an existing attendance record from the database.
     */
    public Attendance(
            int id,
            String employeeNumber,
            LocalDate logDate,
            String session,
            LocalTime timeIn,
            LocalTime timeOut,
            String status,
            String remarks) {
        this.id = id;
        this.employeeNumber = employeeNumber;
        this.logDate = logDate;
        this.session = session;
        this.timeIn = timeIn;
        this.timeOut = timeOut;
        this.status = status;
        this.remarks = remarks;
    }

    /**
     * Records the clock-out time and updates status to Completed.
     *
     * @param timeOut clock-out timestamp
     */
    public void recordTimeOut(LocalTime timeOut) {
        this.timeOut = timeOut;
        this.status = "Completed";
    }

    /**
     * Calculates formatted duration worked (HH:mm:ss), or "In Progress" if not yet timed out.
     *
     * @return formatted duration string
     */
    public String getFormattedDuration() {
        if (timeIn == null || timeOut == null) {
            return "In Progress";
        }
        Duration d = Duration.between(timeIn, timeOut);
        long hours = d.toHours();
        long minutes = d.toMinutesPart();
        long seconds = d.toSecondsPart();
        return String.format("%02dh %02dm %02ds", hours, minutes, seconds);
    }

    public String getFormattedTimeIn() {
        return timeIn != null ? timeIn.format(TIME_FMT) : "";
    }

    public String getFormattedTimeOut() {
        return timeOut != null ? timeOut.format(TIME_FMT) : "---";
    }

    // Getters
    public int getId() { return id; }
    public String getEmployeeNumber() { return employeeNumber; }
    public LocalDate getLogDate() { return logDate; }
    public String getSession() { return session; }
    public LocalTime getTimeIn() { return timeIn; }
    public LocalTime getTimeOut() { return timeOut; }
    public String getStatus() { return status; }
    public String getRemarks() { return remarks; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setEmployeeNumber(String employeeNumber) { this.employeeNumber = employeeNumber; }
    public void setLogDate(LocalDate logDate) { this.logDate = logDate; }
    public void setSession(String session) { this.session = session; }
    public void setTimeIn(LocalTime timeIn) { this.timeIn = timeIn; }
    public void setTimeOut(LocalTime timeOut) { this.timeOut = timeOut; }
    public void setStatus(String status) { this.status = status; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}