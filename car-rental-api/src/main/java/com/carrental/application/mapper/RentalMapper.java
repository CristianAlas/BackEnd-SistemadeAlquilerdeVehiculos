package com.carrental.application.mapper;

import com.carrental.application.dto.response.RentalResponse;
import com.carrental.domain.entity.Rental;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * Mapper para convertir entre Rental Entity y DTOs.
 */
@Mapper(
        componentModel = "spring",
        uses = {UserMapper.class, VehicleMapper.class},
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface RentalMapper {

    RentalResponse toResponse(Rental rental);

    List<RentalResponse> toResponseList(List<Rental> rentals);
}
