package com.vehicle.licensing.service.impl;

import com.vehicle.licensing.dto.vehicleDto.VehicleRequest;
import com.vehicle.licensing.dto.vehicleDto.VehicleResponse;
import com.vehicle.licensing.exception.DuplicateResourceException;
import com.vehicle.licensing.mapper.VehicleMapper;
import com.vehicle.licensing.model.User;
import com.vehicle.licensing.model.Vehicle;
import com.vehicle.licensing.repo.UserRepo;
import com.vehicle.licensing.repo.VehicleRepo;
import com.vehicle.licensing.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class VehicleServiceImpl implements VehicleService {

    private static final String ADMIN_ROLE = "ROLE_ADMIN";

    private final VehicleRepo vehicleRepository;
    private final UserRepo userRepository;
    private final VehicleMapper vehicleMapper;

    @Override
    @Transactional
    public VehicleResponse registerVehicle(VehicleRequest request, User currentUser) {
        // a normal user can only register vehicles for themselves
        assertOwnerOrAdmin(currentUser, request.getOwnerId());

        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new NoSuchElementException("User not found with id: " + request.getOwnerId()));

        String vin = normalizePlateOrVin(request.getVin());
        if (vehicleRepository.existsByVin(vin)) {
            throw new DuplicateResourceException("A vehicle with this VIN is already registered");
        }

        String plate = normalizePlateOrVin(request.getPlateNumber());
        if (plate != null && vehicleRepository.existsByPlateNumber(plate)) {
            throw new DuplicateResourceException("Plate number is already in use");
        }

        Vehicle vehicle = vehicleMapper.toEntity(request);
        vehicle.setVin(vin);
        vehicle.setPlateNumber(plate);
        vehicle.setOwner(owner);
        vehicle.setStatus(Vehicle.VehicleStatus.PENDING); // always starts pending admin approval

        return vehicleMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(Long id, User currentUser) {
        Vehicle vehicle = findVehicle(id);
        assertOwnerOrAdmin(currentUser, vehicle.getOwner().getId());
        return vehicleMapper.toResponse(vehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> getVehiclesByOwner(Long ownerId, User currentUser) {
        assertOwnerOrAdmin(currentUser, ownerId);

        if (!userRepository.existsById(ownerId)) {
            throw new NoSuchElementException("User not found with id: " + ownerId);
        }

        return vehicleRepository.findByOwnerId(ownerId).stream()
                .map(vehicleMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> getAllVehicles(Vehicle.VehicleStatus status) {
        List<Vehicle> vehicles = (status == null)
                ? vehicleRepository.findAll()
                : vehicleRepository.findAllByStatus(status);
        return vehicles.stream().map(vehicleMapper::toResponse).toList();
    }

    @Override
    public VehicleResponse approveVehicle(Long id, String plateNumber) {
        Vehicle vehicle = findVehicle(id);
        requirePending(vehicle, "approved");

        String plate = normalizePlateOrVin(plateNumber);
        if (plate != null && !plate.equals(vehicle.getPlateNumber())) {
            if (vehicleRepository.existsByPlateNumber(plate)) {
                throw new DuplicateResourceException("Plate number is already in use");
            }
            vehicle.setPlateNumber(plate);
        }

        if (vehicle.getPlateNumber() == null) {
            throw new IllegalArgumentException("A plate number must be assigned before the vehicle can be approved");
        }

        vehicle.setStatus(Vehicle.VehicleStatus.APPROVED);
        return vehicleMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Override
    public VehicleResponse rejectVehicle(Long id) {
        Vehicle vehicle = findVehicle(id);
        requirePending(vehicle, "rejected");

        vehicle.setStatus(Vehicle.VehicleStatus.REJECTED);
        return vehicleMapper.toResponse(vehicleRepository.save(vehicle));
    }


    // ---------- helpers ----------

    private Vehicle findVehicle(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Vehicle not found with id: " + id));
    }

    private void requirePending(Vehicle vehicle, String action) {
        if (vehicle.getStatus() != Vehicle.VehicleStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only PENDING vehicles can be " + action + " (current status: " + vehicle.getStatus() + ")");
        }
    }

    private String normalizePlateOrVin(String text) {
        return (text == null || text.isBlank()) ? null : text.trim().toUpperCase();
    }

    private boolean isAdmin(User user) {
        return user.getRoles().stream().anyMatch(role -> ADMIN_ROLE.equals(role.getName()));
    }

    private void assertOwnerOrAdmin(User currentUser, Long ownerId) {
        if (!isAdmin(currentUser) && !Objects.equals(currentUser.getId(), ownerId)) {
            throw new AccessDeniedException("You can only access your own vehicles");
        }
    }
}
