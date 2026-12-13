package com.vehicle.licensing.service.impl;

import com.vehicle.licensing.dto.inspectionDto.InspectionRequest;
import com.vehicle.licensing.dto.inspectionDto.InspectionResponse;
import com.vehicle.licensing.dto.inspectionDto.UpcomingInspectionResponse;
import com.vehicle.licensing.helpers.SecurityUtils;
import com.vehicle.licensing.mapper.InspectionMapper;
import com.vehicle.licensing.model.Inspection;
import com.vehicle.licensing.model.User;
import com.vehicle.licensing.model.Vehicle;
import com.vehicle.licensing.repo.InspectionRepo;
import com.vehicle.licensing.repo.VehicleRepo;
import com.vehicle.licensing.service.InspectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InspectionServiceImpl implements InspectionService {

    private final InspectionRepo inspectionRepository;
    private final VehicleRepo vehicleRepository;
    private final InspectionMapper inspectionMapper;

    @Override
    @Transactional
    public InspectionResponse addInspection(Long vehicleId, InspectionRequest request, User currentUser) {
        Vehicle vehicle = findVehicle(vehicleId);

        if (vehicle.getStatus() != Vehicle.VehicleStatus.APPROVED) {
            throw new IllegalArgumentException(
                    "Only APPROVED vehicles can be inspected (current status: " + vehicle.getStatus() + ")");
        }

        Inspection inspection = inspectionMapper.toEntity(request);
        inspection.setVehicle(vehicle);

        // default the inspector to the admin recording the result
        if (inspection.getInspectorName() == null || inspection.getInspectorName().isBlank()) {
            inspection.setInspectorName(currentUser.getFirstName() + " " + currentUser.getLastName());
        }

        return inspectionMapper.toResponse(inspectionRepository.save(inspection));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InspectionResponse> getInspectionsByVehicle(Long vehicleId, User currentUser) {
        Vehicle vehicle = findVehicle(vehicleId);
        SecurityUtils.assertOwnerOrAdmin(currentUser, vehicle.getOwner().getId());

        return inspectionRepository.findByVehicleIdOrderByInspectionDateDesc(vehicleId).stream()
                .map(inspectionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UpcomingInspectionResponse> getUpcomingInspections(int days) {
        if (days < 0) {
            throw new IllegalArgumentException("days must not be negative");
        }

        LocalDate today = LocalDate.now();
        LocalDate horizon = today.plusDays(days);

        Map<Long, LocalDate> lastPassed = inspectionRepository
                .findLastInspectionDates(Inspection.InspectionResult.PASSED).stream()
                .collect(Collectors.toMap(
                        InspectionRepo.LastInspectionView::getVehicleId,
                        InspectionRepo.LastInspectionView::getLastDate));

        List<UpcomingInspectionResponse> result = new ArrayList<>();

        for (Vehicle vehicle : vehicleRepository.findAllByStatus(Vehicle.VehicleStatus.APPROVED)) {
            LocalDate last = lastPassed.get(vehicle.getId());
            LocalDate due = (last == null) ? null : last.plusMonths(Inspection.VALIDITY_MONTHS);

            UpcomingInspectionResponse.DueStatus status;
            if (last == null) {
                status = UpcomingInspectionResponse.DueStatus.NEVER_INSPECTED;
            } else if (due.isBefore(today)) {
                status = UpcomingInspectionResponse.DueStatus.OVERDUE;
            } else if (!due.isAfter(horizon)) {
                status = UpcomingInspectionResponse.DueStatus.DUE_SOON;
            } else {
                continue; // valid for longer than the requested window
            }

            result.add(UpcomingInspectionResponse.builder()
                    .vehicleId(vehicle.getId())
                    .plateNumber(vehicle.getPlateNumber())
                    .make(vehicle.getMake())
                    .model(vehicle.getModel())
                    .lastInspectionDate(last)
                    .nextDueDate(due)
                    .status(status)
                    .build());
        }

        // never-inspected first, then the earliest due date
        result.sort(Comparator.comparing(UpcomingInspectionResponse::getNextDueDate,
                Comparator.nullsFirst(Comparator.naturalOrder())));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasValidInspection(Long vehicleId) {
        LocalDate since = LocalDate.now().minusMonths(Inspection.VALIDITY_MONTHS);
        return inspectionRepository.existsByVehicleIdAndResultAndInspectionDateGreaterThanEqual(
                vehicleId, Inspection.InspectionResult.PASSED, since);
    }

    private Vehicle findVehicle(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new NoSuchElementException("Vehicle not found with id: " + vehicleId));
    }
}
