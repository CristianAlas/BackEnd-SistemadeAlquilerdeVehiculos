package com.carrental.application.service;

import com.carrental.application.dto.request.VehicleRequest;
import com.carrental.application.dto.response.VehicleResponse;
import com.carrental.application.mapper.VehicleMapper;
import com.carrental.domain.entity.Category;
import com.carrental.domain.entity.Vehicle;
import com.carrental.domain.entity.enums.VehicleStatus;
import com.carrental.domain.repository.CategoryRepository;
import com.carrental.domain.repository.VehicleRepository;
import com.carrental.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Servicio para gestionar vehículos.
 * Implementa la lógica de negocio relacionada con vehículos.
 *
 * @author Car Rental Team
 * @version 1.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final CategoryRepository categoryRepository;
    private final VehicleMapper vehicleMapper;

    /**
     * Crea un nuevo vehículo.
     * @param request datos del vehículo
     * @return vehículo creado
     */
    @Transactional
    public VehicleResponse createVehicle(VehicleRequest request) {
        log.info("Creando nuevo vehículo: {} {} {}", request.getBrand(), request.getModel(), request.getYear());

        //Validar que la categoría exista
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoría no encontrada con ID: " + request.getCategoryId()));

        // Convertir DTO a entidad
        Vehicle vehicle = vehicleMapper.toEntity(request);
        vehicle.setCategory(category);
        vehicle.setStatus(VehicleStatus.AVAILABLE);

        // Guardar vehículo en la base de datos
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        log.info("Vehículo creado exitosamente con ID: {}", savedVehicle.getId());

        return vehicleMapper.toResponse(savedVehicle);
    }

    /**
     * Obtiene un vehículo por su ID.
     * @param id ID del vehículo
     * @return vehículo encontrado
     */
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(Long id) {
        log.debug("Buscando vehículo con ID: {}", id);

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehículo no encontrado con ID: " + id));

        return vehicleMapper.toResponse(vehicle);
    }

    /**
     * Obtiene todos los vehículos.
     * @return lista de vehículos
     */
    @Transactional(readOnly = true)
    public List<VehicleResponse> getAllVehicles() {
        log.debug("Obteniendo todos los vehículos");

        List<Vehicle> vehicles = vehicleRepository.findAll();
        return vehicleMapper.toResponseList(vehicles);
    }

    /**
     * Obtiene vehículos por categoría.
     * @param categoryId ID de la categoría
     * @return lista de vehículos de la categoría
     */

    @Transactional(readOnly = true)
    public List<VehicleResponse> getVehiclesByCategory(Long categoryId) {
        log.debug("Obteniendo vehículos de la categoría: {}", categoryId);

        // Validar que la categoría existe
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Categoría no encontrada con ID: " + categoryId);
        }

        List<Vehicle> vehicles = vehicleRepository.findByCategoryId(categoryId);
        return vehicleMapper.toResponseList(vehicles);
    }

    /**
     * Obtiene vehículos disponibles.
     * @return lista de vehículos disponibles
     */
    @Transactional(readOnly = true)
    public List<VehicleResponse> getAvailableVehicles() {
        log.debug("Obteniendo vehículos disponibles");

        List<Vehicle> vehicles = vehicleRepository.findByStatus(VehicleStatus.AVAILABLE);
        return vehicleMapper.toResponseList(vehicles);
    }

    /**
     * Obtiene vehículos disponibles para un rango de fechas.
     * @param startDate fecha de inicio
     * @param endDate fecha de fin
     * @return lista de vehículos disponibles
     */
    @Transactional(readOnly = true)
    public List<VehicleResponse> getAvailableVehiclesForDateRange(LocalDate startDate, LocalDate endDate) {
        log.info("Buscando vehículos disponibles del {} al {}", startDate, endDate);

        // Validar que las fechas son correctas
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("La fecha de inicio debe ser anterior a la fecha de fin");
        }

        List<Vehicle> vehicles = vehicleRepository.findAvailableVehiclesForDateRange(startDate, endDate);
        log.info("Se encontraron {} vehículos disponibles", vehicles.size());

        return vehicleMapper.toResponseList(vehicles);
    }

    /**
     * Actualiza un vehículo existente.
     * @param id ID del vehículo
     * @param request datos actualizados
     * @return vehículo actualizado
     */
    @Transactional
    public VehicleResponse updateVehicle(Long id, VehicleRequest request) {
        log.info("Actualizando vehículo con ID: {}", id);

        // Buscar vehículo existente
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehículo no encontrado con ID: " + id));

        // Validar y actualizar categoría si cambió
        if (!vehicle.getCategory().getId().equals(request.getCategoryId())) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Categoría no encontrada con ID: " + request.getCategoryId()));
            vehicle.setCategory(category);
        }

        // Actualizar campos del vehículo
        vehicleMapper.updateEntityFromRequest(request, vehicle);

        // Guardar cambios
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        log.info("Vehículo actualizado exitosamente con ID: {}", updatedVehicle.getId());

        return vehicleMapper.toResponse(updatedVehicle);
    }

    /**
     * Elimina un vehículo.
     * @param id ID del vehículo
     */
    @Transactional
    public void deleteVehicle(Long id) {
        log.info("Eliminando vehículo con ID: {}", id);

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehículo no encontrado con ID: " + id));

        // Verificar que no tenga alquileres activos
        boolean hasActiveRentals = vehicle.getRentals() != null && vehicle.getRentals().stream()
                .anyMatch(rental -> rental.isActive());

        if (hasActiveRentals) {
            throw new IllegalStateException(
                    "No se puede eliminar el vehículo porque tiene alquileres activos");
        }

        vehicleRepository.delete(vehicle);
        log.info("Vehículo eliminado exitosamente con ID: {}", id);
    }

    /**
     * Actualiza el estado de un vehículo.
     * @param id ID del vehículo
     * @param status nuevo estado
     * @return vehículo actualizado
     */
    @Transactional
    public VehicleResponse updateVehicleStatus(Long id, VehicleStatus status) {
        log.info("Actualizando estado del vehículo {} a {}", id, status);

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehículo no encontrado con ID: " + id));

        vehicle.setStatus(status);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        return vehicleMapper.toResponse(updatedVehicle);
    }

    /**
     * Verifica si un vehículo está disponible para un rango de fechas.
     * @param vehicleId ID del vehículo
     * @param startDate fecha de inicio
     * @param endDate fecha de fin
     * @return true si está disponible, false en caso contrario
     */
    @Transactional(readOnly = true)
    public boolean isVehicleAvailable(Long vehicleId, LocalDate startDate, LocalDate endDate) {
        log.debug("Verificando disponibilidad del vehículo {} del {} al {}",
                vehicleId, startDate, endDate);

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehículo no encontrado con ID: " + vehicleId));

        // Verificar estado del vehículo
        if (!vehicle.isAvailable()) {
            log.debug("Vehículo no disponible. Estado actual: {}", vehicle.getStatus());
            return false;
        }

        // Verificar disponibilidad por fechas
        boolean availableForDates = vehicleRepository.isVehicleAvailableForDateRange(
                vehicleId, startDate, endDate);

        log.debug("Disponibilidad del vehículo {}: {}", vehicleId, availableForDates);
        return availableForDates;
    }
}
