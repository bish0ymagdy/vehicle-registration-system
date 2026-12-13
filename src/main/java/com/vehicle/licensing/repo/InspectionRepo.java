package com.vehicle.licensing.repo;

import com.vehicle.licensing.model.Inspection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InspectionRepo extends JpaRepository<Inspection, Long> {
    List<Inspection> findByVehicleId(Long vehicleId);

    List<Inspection> findByVehicleIdOrderByInspectionDateDesc(Long vehicleId);

    boolean existsByVehicleIdAndResultAndInspectionDateGreaterThanEqual(
            Long vehicleId, Inspection.InspectionResult result, LocalDate since);

    @Query("""
            select i.vehicle.id as vehicleId, max(i.inspectionDate) as lastDate
            from Inspection i
            where i.result = :result
            group by i.vehicle.id
            """)
    List<LastInspectionView> findLastInspectionDates(@Param("result") Inspection.InspectionResult result);

    interface LastInspectionView {
        Long getVehicleId();

        LocalDate getLastDate();
    }
}
