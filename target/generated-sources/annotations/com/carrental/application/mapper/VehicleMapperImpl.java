package com.carrental.application.mapper;

import com.carrental.application.dto.request.VehicleRequest;
import com.carrental.application.dto.response.VehicleResponse;
import com.carrental.domain.entity.Vehicle;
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
public class VehicleMapperImpl implements VehicleMapper {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public VehicleResponse toResponse(Vehicle vehicle) {
        if ( vehicle == null ) {
            return null;
        }

        VehicleResponse.VehicleResponseBuilder vehicleResponse = VehicleResponse.builder();

        vehicleResponse.id( vehicle.getId() );
        vehicleResponse.brand( vehicle.getBrand() );
        vehicleResponse.model( vehicle.getModel() );
        vehicleResponse.year( vehicle.getYear() );
        vehicleResponse.licensePlate( vehicle.getLicensePlate() );
        vehicleResponse.color( vehicle.getColor() );
        vehicleResponse.pricePerDay( vehicle.getPricePerDay() );
        vehicleResponse.status( vehicle.getStatus() );
        vehicleResponse.mileage( vehicle.getMileage() );
        vehicleResponse.seats( vehicle.getSeats() );
        vehicleResponse.transmission( vehicle.getTransmission() );
        vehicleResponse.fuelType( vehicle.getFuelType() );
        vehicleResponse.features( vehicle.getFeatures() );
        vehicleResponse.description( vehicle.getDescription() );
        List<String> list = vehicle.getImageUrls();
        if ( list != null ) {
            vehicleResponse.imageUrls( new ArrayList<String>( list ) );
        }
        vehicleResponse.imageUrl( vehicle.getImageUrl() );
        vehicleResponse.category( categoryMapper.toResponse( vehicle.getCategory() ) );

        vehicleResponse.fullName( vehicle.getFullName() );

        return vehicleResponse.build();
    }

    @Override
    public List<VehicleResponse> toResponseList(List<Vehicle> vehicles) {
        if ( vehicles == null ) {
            return null;
        }

        List<VehicleResponse> list = new ArrayList<VehicleResponse>( vehicles.size() );
        for ( Vehicle vehicle : vehicles ) {
            list.add( toResponse( vehicle ) );
        }

        return list;
    }

    @Override
    public Vehicle toEntity(VehicleRequest request) {
        if ( request == null ) {
            return null;
        }

        Vehicle.VehicleBuilder vehicle = Vehicle.builder();

        vehicle.brand( request.getBrand() );
        vehicle.model( request.getModel() );
        vehicle.year( request.getYear() );
        vehicle.licensePlate( request.getLicensePlate() );
        vehicle.color( request.getColor() );
        vehicle.pricePerDay( request.getPricePerDay() );
        vehicle.mileage( request.getMileage() );
        vehicle.seats( request.getSeats() );
        vehicle.transmission( request.getTransmission() );
        vehicle.fuelType( request.getFuelType() );
        vehicle.features( request.getFeatures() );
        vehicle.description( request.getDescription() );
        List<String> list = request.getImageUrls();
        if ( list != null ) {
            vehicle.imageUrls( new ArrayList<String>( list ) );
        }

        return vehicle.build();
    }

    @Override
    public void updateEntityFromRequest(VehicleRequest request, Vehicle vehicle) {
        if ( request == null ) {
            return;
        }

        if ( request.getBrand() != null ) {
            vehicle.setBrand( request.getBrand() );
        }
        if ( request.getModel() != null ) {
            vehicle.setModel( request.getModel() );
        }
        if ( request.getYear() != null ) {
            vehicle.setYear( request.getYear() );
        }
        if ( request.getLicensePlate() != null ) {
            vehicle.setLicensePlate( request.getLicensePlate() );
        }
        if ( request.getColor() != null ) {
            vehicle.setColor( request.getColor() );
        }
        if ( request.getPricePerDay() != null ) {
            vehicle.setPricePerDay( request.getPricePerDay() );
        }
        if ( request.getMileage() != null ) {
            vehicle.setMileage( request.getMileage() );
        }
        if ( request.getSeats() != null ) {
            vehicle.setSeats( request.getSeats() );
        }
        if ( request.getTransmission() != null ) {
            vehicle.setTransmission( request.getTransmission() );
        }
        if ( request.getFuelType() != null ) {
            vehicle.setFuelType( request.getFuelType() );
        }
        if ( request.getFeatures() != null ) {
            vehicle.setFeatures( request.getFeatures() );
        }
        if ( request.getDescription() != null ) {
            vehicle.setDescription( request.getDescription() );
        }
        if ( vehicle.getImageUrls() != null ) {
            List<String> list = request.getImageUrls();
            if ( list != null ) {
                vehicle.getImageUrls().clear();
                vehicle.getImageUrls().addAll( list );
            }
        }
        else {
            List<String> list = request.getImageUrls();
            if ( list != null ) {
                vehicle.setImageUrls( new ArrayList<String>( list ) );
            }
        }
    }
}
