package com.vehicle.licensing.dto.inspectionDto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

// One vehicle that needs an inspection soon (or already should have had one).
@Data
@Builder
public class UpcomingInspectionResponse {
    private Long vehicleId;
    private String plateNumber;
    private String make;
    private String model;
    private LocalDate lastInspectionDate; // last PASSED inspection, null if never inspected
    private LocalDate nextDueDate;        // null if never inspected
    private DueStatus status;

    public enum DueStatus {
        NEVER_INSPECTED, // approved but no passed inspection on record
        OVERDUE,         // due date already passed
        DUE_SOON         // due within the requested number of days
    }
}
