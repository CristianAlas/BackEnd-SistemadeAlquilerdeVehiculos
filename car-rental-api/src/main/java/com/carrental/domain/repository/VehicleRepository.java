package com.carrental.domain.repository;

import com.carrental.domain.entity.Vehicle;
import com.carrental.domain.entity.enums.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByLicensePlate(String licensePlate);

    List<Vehicle> findByStatus(VehicleStatus status);

    List<Vehicle> findByCategoryId(Long categoryId);

    List<Vehicle> findByBrandAndModel(String brand, String model);

    /**
     * Busca vehículos disponibles para un rango de fechas específico.
     * Un vehículo está disponible si:
     * 1. Su estado es AVAILABLE
     * 2. No tiene alquileres activos que se superpongan con las fechas solicitadas
     */
    @Query("SELECT v FROM Vehicle v WHERE v.status = 'AVAILABLE' " +
            "AND v.id NOT IN (" +
            "  SELECT r.vehicle.id FROM Rental r " +
            "  WHERE r.status IN ('CONFIRMED', 'IN_PROGRESS') " +
            "  AND (r.startDate <= :endDate AND r.endDate >= :startDate)" +
            ")")
    List<Vehicle> findAvailableVehiclesForDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * Verifica si un vehículo específico está disponible para un rango de fechas.
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN false ELSE true END " +
            "FROM Rental r " +
            "WHERE r.vehicle.id = :vehicleId " +
            "AND r.status IN ('CONFIRMED', 'IN_PROGRESS') " +
            "AND (r.startDate <= :endDate AND r.endDate >= :startDate)")
    boolean isVehicleAvailableForDateRange(
            @Param("vehicleId") Long vehicleId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
