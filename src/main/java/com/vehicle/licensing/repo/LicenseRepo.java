package com.vehicle.licensing.repo;

import com.vehicle.licensing.model.License;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface LicenseRepo extends JpaRepository<License, Long> {

    Optional<License> findByVehicleId(Long vehicleId);

    // @EntityGraph loads each license's vehicle in the same query (the response needs its id and plate)
    @EntityGraph(attributePaths = "vehicle")
    List<License> findByExpiryDateBeforeAndStatusInOrderByExpiryDateAsc(
            LocalDate date, Collection<License.LicenseStatus> statuses);

    @EntityGraph(attributePaths = "vehicle")
    List<License> findByStatusAndExpiryDateBetweenOrderByExpiryDateAsc(
            License.LicenseStatus status, LocalDate from, LocalDate to);
}
