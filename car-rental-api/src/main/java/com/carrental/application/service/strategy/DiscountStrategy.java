package com.carrental.application.service.strategy;

import com.carrental.domain.entity.User;
import java.math.BigDecimal;

/**
 * Estrategia base para aplicar descuentos.
 * Permite implementar diferentes tipos de descuentos de forma flexible.
 */
public interface DiscountStrategy {

    /**
     * Calcula el descuento a aplicar.
     * @param subtotal subtotal del alquiler
     * @param rentalDays número de días de alquiler
     * @param user usuario que realiza el alquiler
     * @return monto del descuento
     */

    BigDecimal calculateDiscount(BigDecimal subtotal, int rentalDays, User user);

    /**
     * Obtiene el nombre de la estrategia.
     * @return nombre de la estrategia
     */
    String getStrategyName();
}
