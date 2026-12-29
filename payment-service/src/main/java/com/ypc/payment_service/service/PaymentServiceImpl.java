package com.ypc.payment_service.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

import org.springframework.stereotype.Service;

import com.ypc.payment_service.gateway.SimulatedBankGateway;
import com.ypc.payment_service.requestDtos.CreatePaymentRequest;
import com.ypc.payment_service.responseDtos.PaymentResponse;


/**
 * FIX (No @Transactional on this orchestrator class):
 * Keeping processPayment() non-transactional ensures we NEVER hold a PostgreSQL
 * connection open while waiting on the external bank API (prevents HikariCP
 * connection pool exhaustion when the gateway is slow or down).
 */

@Service
public class PaymentServiceImpl implements PaymentService {

    // Persistence operations run in short, separate transactions.
    private final PaymentPersistenceService persistenceService;

    // External gateway used to charge or fail the payment.
    private final SimulatedBankGateway gateway;

    /**
     * Creates the payment orchestrator with persistence and gateway dependencies.
     *
     * @param persistenceService service for short transactional database operations
     * @param gateway simulated bank gateway used to process the charge
     */
    public PaymentServiceImpl(PaymentPersistenceService persistenceService,
                              SimulatedBankGateway gateway) {
        this.persistenceService = persistenceService;
        this.gateway = gateway;
    }

    /**
     * Processes a payment request using the caller's idempotency key.
     *
     * <p>It first records or reuses idempotency state, calls the external gateway
     * without an open database transaction, and then persists the final result.</p>
     *
     * @param idempotencyKey key used to identify repeated payment requests
     * @param request payment details submitted by the caller
     * @return the processed payment response
     */
    @Override
    public PaymentResponse processPayment(String idempotencyKey, CreatePaymentRequest request) {
        // Hash the request fields to detect reuse of an idempotency key with different data.
        String requestHash = sha256(request.accountId() + "|" + request.merchantId()
                + "|" + request.amount().toPlainString() + "|" + request.currency());

        // STEP 1 (Separate bean call -> @Transactional IS active via Spring proxy):
        // Check idempotency key, save PENDING payment, then IMMEDIATELY release DB connection.
        var init = persistenceService.initiatePayment(idempotencyKey, requestHash, request);
        if (init.cachedResponse() != null) {
            // Duplicate retry: return the original response instead of charging again.
            return init.cachedResponse();
        }

        // STEP 2 (NO DB transaction active):
        // Call external bank gateway safely. Even if it hangs for 10 seconds,
        // ZERO database connections are blocked!
        String status;
        String gatewayRef = null;
        String failureReason = null;
        try {
            gatewayRef = gateway.charge(request.accountId(), request.amount(), request.currency());
            status = "SUCCEEDED";
        } catch (Exception ex) {
            // Convert gateway failures into a persisted failed-payment outcome.
            status = "FAILED";
            failureReason = ex.getMessage();
        }

        // STEP 3 (Separate bean call -> fresh short @Transactional):
        // Commit final payment status + outbox event + COMPLETED idempotency key atomically.
        return persistenceService.finalizePayment(
                init.paymentId(), idempotencyKey, status, gatewayRef, failureReason);
    }

    /**
     * Generates a lowercase hexadecimal SHA-256 digest of the supplied text.
     *
     * @param input text to hash using UTF-8 encoding
     * @return SHA-256 digest encoded as hexadecimal
     * @throws RuntimeException if the JVM cannot provide the SHA-256 algorithm
     */
    public String sha256(String input) {
        try {
            // Convert the text to UTF-8 bytes before calculating the digest.
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(input.getBytes(StandardCharsets.UTF_8));
            // Format each digest byte as a two-character lowercase hexadecimal value.
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
