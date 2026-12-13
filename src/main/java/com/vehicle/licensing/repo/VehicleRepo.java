package com.vehicle.licensing.repo;

import com.vehicle.licensing.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepo extends JpaRepository<Vehicle, Long> {
    Optional<Vehicle> findByVin(String vin);
    Optional<Vehicle> findByPlateNumber(String plateNumber);
    List<Vehicle> findByOwnerId(Long ownerId);
    List<Vehicle> findAllByStatus(Vehicle.VehicleStatus status);
    boolean existsByVin(String vin);
    boolean existsByPlateNumber(String plateNumber);
}
