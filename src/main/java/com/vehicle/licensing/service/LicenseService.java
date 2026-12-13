package com.vehicle.licensing.service;

import com.vehicle.licensing.dto.licenseDto.LicenseResponse;
import com.vehicle.licensing.model.User;

import java.util.List;

public interface LicenseService {

    // owner or admin: issue the first license, or renew the existing one (adds a fine if the renewal is late)
    LicenseResponse renewLicense(Long vehicleId, User currentUser);

    // owner or admin
    LicenseResponse getLicenseByVehicle(Long vehicleId, User currentUser);

    // admin: licenses whose expiry date has already passed
    List<LicenseResponse> getExpiredLicenses();

    // admin: active licenses that expire within the next `days` days
    List<LicenseResponse> getExpiringLicenses(int days);
}
