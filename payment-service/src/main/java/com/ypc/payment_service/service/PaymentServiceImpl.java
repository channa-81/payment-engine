package com.ypc.payment_service.service;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ypc.payment_service.gateway.SimulatedBankGateway;
import com.ypc.payment_service.repository.IdempotencyKeyRepository;
import com.ypc.payment_service.repository.OutboxEventRepository;
import com.ypc.payment_service.repository.PaymentRepository;
import com.ypc.payment_service.requestDtos.CreatePaymentRequest;
import com.ypc.payment_service.responseDtos.PaymentResponse;

import jakarta.transaction.Transactional;

/**
 * FIX (No @Transactional on this orchestrator class):
 * Keeping processPayment() non-transactional ensures we NEVER hold a PostgreSQL
 * connection open while waiting on the external bank API (prevents HikariCP
 * connection pool exhaustion when the gateway is slow or down).
 */

@Service
public class PaymentServiceImpl implements PaymentService {

     private final PaymentPersistenceService persistenceService;
    private final SimulatedBankGateway gateway;

    public PaymentServiceImpl(PaymentPersistenceService persistenceService,
                          SimulatedBankGateway gateway) {
        this.persistenceService = persistenceService;
        this.gateway = gateway;
    }



    /**
     * Processes a payment request using the caller's idempotency key.
     *
     * <p>The implementation is expected to reuse a completed result for duplicate
     * requests and prevent conflicting requests from using the same idempotency key.</p>
     *
     * @param idempotencyKey key used to identify repeated payment requests
     * @param request payment details submitted by the caller
     * @return the processed payment response
     * @throws UnsupportedOperationException until the payment workflow is implemented
     */
    @Override
    public PaymentResponse processPayment(String idempotencyKey, CreatePaymentRequest request) {

        String requestHash = sha256(request.accountId() + "|" + request.merchantId()
                + "|" + request.amount().toPlainString() + "|" + request.currency());

        // STEP 1 (Separate bean call -> @Transactional IS active via Spring proxy):
        // Check idempotency key, save PENDING payment, then IMMEDIATELY release DB connection.
        var init = persistenceService.initiatePayment(idempotencyKey, requestHash, request);
        if (init.cachedResponse() != null) {
            return init.cachedResponse(); // Duplicate retry — return cached response immediately
        }
        // STEP 2 (NO DB transaction active):
        // Call external bank gateway safely. Even if it hangs for 10 seconds,
        // ZERO database connections are blocked!


        
        throw new UnsupportedOperationException("Unimplemented method 'processPayment'");
    }
    

    /**
     * Generates a lowercase hexadecimal SHA-256 digest of the supplied text.
     *
     * @param input text to hash using UTF-8 encoding
     * @return SHA-256 digest encoded as hexadecimal
     * @throws RuntimeException if the JVM cannot provide the SHA-256 algorithm
     */
    @Override
    public String sha256(String input) {
        try {
            // Encode the input as UTF-8 before applying the SHA-256 digest.
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * hash.length);
            for (byte b : hash) {
                // Convert each byte to two hexadecimal characters.
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    

}
