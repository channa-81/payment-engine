package com.ypc.payment_service.gateway;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Component;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

/**
 * Simulates a bank gateway for payment charges.
 *
 * <p>The gateway can fail deterministically for a specific amount and uses
 * Resilience4j retry and circuit-breaker policies for protected calls.</p>
 */
@Component
public class SimulatedBankGateway {
    /**
     * Attempts to charge the simulated bank for the supplied account and amount.
     *
     * @param accountId identifier of the account to charge
     * @param amount payment amount
     * @param currency currency code for the payment
     * @return a generated gateway transaction identifier
     * @throws RuntimeException when the simulated gateway timeout is triggered
     */
    @Retry(name = "bankGateway")
    @CircuitBreaker(name = "bankGateway", fallbackMethod = "fallbackCharge")
    public String charge(String accountId, BigDecimal amount, String currency) {
        // Use 999.99 as a deterministic test case for gateway failure.
        if(amount.compareTo(new BigDecimal("999.99"))== 0) {
            throw new RuntimeException("Bank gateway timeout (simulated)");
        }
        // Generate a short transaction identifier for a successful charge.
        return "GW-"+ UUID.randomUUID().toString().substring(0,8).toUpperCase();
    }

    /**
     * Handles a charge failure after the configured resilience policies are exhausted.
     *
     * @param accountId identifier of the account that could not be charged
     * @param amount payment amount that could not be processed
     * @param currency currency code for the payment
     * @param t underlying failure reported by the bank gateway call
     * @throws IllegalStateException with the gateway outage details and original cause
     */
    public String fallbackCharge(String accountId, BigDecimal amount, String currency, Throwable t) {
        // Hide raw gateway behavior behind a stable, user-facing service exception.
        throw new IllegalStateException("Bank gateway is currently unavailable. Please try again later."+ t.getMessage(), t);
    }
}
