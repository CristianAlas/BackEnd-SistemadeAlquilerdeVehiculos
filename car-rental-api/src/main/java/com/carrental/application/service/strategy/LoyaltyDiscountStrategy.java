package com.carrental.application.service.strategy;

import com.carrental.domain.entity.Rental;
import com.carrental.domain.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Estrategia de descuento por lealtad.
 * Aplica descuentos basados en el historial de alquileres del cliente.
 */
@Slf4j
@Component
public class LoyaltyDiscountStrategy implements DiscountStrategy {

    private static final BigDecimal TIER1_DISCOUNT = new BigDecimal("0.05"); // 5% (1-2 alquileres)
    private static final BigDecimal TIER2_DISCOUNT = new BigDecimal("0.10"); // 10% (3-5 alquileres)
    private static final BigDecimal TIER3_DISCOUNT = new BigDecimal("0.15"); // 15% (6-9 alquileres)
    private static final BigDecimal TIER4_DISCOUNT = new BigDecimal("0.20"); // 20% (10+ alquileres)

    @Override
    public BigDecimal calculateDiscount(BigDecimal subtotal, int rentalDays, User user) {
        if (user == null || user.getRentals() == null) {
            log.debug("Usuario sin historial de alquileres, sin descuento");
            return BigDecimal.ZERO;
        }

        // Contar alquileres completados del usuario
        long completedRentals = user.getRentals().stream()
                .filter(rental -> rental.getStatus() == com.carrental.domain.entity.enums.RentalStatus.COMPLETED)
                .count();

        BigDecimal discountRate = calculateDiscountRate(completedRentals);
        BigDecimal discount = subtotal.multiply(discountRate);

        log.info("Usuario {} tiene {} alquileres completados. Descuento por lealtad: ${} ({}%)",
                user.getEmail(), completedRentals, discount, discountRate.multiply(new BigDecimal(100)));

        return discount;
    }

    private BigDecimal calculateDiscountRate(long completedRentals) {
        if (completedRentals >= 10) {
            return TIER4_DISCOUNT;
        } else if (completedRentals >= 6) {
            return TIER3_DISCOUNT;
        } else if (completedRentals >= 3) {
            return TIER2_DISCOUNT;
        } else if (completedRentals >= 1) {
            return TIER1_DISCOUNT;
        }
        return BigDecimal.ZERO;
    }

    @Override
    public String getStrategyName() {
        return "Loyalty Discount";
    }
}
