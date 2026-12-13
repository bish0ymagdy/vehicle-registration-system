package com.vehicle.licensing.controller;

import com.vehicle.licensing.dto.licenseDto.LicenseResponse;
import com.vehicle.licensing.model.User;
import com.vehicle.licensing.service.LicenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/licenses")
@RequiredArgsConstructor
public class LicenseController {

    private final LicenseService licenseService;

    // Owner or admin: first call issues the license, later calls renew it
    @PostMapping("/renew/{vehicleId}")
    public ResponseEntity<LicenseResponse> renew(@PathVariable Long vehicleId,
                                                 @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(licenseService.renewLicense(vehicleId, currentUser));
    }

    // Admin: licenses already expired
    @GetMapping("/expired")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<LicenseResponse>> getExpired() {
        return ResponseEntity.ok(licenseService.getExpiredLicenses());
    }

    // Admin: licenses expiring soon. GET /licenses/expiring?days=30
    @GetMapping("/expiring")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<LicenseResponse>> getExpiring(@RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(licenseService.getExpiringLicenses(days));
    }

    // Owner or admin: the license of one vehicle
    @GetMapping("/{vehicleId}")
    public ResponseEntity<LicenseResponse> getByVehicle(@PathVariable Long vehicleId,
                                                        @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(licenseService.getLicenseByVehicle(vehicleId, currentUser));
    }
}
