package com.carrental.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.carrental.domain.entity.Rental;
import com.carrental.domain.entity.enums.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {

    List<Rental> findByUserId(Long userId);

    List<Rental> findByVehicleId(Long vehicleId);

    List<Rental> findByStatus(RentalStatus status);

    /**
     * Encuentra todos los alquileres de un usuario ordenados por fecha de creación.
     */
    List<Rental> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * Encuentra alquileres activos (confirmados o en progreso) de un usuario.
     */
    @Query("SELECT r FROM Rental r WHERE r.user.id = :userId " +
            "AND r.status IN ('CONFIRMED', 'IN_PROGRESS') " +
            "ORDER BY r.startDate DESC")
    List<Rental> findActiveRentalsByUserId(@Param("userId") Long userId);

    /**
     * Encuentra alquileres vencidos que no han sido devueltos.
     */
    @Query("SELECT r FROM Rental r WHERE r.status = 'IN_PROGRESS' " +
            "AND r.endDate < :currentDate")
    List<Rental> findOverdueRentals(@Param("currentDate") LocalDate currentDate);

    /**
     * Encuentra alquileres por rango de fechas.
     */
    @Query("SELECT r FROM Rental r WHERE r.startDate >= :startDate " +
            "AND r.endDate <= :endDate " +
            "ORDER BY r.startDate DESC")
    List<Rental> findByDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
