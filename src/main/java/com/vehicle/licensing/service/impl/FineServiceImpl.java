package com.vehicle.licensing.service.impl;

import com.vehicle.licensing.dto.fineDto.FineRequest;
import com.vehicle.licensing.dto.fineDto.FineResponse;
import com.vehicle.licensing.helpers.SecurityUtils;
import com.vehicle.licensing.mapper.FineMapper;
import com.vehicle.licensing.model.Fine;
import com.vehicle.licensing.model.User;
import com.vehicle.licensing.model.Vehicle;
import com.vehicle.licensing.repo.FineRepo;
import com.vehicle.licensing.repo.UserRepo;
import com.vehicle.licensing.repo.VehicleRepo;
import com.vehicle.licensing.service.FineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class FineServiceImpl implements FineService {

    private final FineRepo fineRepository;
    private final VehicleRepo vehicleRepository;
    private final UserRepo userRepository;
    private final FineMapper fineMapper;

    @Override
    @Transactional
    public FineResponse createFine(FineRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new NoSuchElementException("Vehicle not found with id: " + request.getVehicleId()));

        return issueFine(vehicle, request.getAmount(), request.getReason(), request.getIssuedAt());
    }

    @Override
    @Transactional
    public FineResponse issueFine(Vehicle vehicle, BigDecimal amount, String reason, LocalDateTime issuedAt) {
        if (vehicle.getStatus() != Vehicle.VehicleStatus.APPROVED) {
            throw new IllegalArgumentException(
                    "Fines can only be issued for APPROVED vehicles (current status: " + vehicle.getStatus() + ")");
        }

        // re-checked here because internal callers (like LicenseService) do not go through request validation
        if (amount == null) {
            throw new IllegalArgumentException("Fine amount is required");
        }
        BigDecimal rounded = amount.setScale(2, RoundingMode.HALF_UP);
        if (rounded.signum() <= 0) {
            throw new IllegalArgumentException("Fine amount must be greater than zero");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Fine reason is required");
        }

        Fine fine = Fine.builder()
                .amount(rounded)
                .reason(reason.trim())
                .status(Fine.FineStatus.PENDING) // a new fine always starts unpaid
                .issuedAt(issuedAt != null ? issuedAt : LocalDateTime.now())
                .vehicle(vehicle)
                .user(vehicle.getOwner()) // charged to the owner
                .build();

        return fineMapper.toResponse(fineRepository.save(fine));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FineResponse> getFinesByOwner(Long ownerId, Fine.FineStatus status, User currentUser) {
        SecurityUtils.assertOwnerOrAdmin(currentUser, ownerId);

        if (!userRepository.existsById(ownerId)) {
            throw new NoSuchElementException("User not found with id: " + ownerId);
        }

        List<Fine> fines = (status == null)
                ? fineRepository.findByUserIdOrderByIssuedAtDesc(ownerId)
                : fineRepository.findByUserIdAndStatusOrderByIssuedAtDesc(ownerId, status);

        return fines.stream().map(fineMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public FineResponse payFine(Long fineId, User currentUser) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new NoSuchElementException("Fine not found with id: " + fineId));

        SecurityUtils.assertOwnerOrAdmin(currentUser, fine.getUser().getId());

        if (fine.getStatus() == Fine.FineStatus.PAID) {
            throw new IllegalArgumentException("Fine is already paid");
        }
        if (fine.getStatus() == Fine.FineStatus.DISPUTED) {
            throw new IllegalArgumentException("A disputed fine cannot be paid until the dispute is resolved");
        }

        fine.setStatus(Fine.FineStatus.PAID);
        fine.setPaidAt(LocalDateTime.now());

        return fineMapper.toResponse(fineRepository.save(fine));
    }
}
