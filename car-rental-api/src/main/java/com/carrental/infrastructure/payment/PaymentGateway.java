package com.carrental.infrastructure.payment;

import java.math.BigDecimal;

/**
 * Interfaz para integración con pasarelas de pago.
 * Define los métodos necesarios para procesar pagos.
 *
 * Esta interfaz está preparada para futuras integraciones con:
 * - Stripe
 * - PayPal
 * - Mercado Pago
 * - Etc.
 *
 * @author Car Rental Team
 * @version 1.0
 */

public interface PaymentGateway {

    /**
     * Procesa un pago.
     * @param rentalId ID del alquiler
     * @param amount monto a cobrar
     * @param paymentMethodId ID del método de pago
     * @return resultado del pago
     */
    PaymentResult processPayment(Long rentalId, BigDecimal amount, String paymentMethodId);

    /**
     * Crea un intent de pago (para pagos con confirmación posterior).
     * @param rentalId ID del alquiler
     * @param amount monto a cobrar
     * @return intent de pago
     */
    PaymentIntent createPaymentIntent(Long rentalId, BigDecimal amount);

    /**
     * Confirma un intent de pago.
     * @param paymentIntentId ID del intent
     * @return resultado del pago
     */
    PaymentResult confirmPaymentIntent(String paymentIntentId);

    /**
     * Procesa un reembolso.
     * @param paymentId ID del pago original
     * @param amount monto a reembolsar
     * @return resultado del reembolso
     */
    RefundResult processRefund(String paymentId, BigDecimal amount);

    /**
     * Obtiene el estado de un pago.
     * @param paymentId ID del pago
     * @return estado del pago
     */
    PaymentStatus getPaymentStatus(String paymentId);
}
