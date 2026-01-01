package com.carrental.application.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RentalRequest {

    @NotNull(message = "El ID del vehículo es requerido")
    private Long vehicleId;

    @NotNull(message = "La fecha de inicio es requerida")
    @FutureOrPresent(message = "La fecha de inicio debe ser hoy o en el futuro")
    private LocalDate startDate;

    @NotNull(message = "La fecha de fin es requerida")
    @Future(message = "La fecha de fin debe ser en el futuro")
    private LocalDate endDate;

    private String notes;
}
