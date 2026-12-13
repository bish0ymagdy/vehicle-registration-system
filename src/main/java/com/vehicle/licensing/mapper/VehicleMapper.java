package com.vehicle.licensing.mapper;

import com.vehicle.licensing.dto.vehicleDto.VehicleRequest;
import com.vehicle.licensing.dto.vehicleDto.VehicleResponse;
import com.vehicle.licensing.model.Vehicle;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VehicleMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Vehicle toEntity(VehicleRequest request);

    @Mapping(source = "owner.id", target = "ownerId")
    @Mapping(target = "ownerName", expression = "java(vehicle.getOwner().getFirstName() + \" \" + vehicle.getOwner().getLastName())")
    VehicleResponse toResponse(Vehicle vehicle);
}
