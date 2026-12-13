package com.vehicle.licensing.mapper;

import com.vehicle.licensing.dto.inspectionDto.InspectionRequest;
import com.vehicle.licensing.dto.inspectionDto.InspectionResponse;
import com.vehicle.licensing.dto.inspectionDto.UpcomingInspectionResponse;
import com.vehicle.licensing.model.Inspection;
import com.vehicle.licensing.model.Vehicle;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.LocalDate;

@Mapper(componentModel = "spring")
public interface InspectionMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Inspection toEntity(InspectionRequest request);

    @Mapping(source = "vehicle.id", target = "vehicleId")
    @Mapping(source = "vehicle.plateNumber", target = "plateNumber")
    InspectionResponse toResponse(Inspection inspection);

    @Mapping(target = "vehicleId", source = "vehicle.id")
    @Mapping(target = "plateNumber", source = "vehicle.plateNumber")
    @Mapping(target = "make", source = "vehicle.make")
    @Mapping(target = "model", source = "vehicle.model")
    @Mapping(target = "lastInspectionDate", source = "lastInspectionDate")
    @Mapping(target = "nextDueDate", source = "nextDueDate")
    @Mapping(target = "status", source = "status")
    UpcomingInspectionResponse toUpcomingResponse(Vehicle vehicle,
                                                  LocalDate lastInspectionDate,
                                                  LocalDate nextDueDate,
                                                  UpcomingInspectionResponse.DueStatus status);
}
