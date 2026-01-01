package com.carrental.infrastructure.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa un intent de pago.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentIntent {
    private String intentId;
    private BigDecimal amount;
    private String currency;
    private String clientSecret;
    private PaymentStatus status;
    private LocalDateTime createdAt;
}
