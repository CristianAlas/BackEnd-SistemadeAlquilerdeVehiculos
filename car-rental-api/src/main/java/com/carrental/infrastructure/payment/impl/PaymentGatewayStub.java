package com.carrental.infrastructure.payment.impl;

import com.carrental.infrastructure.payment.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Implementación stub de la pasarela de pagos.
 * Esta implementación simula pagos exitosos.
 *
 * NOTA: Reemplazar con implementación real cuando se integre
 * una pasarela de pagos real (Stripe, PayPal, etc.)
 */
@Slf4j
@Service
public class PaymentGatewayStub implements PaymentGateway {

    @Override
    public PaymentResult processPayment(Long rentalId, BigDecimal amount, String paymentMethodId) {
        log.info("Procesando pago stub para alquiler {} - Monto: ${}", rentalId, amount);

        // Simular procesamiento exitoso
        return PaymentResult.builder()
                .paymentId(UUID.randomUUID().toString())
                .success(true)
                .amount(amount)
                .currency("USD")
                .status(PaymentStatus.SUCCEEDED)
                .message("Pago procesado exitosamente (SIMULADO)")
                .processedAt(LocalDateTime.now())
                .transactionId("TXN-" + UUID.randomUUID().toString())
                .build();
    }

    @Override
    public PaymentIntent createPaymentIntent(Long rentalId, BigDecimal amount) {
        log.info("Creando payment intent stub para alquiler {} - Monto: ${}", rentalId, amount);

        return PaymentIntent.builder()
                .intentId(UUID.randomUUID().toString())
                .amount(amount)
                .currency("USD")
                .clientSecret("secret_" + UUID.randomUUID().toString())
                .status(PaymentStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Override
    public PaymentResult confirmPaymentIntent(String paymentIntentId) {
        log.info("Confirmando payment intent stub: {}", paymentIntentId);

        return PaymentResult.builder()
                .paymentId(paymentIntentId)
                .success(true)
                .status(PaymentStatus.SUCCEEDED)
                .message("Payment intent confirmado exitosamente (SIMULADO)")
                .processedAt(LocalDateTime.now())
                .build();
    }

    @Override
    public RefundResult processRefund(String paymentId, BigDecimal amount) {
        log.info("Procesando reembolso stub para pago {} - Monto: ${}", paymentId, amount);

        return RefundResult.builder()
                .refundId(UUID.randomUUID().toString())
                .success(true)
                .amount(amount)
                .message("Reembolso procesado exitosamente (SIMULADO)")
                .processedAt(LocalDateTime.now())
                .build();
    }

    @Override
    public PaymentStatus getPaymentStatus(String paymentId) {
        log.info("Consultando estado de pago stub: {}", paymentId);
        return PaymentStatus.SUCCEEDED;
    }
}
