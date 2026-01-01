package com.carrental.domain.entity.enums;

/**
 * Enumeración de estados de vehículo.
 */

public enum VehicleStatus {
    AVAILABLE,          // Disponible para alquiler
    RENTED,             // Actualmente alquilado
    UNDER_MAINTENANCE,  // En mantenimiento
    OUT_OF_SERVICE      // Fuera de servicio
}
