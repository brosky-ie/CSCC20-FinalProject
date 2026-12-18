package services;

import models.Attendance;
import java.time.LocalTime;

/**
 * Defines rules for validating and labeling Time-In shifts.
 */
public interface ShiftPolicy {
    String getPolicyName();
    String validateTimeIn(Attendance[] todaysLogs, LocalTime now);
    String resolveSessionLabel(Attendance[] todaysLogs, LocalTime now);
}