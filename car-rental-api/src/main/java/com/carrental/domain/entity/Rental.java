package com.carrental.domain.entity;

import com.carrental.domain.entity.enums.RentalStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Entidad que representa un alquiler de vehículo.
 *
 * @author Car Rental Team
 * @version 1.0
 */
@Entity
@Table(name = "rentals", indexes = {
        @Index(name = "idx_user", columnList = "user_id"),
        @Index(name = "idx_vehicle", columnList = "vehicle_id"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_dates", columnList = "startDate, endDate")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación con User
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Relación con Vehicle
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerDay;

    @Column(nullable = false)
    private Integer rentalDays;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal discount = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal taxes = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCost;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private RentalStatus status = RentalStatus.PENDING;

    @Column(length = 1000)
    private String notes;

    private LocalDate actualReturnDate;

    @Column(precision = 10, scale = 2)
    private BigDecimal lateFee;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        // Calcular días de alquiler si no se ha establecido
        if (rentalDays == null) {
            calculateRentalDays();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Calcula el número de días de alquiler.
     */
    public void calculateRentalDays() {
        if (startDate != null && endDate != null) {
            this.rentalDays = (int) ChronoUnit.DAYS.between(startDate, endDate);
            if (this.rentalDays < 1) {
                this.rentalDays = 1; // Mínimo 1 día
            }
        }
    }

    /**
     * Calcula el subtotal del alquiler (días * precio por día).
     */
    public void calculateSubtotal() {
        if (rentalDays != null && pricePerDay != null) {
            this.subtotal = pricePerDay.multiply(new BigDecimal(rentalDays));
        }
    }

    /**
     * Calcula el costo total del alquiler incluyendo descuentos y taxes.
     */
    public void calculateTotalCost() {
        if (subtotal != null) {
            BigDecimal discountAmount = discount != null ? discount : BigDecimal.ZERO;
            BigDecimal taxAmount = taxes != null ? taxes : BigDecimal.ZERO;

            this.totalCost = subtotal
                    .subtract(discountAmount)
                    .add(taxAmount);

            // Si hay lateFee, añadirlo
            if (lateFee != null && lateFee.compareTo(BigDecimal.ZERO) > 0) {
                this.totalCost = this.totalCost.add(lateFee);
            }
        }
    }

    /**
     * Confirma el alquiler.
     */
    public void confirm() {
        this.status = RentalStatus.CONFIRMED;
    }

    /**
     * Marca el alquiler como en progreso.
     */
    public void markAsInProgress() {
        this.status = RentalStatus.IN_PROGRESS;
    }

    /**
     * Completa el alquiler.
     * @param returnDate fecha de devolución real
     */
    public void complete(LocalDate returnDate) {
        this.actualReturnDate = returnDate;
        this.status = RentalStatus.COMPLETED;

        // Calcular cargo por retraso si aplica
        if (returnDate.isAfter(endDate)) {
            long daysLate = ChronoUnit.DAYS.between(endDate, returnDate);
            BigDecimal dailyLateFee = pricePerDay.multiply(new BigDecimal("1.5")); // 150% del precio diario
            this.lateFee = dailyLateFee.multiply(new BigDecimal(daysLate));
            calculateTotalCost(); // Recalcular el total
        }
    }

    /**
     * Cancela el alquiler.
     */
    public void cancel() {
        this.status = RentalStatus.CANCELLED;
    }

    /**
     * Verifica si el alquiler está activo.
     * @return true si está confirmado o en progreso
     */
    public boolean isActive() {
        return status == RentalStatus.CONFIRMED || status == RentalStatus.IN_PROGRESS;
    }

    /**
     * Verifica si hay retraso en la devolución.
     * @return true si la fecha actual es posterior a la fecha de fin
     */
    public boolean isOverdue() {
        return status == RentalStatus.IN_PROGRESS && LocalDate.now().isAfter(endDate);
    }
}
