package com.vehicle.licensing.dto.fineDto;

import com.vehicle.licensing.model.Fine;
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
public class FineResponse {
    private Long id;
    private BigDecimal amount;
    private String reason;
    private Fine.FineStatus status;
    private LocalDateTime issuedAt;
    private LocalDateTime paidAt; // Null: until the fine is paid
    private Long vehicleId;
    private String plateNumber;
    private Long userId;
    private String userEmail;
    private LocalDateTime createdAt;
}
