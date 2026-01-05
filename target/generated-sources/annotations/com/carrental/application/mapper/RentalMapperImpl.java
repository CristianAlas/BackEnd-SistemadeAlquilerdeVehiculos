package com.carrental.application.mapper;

import com.carrental.application.dto.response.RentalResponse;
import com.carrental.domain.entity.Rental;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-05T02:53:50-0600",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.6 (Eclipse Adoptium)"
)
@Component
public class RentalMapperImpl implements RentalMapper {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private VehicleMapper vehicleMapper;

    @Override
    public RentalResponse toResponse(Rental rental) {
        if ( rental == null ) {
            return null;
        }

        RentalResponse.RentalResponseBuilder rentalResponse = RentalResponse.builder();

        rentalResponse.id( rental.getId() );
        rentalResponse.user( userMapper.toResponse( rental.getUser() ) );
        rentalResponse.vehicle( vehicleMapper.toResponse( rental.getVehicle() ) );
        rentalResponse.startDate( rental.getStartDate() );
        rentalResponse.endDate( rental.getEndDate() );
        rentalResponse.pricePerDay( rental.getPricePerDay() );
        rentalResponse.rentalDays( rental.getRentalDays() );
        rentalResponse.subtotal( rental.getSubtotal() );
        rentalResponse.discount( rental.getDiscount() );
        rentalResponse.taxes( rental.getTaxes() );
        rentalResponse.totalCost( rental.getTotalCost() );
        rentalResponse.status( rental.getStatus() );
        rentalResponse.notes( rental.getNotes() );
        rentalResponse.actualReturnDate( rental.getActualReturnDate() );
        rentalResponse.lateFee( rental.getLateFee() );
        rentalResponse.createdAt( rental.getCreatedAt() );

        return rentalResponse.build();
    }

    @Override
    public List<RentalResponse> toResponseList(List<Rental> rentals) {
        if ( rentals == null ) {
            return null;
        }

        List<RentalResponse> list = new ArrayList<RentalResponse>( rentals.size() );
        for ( Rental rental : rentals ) {
            list.add( toResponse( rental ) );
        }

        return list;
    }
}
