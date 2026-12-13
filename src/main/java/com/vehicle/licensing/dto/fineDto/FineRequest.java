package com.vehicle.licensing.dto.fineDto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FineRequest {
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Fine amount must be greater than zero")
    private BigDecimal amount;

    @NotBlank(message = "Reason is required")
    @Size(max = 255, message = "Reason must not exceed 255 characters")
    private String reason;

    @NotNull(message = "Issued timestamp is required")
    private LocalDateTime issuedAt;

    @NotNull(message = "Vehicle ID is required")
    private Long vehicleId;
}
