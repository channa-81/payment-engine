package com.ypc.payment_service.responseDtos;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * API response containing the details of a processed or recorded payment.
 *
 * @param paymentId unique identifier assigned to the payment
 * @param accountId identifier of the account associated with the payment
 * @param merchnatId identifier of the merchant involved in the payment
 * @param amount monetary amount of the payment
 * @param currency currency code used for the payment
 * @param status current processing status of the payment
 * @param gatewayRef reference returned by the external payment gateway
 * @param createAt instant when the payment record was created
 */
public record PaymentResponse(
    UUID paymentId,
    String accountId,
    String merchnatId,
    BigDecimal amount,
    String currency,
    String status,
    String gatewayRef,
    Instant createAt
) {

    public PaymentResponse(UUID id, String accountId2, String merchantId, BigDecimal amount2, String currency2,
            String status2, String gatewayRef2, String failureReason, Instant createdAt, Instant updatedAt) {
        this(id, accountId2, merchantId, amount2, currency2, status2, gatewayRef2, createdAt);
    }
}
