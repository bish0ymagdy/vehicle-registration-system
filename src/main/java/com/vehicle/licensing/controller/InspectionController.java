package com.vehicle.licensing.controller;

import com.vehicle.licensing.dto.inspectionDto.InspectionRequest;
import com.vehicle.licensing.dto.inspectionDto.InspectionResponse;
import com.vehicle.licensing.dto.inspectionDto.UpcomingInspectionResponse;
import com.vehicle.licensing.model.User;
import com.vehicle.licensing.service.InspectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inspections")
@RequiredArgsConstructor
public class InspectionController {

    private final InspectionService inspectionService;

    @PostMapping("/{vehicleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InspectionResponse> addInspection(@PathVariable Long vehicleId,
                                                            @Valid @RequestBody InspectionRequest request,
                                                            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inspectionService.addInspection(vehicleId, request, currentUser));
    }

    // Admin: vehicles needing inspection soon. GET /inspections/upcoming?days=30
    @GetMapping("/upcoming")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UpcomingInspectionResponse>> getUpcoming(
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(inspectionService.getUpcomingInspections(days));
    }

    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<List<InspectionResponse>> getByVehicle(@PathVariable Long vehicleId,
                                                                 @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(inspectionService.getInspectionsByVehicle(vehicleId, currentUser));
    }
}
