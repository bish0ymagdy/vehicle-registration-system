package com.vehicle.licensing.dto.inspectionDto;

import com.vehicle.licensing.model.Inspection;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InspectionRequest {
    @NotNull(message = "Inspection date is required")
    @PastOrPresent(message = "Inspection date cannot be in the future")
    private LocalDate inspectionDate;

    @NotNull(message = "Inspection result is required")
    private Inspection.InspectionResult result;

    private String notes;

    @Size(max = 100, message = "Inspector name must not exceed 100 characters")
    private String inspectorName;
}
