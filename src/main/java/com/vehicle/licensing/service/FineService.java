package com.vehicle.licensing.service;

import com.vehicle.licensing.dto.fineDto.FineRequest;
import com.vehicle.licensing.dto.fineDto.FineResponse;
import com.vehicle.licensing.model.Fine;
import com.vehicle.licensing.model.User;
import com.vehicle.licensing.model.Vehicle;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface FineService {

    // admin: issue a manual fine for a vehicle
    FineResponse createFine(FineRequest request);

    /**
     * Single place where a fine is created. Used by createFine and, later, by LicenseService
     * for automatic late-renewal fines. Pass issuedAt = null to use the current time.
     */
    FineResponse issueFine(Vehicle vehicle, BigDecimal amount, String reason, LocalDateTime issuedAt);

    // owner or admin: all fines of an owner, newest first, optionally filtered by status
    List<FineResponse> getFinesByOwner(Long ownerId, Fine.FineStatus status, User currentUser);

    // owner or admin: mark a PENDING fine as paid
    FineResponse payFine(Long fineId, User currentUser);
}
