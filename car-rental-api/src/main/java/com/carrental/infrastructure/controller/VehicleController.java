package com.carrental.infrastructure.controller;

import com.carrental.application.dto.request.VehicleRequest;
import com.carrental.application.dto.response.ApiResponse;
import com.carrental.application.dto.response.VehicleResponse;
import com.carrental.application.service.VehicleService;
import com.carrental.domain.entity.enums.VehicleStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controlador de vehículos.
 * Gestiona el CRUD de vehículos.
 */
@Slf4j
@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<VehicleResponse>> createVehicle(
            @Valid @RequestBody VehicleRequest request) {
        log.info("POST /api/vehicles - Creando vehículo");

        VehicleResponse response = vehicleService.createVehicle(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Vehículo creado exitosamente", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleResponse>> getVehicleById(@PathVariable Long id) {
        log.info("GET /api/vehicles/{} - Obteniendo vehículo", id);

        VehicleResponse response = vehicleService.getVehicleById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VehicleResponse>>> getAllVehicles() {
        log.info("GET /api/vehicles - Obteniendo todos los vehículos");

        List<VehicleResponse> responses = vehicleService.getAllVehicles();
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<VehicleResponse>>> getAvailableVehicles(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        log.info("GET /api/vehicles/available - Fechas: {} a {}", startDate, endDate);

        List<VehicleResponse> responses;
        if (startDate != null && endDate != null) {
            responses = vehicleService.getAvailableVehiclesForDateRange(startDate, endDate);
        } else {
            responses = vehicleService.getAvailableVehicles();
        }

        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<List<VehicleResponse>>> getVehiclesByCategory(
            @PathVariable Long categoryId) {
        log.info("GET /api/vehicles/category/{} - Obteniendo vehículos por categoría", categoryId);

        List<VehicleResponse> responses = vehicleService.getVehiclesByCategory(categoryId);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<VehicleResponse>> updateVehicle(
            @PathVariable Long id,
            @Valid @RequestBody VehicleRequest request) {
        log.info("PUT /api/vehicles/{} - Actualizando vehículo", id);

        VehicleResponse response = vehicleService.updateVehicle(id, request);
        return ResponseEntity.ok(ApiResponse.success("Vehículo actualizado exitosamente", response));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<VehicleResponse>> updateVehicleStatus(
            @PathVariable Long id,
            @RequestParam VehicleStatus status) {
        log.info("PATCH /api/vehicles/{}/status - Nuevo estado: {}", id, status);

        VehicleResponse response = vehicleService.updateVehicleStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Estado actualizado exitosamente", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteVehicle(@PathVariable Long id) {
        log.info("DELETE /api/vehicles/{} - Eliminando vehículo", id);

        vehicleService.deleteVehicle(id);
        return ResponseEntity.ok(ApiResponse.success("Vehículo eliminado exitosamente", null));
    }
}
