package com.ypc.payment_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ypc.payment_service.gateway.SimulatedBankGateway;
import com.ypc.payment_service.repository.IdempotencyKeyRepository;
import com.ypc.payment_service.repository.OutboxEventRepository;
import com.ypc.payment_service.repository.PaymentRepository;
import com.ypc.payment_service.requestDtos.CreatePaymentRequest;
import com.ypc.payment_service.responseDtos.PaymentResponse;

/**
 * Service implementation coordinating payment persistence, idempotency,
 * outbox events, and the simulated bank gateway.
 */
public class PaymentServiceImpl implements PaymentService {

    // Repositories and gateway used to coordinate the payment workflow.
    private final PaymentRepository paymentRepo;
    private final IdempotencyKeyRepository idempotencyRepo;
    private final OutboxEventRepository outboxRepo;
    private final SimulatedBankGateway gateway;
    private final ObjectMapper objectMapper;

    /**
     * Creates a payment service with its required persistence and gateway dependencies.
     *
     * @param paymentRepo repository for persisted payment records
     * @param idempotencyRepo repository for idempotency keys and responses
     * @param outboxRepo repository for transactional outbox events
     * @param gateway simulated bank gateway used to process charges
     * @param objectMapper serializer used to create JSON event and response data
     */
    PaymentServiceImpl(PaymentRepository paymentRepo,
                          IdempotencyKeyRepository idempotencyRepo,
                          OutboxEventRepository outboxRepo,
                          SimulatedBankGateway gateway,
                          ObjectMapper objectMapper) {
        this.paymentRepo = paymentRepo;
        this.idempotencyRepo = idempotencyRepo;
        this.outboxRepo = outboxRepo;
        this.gateway = gateway;
        this.objectMapper = objectMapper;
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
        // TODO: Coordinate idempotency lookup, payment persistence, gateway charging,
        // and transactional outbox event creation.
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
