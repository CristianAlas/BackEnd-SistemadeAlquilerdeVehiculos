package com.carrental.infrastructure.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa el resultado de un procesamiento de pago.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResult {
    private String paymentId;
    private boolean success;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus status;
    private String message;
    private String errorCode;
    private LocalDateTime processedAt;
    private String transactionId;
}
