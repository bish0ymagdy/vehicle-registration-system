package com.vehicle.licensing.dto.inspectionDto;

import com.vehicle.licensing.model.Inspection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InspectionResponse {
    private Long id;
    private LocalDate inspectionDate;
    private Inspection.InspectionResult result;
    private String notes;
    private String inspectorName;
    private Long vehicleId;
    private String plateNumber;
    private LocalDateTime createdAt;
    private LocalDate nextDueDate; // Null: when the inspection FAILED
}
