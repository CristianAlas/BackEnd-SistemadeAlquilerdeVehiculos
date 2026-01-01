package com.carrental.application.service.strategy;

import com.carrental.domain.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;

/**
 * Estrategia de descuento por temporada.
 * Aplica descuentos en temporadas bajas.
 */
@Slf4j
@Component
public class SeasonalDiscountStrategy implements DiscountStrategy{

    private static final BigDecimal LOW_SEASON_DISCOUNT_RATE = new BigDecimal("0.15"); // 15%
    private static final BigDecimal HIGH_SEASON_DISCOUNT_RATE = new BigDecimal("0.05"); // 5%

    @Override
    public BigDecimal calculateDiscount(BigDecimal subtotal, int rentalDays, User user) {
        LocalDate now = LocalDate.now();
        Month currentMonth = now.getMonth();

        BigDecimal discountRate;

        // Temporada baja: Mayo, Junio, Septiembre, Octubre
        if (isLowSeason(currentMonth)) {
            discountRate = LOW_SEASON_DISCOUNT_RATE;
            log.debug("Aplicando descuento de temporada baja: {}%", discountRate.multiply(new BigDecimal(100)));
        }
        // Temporada alta: Julio, Agosto, Diciembre
        else if (isHighSeason(currentMonth)) {
            discountRate = HIGH_SEASON_DISCOUNT_RATE;
            log.debug("Aplicando descuento de temporada alta: {}%", discountRate.multiply(new BigDecimal(100)));
        }
        // Temporada media
        else {
            discountRate = new BigDecimal("0.10"); // 10%
            log.debug("Aplicando descuento de temporada media: {}%", discountRate.multiply(new BigDecimal(100)));
        }

        // Descuento adicional por alquileres largos (más de 7 días)
        if (rentalDays > 7) {
            discountRate = discountRate.add(new BigDecimal("0.05")); // +5% adicional
            log.debug("Descuento adicional por alquiler largo: +5%");
        }

        BigDecimal discount = subtotal.multiply(discountRate);
        log.info("Descuento estacional calculado: ${} ({}%)", discount, discountRate.multiply(new BigDecimal(100)));

        return discount;
    }

    private boolean isLowSeason(Month month) {
        return month == Month.MAY || month == Month.JUNE ||
                month == Month.SEPTEMBER || month == Month.OCTOBER;
    }

    private boolean isHighSeason(Month month) {
        return month == Month.JULY || month == Month.AUGUST || month == Month.DECEMBER;
    }

    @Override
    public String getStrategyName() {
        return "Seasonal Discount";
    }
}
