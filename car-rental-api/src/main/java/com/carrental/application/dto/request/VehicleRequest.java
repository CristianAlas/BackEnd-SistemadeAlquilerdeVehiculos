package com.carrental.application.dto.request;

import jakarta.validation.constraints.*;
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
public class VehicleRequest {

    @NotBlank(message = "La marca es requerida")
    private String brand;

    @NotBlank(message = "El modelo es requerido")
    private String model;

    @NotNull(message = "El año es requerido")
    @Min(value = 1900, message = "El año debe ser mayor a 1900")
    @Max(value = 2100, message = "El año debe ser menor a 2100")
    private Integer year;

    @NotBlank(message = "La placa es requerida")
    private String licensePlate;

    private String color;

    @NotNull(message = "El precio por día es requerido")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    private BigDecimal pricePerDay;

    @NotNull(message = "La categoría es requerida")
    private Long categoryId;

    private Integer mileage;

    @Min(value = 1, message = "El vehículo debe tener al menos 1 asiento")
    private Integer seats;

    private String transmission;

    private String fuelType;

    private String features;

    private String description;

    private List<String> imageUrls;
}
