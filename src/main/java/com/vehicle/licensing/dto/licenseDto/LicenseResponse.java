package com.vehicle.licensing.dto.licenseDto;

import com.vehicle.licensing.model.License;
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
public class LicenseResponse {
    private Long id;
    private String licenseNumber;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private License.LicenseStatus status;
    private Long vehicleId;
    private String plateNumber;
    private LocalDateTime createdAt;
}
