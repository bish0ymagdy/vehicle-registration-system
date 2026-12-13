package com.vehicle.licensing.repo;

import com.vehicle.licensing.model.Fine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FineRepo extends JpaRepository<Fine, Long> {
    List<Fine> findByVehicleIdOrderByIssuedAtDesc(Long vehicleId);

    List<Fine> findByUserIdOrderByIssuedAtDesc(Long userId);

    List<Fine> findByUserIdAndStatusOrderByIssuedAtDesc(Long userId, Fine.FineStatus status);
}
