package com.vehicle.licensing.mapper;

//import com.vehicle.licensing.dto.fineDto.FineRequest;
import com.vehicle.licensing.dto.fineDto.FineResponse;
import com.vehicle.licensing.model.Fine;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FineMapper {
//    @Mapping(target = "id", ignore = true)
//    @Mapping(target = "vehicle", ignore = true)
//    @Mapping(target = "user", ignore = true)
//    @Mapping(target = "createdAt", ignore = true)
//    Fine toEntity(FineRequest request);

    @Mapping(source = "vehicle.id", target = "vehicleId")
    @Mapping(source = "vehicle.plateNumber", target = "plateNumber")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.email", target = "userEmail")
    FineResponse toResponse(Fine fine);
}
