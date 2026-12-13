package com.vehicle.licensing.service;

import com.vehicle.licensing.dto.inspectionDto.InspectionRequest;
import com.vehicle.licensing.dto.inspectionDto.InspectionResponse;
import com.vehicle.licensing.dto.inspectionDto.UpcomingInspectionResponse;
import com.vehicle.licensing.model.User;

import java.util.List;

public interface InspectionService {

    // admin: record an inspection for an APPROVED vehicle
    InspectionResponse addInspection(Long vehicleId, InspectionRequest request, User currentUser);

    // owner or admin: inspection history, newest first
    List<InspectionResponse> getInspectionsByVehicle(Long vehicleId, User currentUser);

    // admin: approved vehicles that are overdue, due within `days` days, or never inspected
    List<UpcomingInspectionResponse> getUpcomingInspections(int days);

    // used by LicenseService before a renewal: is there a PASSED inspection within the last 6 months?
    boolean hasValidInspection(Long vehicleId);
}
