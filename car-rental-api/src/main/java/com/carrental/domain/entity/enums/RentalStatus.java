package com.carrental.domain.entity.enums;

/**
 * Enumeración de estados de alquiler.
 */

public enum RentalStatus {
    PENDING,        // Pendiente de confirmación
    CONFIRMED,      // Confirmado, esperando inicio
    IN_PROGRESS,    // En curso
    COMPLETED,      // Completado
    CANCELLED       // Cancelado
}
