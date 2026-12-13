package com.vehicle.licensing.service.impl;

import com.vehicle.licensing.dto.licenseDto.LicenseResponse;
import com.vehicle.licensing.helpers.SecurityUtils;
import com.vehicle.licensing.mapper.LicenseMapper;
import com.vehicle.licensing.model.License;
import com.vehicle.licensing.model.User;
import com.vehicle.licensing.model.Vehicle;
import com.vehicle.licensing.repo.LicenseRepo;
import com.vehicle.licensing.repo.VehicleRepo;
import com.vehicle.licensing.service.FineService;
import com.vehicle.licensing.service.InspectionService;
import com.vehicle.licensing.service.LicenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class LicenseServiceImpl implements LicenseService {

    private final LicenseRepo licenseRepository;
    private final VehicleRepo vehicleRepository;
    private final InspectionService inspectionService;
    private final FineService fineService;
    private final LicenseMapper licenseMapper;

    @Value("${license.renewal-window-days:60}")
    private int renewalWindowDays;

    @Value("${license.late-fine.per-day:10.00}")
    private BigDecimal lateFinePerDay;

    @Value("${license.late-fine.max:500.00}")
    private BigDecimal lateFineMax;

    @Override
    @Transactional
    public LicenseResponse renewLicense(Long vehicleId, User currentUser) {
        Vehicle vehicle = findVehicle(vehicleId);
        SecurityUtils.assertOwnerOrAdmin(currentUser, vehicle.getOwner().getId());

        if (vehicle.getStatus() != Vehicle.VehicleStatus.APPROVED) {
            throw new IllegalArgumentException(
                    "Only APPROVED vehicles can have a license (current status: " + vehicle.getStatus() + ")");
        }

        if (!inspectionService.hasValidInspection(vehicleId)) {
            throw new IllegalArgumentException(
                    "A passed inspection within the last 6 months is required before the license can be renewed");
        }

        LocalDate today = LocalDate.now();

        return licenseRepository.findByVehicleId(vehicleId)
                .map(existing -> renewExisting(existing, vehicle, today))
                .orElseGet(() -> createFirstLicense(vehicle, today));
    }

    @Override
    @Transactional(readOnly = true)
    public LicenseResponse getLicenseByVehicle(Long vehicleId, User currentUser) {
        Vehicle vehicle = findVehicle(vehicleId);
        SecurityUtils.assertOwnerOrAdmin(currentUser, vehicle.getOwner().getId());

        License license = licenseRepository.findByVehicleId(vehicleId)
                .orElseThrow(() -> new NoSuchElementException("No license found for vehicle with id: " + vehicleId));

        return licenseMapper.toResponse(license);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LicenseResponse> getExpiredLicenses() {
        return licenseRepository.findByExpiryDateBeforeAndStatusInOrderByExpiryDateAsc(
                        LocalDate.now(), List.of(License.LicenseStatus.ACTIVE, License.LicenseStatus.EXPIRED))
                .stream()
                .map(licenseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LicenseResponse> getExpiringLicenses(int days) {
        if (days < 0) {
            throw new IllegalArgumentException("days must not be negative");
        }

        LocalDate today = LocalDate.now();
        return licenseRepository.findByStatusAndExpiryDateBetweenOrderByExpiryDateAsc(
                        License.LicenseStatus.ACTIVE, today, today.plusDays(days))
                .stream()
                .map(licenseMapper::toResponse)
                .toList();
    }

    // ---------- renewal logic ----------

    private LicenseResponse createFirstLicense(Vehicle vehicle, LocalDate today) {
        License license = License.builder()
                .licenseNumber(generateLicenseNumber(vehicle, today))
                .issueDate(today)
                .expiryDate(today.plusYears(1)) // business rule 1: valid for one year
                .status(License.LicenseStatus.ACTIVE)
                .vehicle(vehicle)
                .build();

        return licenseMapper.toResponse(licenseRepository.save(license));
    }

    private LicenseResponse renewExisting(License license, Vehicle vehicle, LocalDate today) {
        if (license.getStatus() == License.LicenseStatus.SUSPENDED
                || license.getStatus() == License.LicenseStatus.REVOKED) {
            throw new IllegalArgumentException(
                    "A " + license.getStatus() + " license cannot be renewed. Contact the licensing office.");
        }

        LocalDate expiry = license.getExpiryDate();
        LocalDate newExpiry;

        if (expiry.isBefore(today)) {
            // business rule 2: late renewal -> fine, and the new year starts from today
            applyLateFine(vehicle, expiry, today);
            newExpiry = today.plusYears(1);
        } else {
            // on time: only allowed inside the renewal window, and the new year continues from the old expiry
            LocalDate opens = expiry.minusDays(renewalWindowDays);
            if (today.isBefore(opens)) {
                throw new IllegalArgumentException(
                        "Too early to renew. The license is valid until " + expiry
                                + " and renewal opens on " + opens);
            }
            newExpiry = expiry.plusYears(1);
        }

        license.setExpiryDate(newExpiry);
        license.setStatus(License.LicenseStatus.ACTIVE);

        return licenseMapper.toResponse(licenseRepository.save(license));
    }

    private void applyLateFine(Vehicle vehicle, LocalDate expiry, LocalDate today) {
        long daysLate = ChronoUnit.DAYS.between(expiry, today);

        BigDecimal amount = lateFinePerDay.multiply(BigDecimal.valueOf(daysLate)).min(lateFineMax);

        fineService.issueFine(vehicle, amount,
                "Late license renewal: " + daysLate + " day(s) after expiry on " + expiry, null);
    }

    private String generateLicenseNumber(Vehicle vehicle, LocalDate today) {
        return String.format("LIC-%d-%06d", today.getYear(), vehicle.getId());
    }

    private Vehicle findVehicle(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new NoSuchElementException("Vehicle not found with id: " + vehicleId));
    }
}
