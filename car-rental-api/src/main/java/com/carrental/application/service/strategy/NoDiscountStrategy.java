package com.carrental.application.service.strategy;

import com.carrental.domain.entity.User;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Estrategia sin descuento.
 */
@Component
public class NoDiscountStrategy implements DiscountStrategy {

    @Override
    public BigDecimal calculateDiscount(BigDecimal subtotal, int rentalDays, User user) {
        return BigDecimal.ZERO;
    }

    @Override
    public String getStrategyName() {
        return "No Discount";
    }
}
