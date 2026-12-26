package com.ypc.payment_service.service;

import com.ypc.payment_service.requestDtos.CreatePaymentRequest;
import com.ypc.payment_service.responseDtos.PaymentResponse;

/**
 * Defines payment processing operations used by the application.
 */
public interface PaymentService {
    /**
     * Processes a payment while enforcing the supplied idempotency key.
     *
     * @param idempotencyKey unique key identifying this payment request
     * @param request payment details submitted by the caller
     * @return the resulting payment response
     */
    PaymentResponse processPayment(String idempotencyKey, CreatePaymentRequest request);

    /**
     * Calculates a deterministic SHA-256 hash for the supplied text.
     *
     * @param input text to hash
     * @return lowercase hexadecimal SHA-256 hash
     */
    String sha256(String input);
}
