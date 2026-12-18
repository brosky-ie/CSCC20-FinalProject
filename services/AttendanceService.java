package services;

import dao.AttendanceDAO;
import dao.PersonnelDAO;
import models.Attendance;
import models.Personnel;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Handles business rules for Time-In, Time-Out, shift policy switching, and CSV export.
 */
public class AttendanceService {

    private final AttendanceDAO attendanceDAO;
    private final PersonnelDAO personnelDAO;
    private ShiftPolicy shiftPolicy;

    public AttendanceService(ShiftPolicy shiftPolicy) {
        this.attendanceDAO = new AttendanceDAO();
        this.personnelDAO = new PersonnelDAO();
        this.shiftPolicy = shiftPolicy;
    }

    public void setShiftPolicy(ShiftPolicy shiftPolicy) {
        this.shiftPolicy = shiftPolicy;
    }

    public ShiftPolicy getShiftPolicy() {
        return this.shiftPolicy;
    }

    /**
     * Records a Time-In for the given employee using the active ShiftPolicy.
     *
     * @return status message describing success or why the punch was blocked
     */
    public String timeIn(String employeeNumber, String remarks) throws SQLException {
        Personnel person = personnelDAO.getByEmployeeNumber(employeeNumber);
        if (person == null) {
            return "Error: Employee '" + employeeNumber + "' not found.";
        }
        if (!person.getIsActive()) {
            return "Error: Employee '" + employeeNumber + "' is inactive.";
        }

        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        Attendance[] todaysLogs = attendanceDAO.getByEmployeeAndDate(employeeNumber, today);
        String validationError = shiftPolicy.validateTimeIn(todaysLogs, now);
        if (validationError != null) {
            return validationError;
        }

        String session = shiftPolicy.resolveSessionLabel(todaysLogs, now);
        Attendance newLog = new Attendance(employeeNumber, today, session, now, remarks);

        if (attendanceDAO.insert(newLog)) {
            return "Timed IN: " + person.getFullName() + " (" + session + ") at " + newLog.getFormattedTimeIn();
        }
        return "Failed to save Time-In record.";
    }

    /**
     * Records a Time-Out for the employee's currently open shift today.
     */
    public String timeOut(String employeeNumber) throws SQLException {
        Personnel person = personnelDAO.getByEmployeeNumber(employeeNumber);
        if (person == null) {
            return "Error: Employee '" + employeeNumber + "' not found.";
        }

        LocalDate today = LocalDate.now();
        Attendance openShift = attendanceDAO.findOpenShift(employeeNumber, today);
        if (openShift == null) {
            return "No active Time-In found today for " + person.getFullName() + ".";
        }

        openShift.recordTimeOut(LocalTime.now());
        if (attendanceDAO.update(openShift)) {
            return "Timed OUT: " + person.getFullName() + " (" + openShift.getSession() + ") at "
                    + openShift.getFormattedTimeOut() + " | Duration: " + openShift.getFormattedDuration();
        }
        return "Failed to update Time-Out record.";
    }

    public Attendance[] getTodaysAttendance() throws SQLException {
        return attendanceDAO.getByDate(LocalDate.now());
    }

    public Attendance[] getEmployeeHistory(String employeeNumber) throws SQLException {
        return attendanceDAO.getByEmployeeNumber(employeeNumber);
    }

    public Attendance[] getAllAttendance() throws SQLException {
        return attendanceDAO.getAll();
    }

    /**
     * Exports the given attendance records to a CSV file without deleting database records.
     */
    public void exportToCsv(Attendance[] records, String filePath) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("ID,Employee Number,Date,Session,Time In,Time Out,Duration,Status,Remarks");
            for (Attendance a : records) {
                writer.printf("%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                        a.getId(),
                        a.getEmployeeNumber(),
                        a.getLogDate(),
                        a.getSession(),
                        a.getFormattedTimeIn(),
                        a.getFormattedTimeOut(),
                        a.getFormattedDuration(),
                        a.getStatus(),
                        a.getRemarks() != null ? a.getRemarks().replace("\"", "\"\"") : ""
                );
            }
        }
    }
}