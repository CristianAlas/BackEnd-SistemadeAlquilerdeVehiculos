package com.carrental.infrastructure.controller;

import com.carrental.application.dto.request.RentalRequest;
import com.carrental.application.dto.response.ApiResponse;
import com.carrental.application.dto.response.RentalResponse;
import com.carrental.application.service.RentalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador de alquileres.
 * Gestiona las reservas de vehículos.
 */
@Slf4j
@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    @PostMapping
    public ResponseEntity<ApiResponse<RentalResponse>> createRental(
            @Valid @RequestBody RentalRequest request) {
        log.info("POST /api/rentals - Creando reserva");

        RentalResponse response = rentalService.createRental(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Reserva creada exitosamente", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RentalResponse>> getRentalById(@PathVariable Long id) {
        log.info("GET /api/rentals/{} - Obteniendo reserva", id);

        RentalResponse response = rentalService.getRentalById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/my-rentals")
    public ResponseEntity<ApiResponse<List<RentalResponse>>> getMyRentals() {
        log.info("GET /api/rentals/my-rentals - Obteniendo mis reservas");

        List<RentalResponse> responses = rentalService.getCurrentUserRentals();
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<RentalResponse>>> getAllRentals() {
        log.info("GET /api/rentals/all - Obteniendo todas las reservas");

        List<RentalResponse> responses = rentalService.getAllRentals();
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @PatchMapping("/{id}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RentalResponse>> confirmRental(@PathVariable Long id) {
        log.info("PATCH /api/rentals/{}/confirm - Confirmando reserva", id);

        RentalResponse response = rentalService.confirmRental(id);
        return ResponseEntity.ok(ApiResponse.success("Reserva confirmada exitosamente", response));
    }

    @PatchMapping("/{id}/start")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RentalResponse>> startRental(@PathVariable Long id) {
        log.info("PATCH /api/rentals/{}/start - Iniciando alquiler", id);

        RentalResponse response = rentalService.startRental(id);
        return ResponseEntity.ok(ApiResponse.success("Alquiler iniciado exitosamente", response));
    }

//    @PatchMapping("/{id}/complete")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<ApiResponse<RentalResponse>> completeRental(
//            @PathVariable Long id,
//            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate returnDate) {
//        log.info("PATCH /api/rentals/{}/complete - Completando alquiler", id);
//
//        RentalResponse response = rentalService.completeRental(id, returnDate);
//        return ResponseEntity.ok(ApiResponse.success("Alquiler completado exitosamente ", response));
//    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RentalResponse>> completeRental(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate returnDate) {
        log.info("PATCH /api/rentals/{}/complete - Completando alquiler", id);

        RentalResponse response = rentalService.completeRental(id, returnDate);

        // Construir mensaje personalizado según si hay cargo por retraso
        String message;
        if (response.getLateFee() != null && response.getLateFee().compareTo(BigDecimal.ZERO) > 0) {
            message = String.format("Alquiler completado exitosamente. Cargo por retraso: $%.2f",
                    response.getLateFee());
        } else {
            message = "Alquiler completado exitosamente";
        }

        return ResponseEntity.ok(ApiResponse.success(message, response));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<RentalResponse>> cancelRental(@PathVariable Long id) {
        log.info("PATCH /api/rentals/{}/cancel - Cancelando reserva", id);

        RentalResponse response = rentalService.cancelRental(id);
        return ResponseEntity.ok(ApiResponse.success("Reserva cancelada exitosamente", response));
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<RentalResponse>>> getOverdueRentals() {
        log.info("GET /api/rentals/overdue - Obteniendo alquileres vencidos");

        List<RentalResponse> responses = rentalService.getOverdueRentals();
        return ResponseEntity.ok(ApiResponse.success(responses));
    }
}
