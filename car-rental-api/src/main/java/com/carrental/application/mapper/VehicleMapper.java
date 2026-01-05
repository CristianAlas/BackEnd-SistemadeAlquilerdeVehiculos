package com.carrental.application.mapper;

import com.carrental.application.dto.request.VehicleRequest;
import com.carrental.application.dto.response.VehicleResponse;
import com.carrental.domain.entity.Vehicle;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper para convertir entre Vehicle Entity y DTOs.
 */
@Mapper(
        componentModel = "spring",
        uses = {CategoryMapper.class},
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface VehicleMapper {

    @Mapping(target = "fullName", expression = "java(vehicle.getFullName())")
    VehicleResponse toResponse(Vehicle vehicle);

    List<VehicleResponse> toResponseList(List<Vehicle> vehicles);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "rentals", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "category", ignore = true) // Se establece manualmente en el servicio
    Vehicle toEntity(VehicleRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "rentals", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "category", ignore = true)
    void updateEntityFromRequest(VehicleRequest request, @MappingTarget Vehicle vehicle);

    @AfterMapping
    default void setImageUrl(@MappingTarget VehicleResponse response, Vehicle vehicle) {
        if (vehicle.getImageUrls() != null && !vehicle.getImageUrls().isEmpty()) {
            response.setImageUrl(vehicle.getImageUrls().get(0));
        }
    }
}
