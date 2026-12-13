package com.vehicle.licensing.controller;

import com.vehicle.licensing.dto.vehicleDto.VehicleRequest;
import com.vehicle.licensing.dto.vehicleDto.VehicleResponse;
import com.vehicle.licensing.model.User;
import com.vehicle.licensing.model.Vehicle;
import com.vehicle.licensing.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vehicles")
@RequiredArgsConstructor
public class VehicleController {
    private final VehicleService vehicleService;

    // Any logged-in user (for themselves) or an admin (for anyone). Starts as PENDING.
    @PostMapping("/register")
    public ResponseEntity<VehicleResponse> register(@Valid @RequestBody VehicleRequest request,
                                                    @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vehicleService.registerVehicle(request, currentUser));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getById(@PathVariable Long id,
                                                   @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(vehicleService.getVehicleById(id, currentUser));
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<VehicleResponse>> getByOwner(@PathVariable Long ownerId,
                                                            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(vehicleService.getVehiclesByOwner(ownerId, currentUser));
    }

    // Admin: list all vehicles, optionally filtered, e.g. GET /vehicles?status=PENDING
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<VehicleResponse>> getAll(
            @RequestParam(required = false) Vehicle.VehicleStatus status) {
        return ResponseEntity.ok(vehicleService.getAllVehicles(status));
    }

    // Admin: approve. Optionally assign the plate number: PUT /vehicles/5/approve?plateNumber=ABC-1234
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VehicleResponse> approve(@PathVariable Long id,
                                                   @RequestParam(required = false) String plateNumber) {
        return ResponseEntity.ok(vehicleService.approveVehicle(id, plateNumber));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VehicleResponse> reject(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.rejectVehicle(id));
    }
}
