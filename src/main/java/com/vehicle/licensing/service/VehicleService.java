package com.vehicle.licensing.service;

import com.vehicle.licensing.dto.vehicleDto.VehicleRequest;
import com.vehicle.licensing.dto.vehicleDto.VehicleResponse;
import com.vehicle.licensing.model.User;
import com.vehicle.licensing.model.Vehicle;

import java.util.List;

public interface VehicleService {

    VehicleResponse registerVehicle(VehicleRequest request, User currentUser);

    VehicleResponse getVehicleById(Long id, User currentUser);

    List<VehicleResponse> getVehiclesByOwner(Long ownerId, User currentUser);

    // admin
    List<VehicleResponse> getAllVehicles(Vehicle.VehicleStatus status);

    VehicleResponse approveVehicle(Long id, String plateNumber);

    VehicleResponse rejectVehicle(Long id);
}