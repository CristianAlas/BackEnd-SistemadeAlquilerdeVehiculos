package com.carrental.infrastructure.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa el resultado de un reembolso.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundResult {
    private String refundId;
    private boolean success;
    private BigDecimal amount;
    private String message;
    private LocalDateTime processedAt;
}
