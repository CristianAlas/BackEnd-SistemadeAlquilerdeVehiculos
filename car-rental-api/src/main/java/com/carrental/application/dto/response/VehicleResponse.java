package com.carrental.application.dto.response;

import com.carrental.domain.entity.enums.VehicleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponse {
    private Long id;
    private String brand;
    private String model;
    private Integer year;
    private String licensePlate;
    private String color;
    private BigDecimal pricePerDay;
    private VehicleStatus status;
    private Integer mileage;
    private Integer seats;
    private String transmission;
    private String fuelType;
    private String features;
    private String description;
    private List<String> imageUrls;
    private String imageUrl; // Primera imagen (compatibilidad)
    private CategoryResponse category;
    private String fullName;
}
