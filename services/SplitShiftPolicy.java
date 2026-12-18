package services;

import models.Attendance;
import java.time.LocalTime;

/**
 * Allows up to two shifts per day: Morning and Afternoon.
 */
public class SplitShiftPolicy implements ShiftPolicy {

    @Override
    public String getPolicyName() {
        return "Split Shift (Morning & Afternoon)";
    }

    @Override
    public String validateTimeIn(Attendance[] todaysLogs, LocalTime now) {
        for (Attendance log : todaysLogs) {
            if (log.getTimeOut() == null) {
                return "Please time out from the current " + log.getSession() + " shift first.";
            }
        }
        if (todaysLogs.length >= 2) {
            return "Maximum of 2 shifts (Morning & Afternoon) already recorded today.";
        }
        return null; // Valid
    }

    @Override
    public String resolveSessionLabel(Attendance[] todaysLogs, LocalTime now) {
        if (todaysLogs.length == 0) {
            return now.isBefore(LocalTime.NOON) ? "MORNING" : "AFTERNOON";
        }
        return "AFTERNOON";
    }
}