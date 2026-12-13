package com.vehicle.licensing.mapper;

import com.vehicle.licensing.dto.licenseDto.LicenseRequest;
import com.vehicle.licensing.dto.licenseDto.LicenseResponse;
import com.vehicle.licensing.model.License;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LicenseMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    License toEntity(LicenseRequest request);

    @Mapping(target = "vehicleId", source = "vehicle.id")
    @Mapping(target = "plateNumber", source = "vehicle.plateNumber")
    @Mapping(target = "status", source = "effectiveStatus")
    LicenseResponse toResponse(License license);
}
