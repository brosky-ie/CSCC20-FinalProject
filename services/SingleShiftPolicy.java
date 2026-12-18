package services;

import models.Attendance;
import java.time.LocalTime;

/**
 * Allows at most one shift per day per employee.
 */
public class SingleShiftPolicy implements ShiftPolicy {

    @Override
    public String getPolicyName() {
        return "Single Shift (1 per day)";
    }

    @Override
    public String validateTimeIn(Attendance[] todaysLogs, LocalTime now) {
        if (todaysLogs.length > 0) {
            if (todaysLogs[0].getTimeOut() == null) {
                return "Employee is already timed in today.";
            }
            return "Employee has already completed today's shift.";
        }
        return null; // Valid
    }

    @Override
    public String resolveSessionLabel(Attendance[] todaysLogs, LocalTime now) {
        return "FULL_DAY";
    }
}