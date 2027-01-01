package com.ypc.payment_service.requestDtos;
import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating a payment.
 *
 * @param accountId identifier of the account from which the payment is made
 * @param merchantId identifier of the merchant receiving the payment
 * @param amount payment amount, which must be at least 0.01
 * @param currency three-character currency code
 */
public record CreatePaymentRequest(
    @NotBlank String accountId,
    @NotBlank String merchantId,
    @NotNull @DecimalMin("0.01") BigDecimal amount,
    @NotBlank @Size(min = 3, max = 3) String currency
    ) {}
