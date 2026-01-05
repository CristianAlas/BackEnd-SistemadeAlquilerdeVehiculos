package com.carrental.domain.entity;

import com.carrental.domain.entity.enums.VehicleStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa un vehículo disponible para alquiler.
 *
 * @author Car Rental Team
 * @version 1.0
 */
@Entity
@Table(name = "vehicles", indexes = {
        @Index(name = "idx_license_plate", columnList = "licensePlate"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_category", columnList = "category_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String brand;

    @Column(nullable = false, length = 100)
    private String model;

    @Column(nullable = false)
    private Integer year;

    @Column(nullable = false, unique = true, length = 20)
    private String licensePlate;

    @Column(length = 50)
    private String color;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerDay;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private VehicleStatus status = VehicleStatus.AVAILABLE;

    private Integer mileage;

    @Column(nullable = false)
    @Builder.Default
    private Integer seats = 5;

    @Column(length = 50)
    private String transmission; // MANUAL, AUTOMATIC

    @Column(length = 50)
    private String fuelType; // GASOLINE, DIESEL, ELECTRIC, HYBRID

    @Column(length = 500)
    private String features; // Características adicionales

    @Column(length = 1000)
    private String description;

//    @Column(length = 500)
//    private String imageUrl;

    // Lista de URLs de imágenes
    @ElementCollection
    @CollectionTable(name= "vehicle_images", joinColumns = @JoinColumn(name="vehicle_id"))
    @Column(name = "image_url", length = 500)
    private List<String> imageUrls = new ArrayList<>();

    // Método helper para obtener la primera imagen (compatibilidad)
    public String getImageUrl() {
        return imageUrls != null && !imageUrls.isEmpty() ? imageUrls.get(0) : null;
    }

    public void setImageUrl(String imageUrl) {
        if (this.imageUrls == null) {
            this.imageUrls = new ArrayList<>();
        }
        if (imageUrl != null && !imageUrl.isEmpty()) {
            this.imageUrls.clear();
            this.imageUrls.add(imageUrl);
        }
    }

    // Relación con Category
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // Relación con Rentals
    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Rental> rentals;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Verifica si el vehículo está disponible para alquiler.
     * @return true si está disponible, false en caso contrario
     */
    public boolean isAvailable() {
        return status == VehicleStatus.AVAILABLE;
    }

    /**
     * Marca el vehículo como alquilado.
     */
    public void markAsRented() {
        this.status = VehicleStatus.RENTED;
    }

    /**
     * Marca el vehículo como disponible.
     */
    public void markAsAvailable() {
        this.status = VehicleStatus.AVAILABLE;
    }

    /**
     * Marca el vehículo como en mantenimiento.
     */
    public void markAsUnderMaintenance() {
        this.status = VehicleStatus.UNDER_MAINTENANCE;
    }

    /**
     * Obtiene el nombre completo del vehículo.
     * @return nombre completo (marca + modelo + año)
     */
    public String getFullName() {
        return brand + " " + model + " " + year;
    }
}
