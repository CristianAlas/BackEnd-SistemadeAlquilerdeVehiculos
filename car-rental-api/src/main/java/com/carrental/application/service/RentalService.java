package com.carrental.application.service;

import com.carrental.application.dto.request.RentalRequest;
import com.carrental.application.dto.response.RentalResponse;
import com.carrental.application.mapper.RentalMapper;
import com.carrental.application.service.strategy.DiscountStrategy;
import com.carrental.domain.entity.Rental;
import com.carrental.domain.entity.User;
import com.carrental.domain.entity.Vehicle;
import com.carrental.domain.entity.enums.RentalStatus;
import com.carrental.domain.repository.RentalRepository;
import com.carrental.domain.repository.UserRepository;
import com.carrental.domain.repository.VehicleRepository;
import com.carrental.exception.InvalidDateRangeException;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.exception.VehicleNotAvailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * Servicio para gestionar alquileres de vehículos.
 * Implementa la lógica de negocio compleja de reservas.
 *
 * @author Car Rental Team
 * @version 1.0
 */
@Slf4j
@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final RentalMapper rentalMapper;
    private final DiscountStrategy discountStrategy;

    public RentalService(
            RentalRepository rentalRepository,
            VehicleRepository vehicleRepository,
            UserRepository userRepository,
            RentalMapper rentalMapper,
            @Qualifier("noDiscountStrategy") DiscountStrategy discountStrategy
    ) {
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.rentalMapper = rentalMapper;
        this.discountStrategy = discountStrategy;
    }

    private static final BigDecimal TAX_RATE = new BigDecimal("0.13"); // 13% IVA

    /**
     * Crea una nueva reserva de alquiler.
     * Verifica disponibilidad y calcula costos automáticamente.
     *
     * @param request datos de la reserva
     * @return reserva creada
     */
    @Transactional
    public RentalResponse createRental(RentalRequest request) {
        log.info("Creando nueva reserva para vehículo ID: {}", request.getVehicleId());

        // 1. Validar fechas
        validateDates(request.getStartDate(), request.getEndDate());

        // 2. Obtener usuario autenticado
        User user = getCurrentAuthenticatedUser();

        // 3. Obtener vehículo y verificar disponibilidad
        Vehicle vehicle = getAndValidateVehicle(request.getVehicleId(),
                request.getStartDate(), request.getEndDate());

        // 4. Crear entidad Rental
        Rental rental = buildRental(request, user, vehicle);

        // 5. Calcular costos
        calculateRentalCosts(rental, user);

        // 6. Guardar reserva
        Rental savedRental = rentalRepository.save(rental);
        log.info("Reserva creada exitosamente con ID: {} para usuario: {}",
                savedRental.getId(), user.getEmail());

        return rentalMapper.toResponse(savedRental);
    }

    /**
     * Valida que las fechas sean correctas.
     */
    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate.isBefore(LocalDate.now())) {
            throw new InvalidDateRangeException("La fecha de inicio no puede ser anterior a hoy");
        }

        if (endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
            throw new InvalidDateRangeException(
                    "La fecha de fin debe ser posterior a la fecha de inicio");
        }

        log.debug("Fechas validadas correctamente: {} a {}", startDate, endDate);
    }

    /**
     * Obtiene el usuario autenticado actual.
     */
    private User getCurrentAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuario no encontrado: " + email));
    }

    /**
     * Obtiene y valida la disponibilidad del vehículo.
     */
    private Vehicle getAndValidateVehicle(Long vehicleId, LocalDate startDate, LocalDate endDate) {
        // Buscar vehículo
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehículo no encontrado con ID: " + vehicleId));

        // Verificar estado del vehículo
        if (!vehicle.isAvailable()) {
            throw new VehicleNotAvailableException(
                    "El vehículo no está disponible. Estado actual: " + vehicle.getStatus());
        }

        // Verificar disponibilidad por fechas
        boolean isAvailable = vehicleRepository.isVehicleAvailableForDateRange(
                vehicleId, startDate, endDate);

        if (!isAvailable) {
            throw new VehicleNotAvailableException(
                    "El vehículo ya tiene reservas para las fechas seleccionadas");
        }

        log.debug("Vehículo {} disponible para las fechas solicitadas", vehicleId);
        return vehicle;
    }

    /**
     * Construye la entidad Rental inicial.
     */
    private Rental buildRental(RentalRequest request, User user, Vehicle vehicle) {
        Rental rental = Rental.builder()
                .user(user)
                .vehicle(vehicle)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .pricePerDay(vehicle.getPricePerDay())
                .status(RentalStatus.PENDING)
                .notes(request.getNotes())
                .build();

        // Calcular días de alquiler
        rental.calculateRentalDays();

        return rental;
    }

    /**
     * Calcula todos los costos del alquiler incluyendo descuentos e impuestos.
     */
    private void calculateRentalCosts(Rental rental, User user) {
        // Calcular subtotal
        rental.calculateSubtotal();
        BigDecimal subtotal = rental.getSubtotal();

        log.debug("Subtotal calculado: ${}", subtotal);

        // Aplicar descuento usando la estrategia configurada
        BigDecimal discount = discountStrategy.calculateDiscount(
                subtotal, rental.getRentalDays(), user);
        rental.setDiscount(discount);

        log.info("Aplicando estrategia de descuento: {}. Descuento: ${}",
                discountStrategy.getStrategyName(), discount);

        // Calcular impuestos sobre (subtotal - descuento)
        BigDecimal taxableAmount = subtotal.subtract(discount);
        BigDecimal taxes = taxableAmount.multiply(TAX_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        rental.setTaxes(taxes);

        log.debug("Impuestos calculados ({}%): ${}", TAX_RATE.multiply(new BigDecimal(100)), taxes);

        // Calcular total
        rental.calculateTotalCost();

        log.info("Costos finales - Subtotal: ${}, Descuento: ${}, Impuestos: ${}, Total: ${}",
                subtotal, discount, taxes, rental.getTotalCost());
    }

    /**
     * Obtiene una reserva por su ID.
     */
    @Transactional(readOnly = true)
    public RentalResponse getRentalById(Long id) {
        log.debug("Buscando reserva con ID: {}", id);

        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reserva no encontrada con ID: " + id));

        return rentalMapper.toResponse(rental);
    }

    /**
     * Obtiene todas las reservas del usuario autenticado.
     */
    @Transactional(readOnly = true)
    public List<RentalResponse> getCurrentUserRentals() {
        User user = getCurrentAuthenticatedUser();
        log.debug("Obteniendo reservas del usuario: {}", user.getEmail());

        List<Rental> rentals = rentalRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        return rentalMapper.toResponseList(rentals);
    }

    /**
     * Obtiene todas las reservas (solo para ADMIN).
     */
    @Transactional(readOnly = true)
    public List<RentalResponse> getAllRentals() {
        log.debug("Obteniendo todas las reservas");

        List<Rental> rentals = rentalRepository.findAll();
        return rentalMapper.toResponseList(rentals);
    }

    /**
     * Confirma una reserva pendiente.
     */
    @Transactional
    public RentalResponse confirmRental(Long id) {
        log.info("Confirmando reserva ID: {}", id);

        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reserva no encontrada con ID: " + id));

        if (rental.getStatus() != RentalStatus.PENDING) {
            throw new IllegalStateException(
                    "Solo se pueden confirmar reservas en estado PENDING");
        }

        rental.confirm();
        rental.getVehicle().markAsRented();

        Rental confirmedRental = rentalRepository.save(rental);
        vehicleRepository.save(rental.getVehicle());

        log.info("Reserva {} confirmada exitosamente", id);
        return rentalMapper.toResponse(confirmedRental);
    }

    /**
     * Inicia un alquiler confirmado.
     */
    @Transactional
    public RentalResponse startRental(Long id) {
        log.info("Iniciando alquiler ID: {}", id);

        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reserva no encontrada con ID: " + id));

        if (rental.getStatus() != RentalStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Solo se pueden iniciar alquileres confirmados");
        }

        rental.markAsInProgress();
        Rental startedRental = rentalRepository.save(rental);

        log.info("Alquiler {} iniciado exitosamente", id);
        return rentalMapper.toResponse(startedRental);
    }

    /**
     * Completa un alquiler activo.
     */
    @Transactional
    public RentalResponse completeRental(Long id, LocalDate returnDate) {
        log.info("Completando alquiler ID: {}", id);

        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reserva no encontrada con ID: " + id));

        if (rental.getStatus() != RentalStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "Solo se pueden completar alquileres en progreso");
        }

        rental.complete(returnDate != null ? returnDate : LocalDate.now());
        rental.getVehicle().markAsAvailable();

        Rental completedRental = rentalRepository.save(rental);
        vehicleRepository.save(rental.getVehicle());

        log.info("Alquiler {} completado exitosamente. Cargo por retraso: ${}",
                id, rental.getLateFee() != null ? rental.getLateFee() : 0);

        return rentalMapper.toResponse(completedRental);
    }

    /**
     * Cancela una reserva.
     */
    @Transactional
    public RentalResponse cancelRental(Long id) {
        log.info("Cancelando reserva ID: {}", id);

        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reserva no encontrada con ID: " + id));

        if (rental.getStatus() == RentalStatus.COMPLETED ||
                rental.getStatus() == RentalStatus.CANCELLED) {
            throw new IllegalStateException(
                    "No se puede cancelar una reserva completada o ya cancelada");
        }

        rental.cancel();

        // Si el vehículo estaba marcado como alquilado, volverlo a disponible
        if (rental.getVehicle().getStatus() ==
                com.carrental.domain.entity.enums.VehicleStatus.RENTED) {
            rental.getVehicle().markAsAvailable();
            vehicleRepository.save(rental.getVehicle());
        }

        Rental cancelledRental = rentalRepository.save(rental);
        log.info("Reserva {} cancelada exitosamente", id);

        return rentalMapper.toResponse(cancelledRental);
    }

    /**
     * Obtiene alquileres vencidos.
     */
    @Transactional(readOnly = true)
    public List<RentalResponse> getOverdueRentals() {
        log.debug("Buscando alquileres vencidos");

        List<Rental> rentals = rentalRepository.findOverdueRentals(LocalDate.now());
        log.info("Se encontraron {} alquileres vencidos", rentals.size());

        return rentalMapper.toResponseList(rentals);
    }
}
