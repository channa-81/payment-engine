package com.ypc.payment_service.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ypc.payment_service.entity.IdempotencyKeyEntity;
import com.ypc.payment_service.entity.OutboxEventEntity;
import com.ypc.payment_service.entity.PaymentEntity;
import com.ypc.payment_service.repository.IdempotencyKeyRepository;
import com.ypc.payment_service.repository.OutboxEventRepository;
import com.ypc.payment_service.repository.PaymentRepository;
import com.ypc.payment_service.requestDtos.CreatePaymentRequest;
import com.ypc.payment_service.responseDtos.InitResult;
import com.ypc.payment_service.responseDtos.PaymentResponse;

import jakarta.transaction.Transactional;

/**
 * FIX (Self-Invocation Trap):
 * @Transactional methods live in this SEPARATE @Service bean so that calls from
 * PaymentService pass through Spring's proxy ("front door") and actually start
 * a real database transaction. If these methods lived inside PaymentService and
 * were called via this.initiatePayment(), Spring would silently ignore @Transactional.
 */

@Service
public class PaymentPersistenceServiceImpl implements PaymentPersistenceService {

    private static final Logger log = LoggerFactory.getLogger(PaymentPersistenceServiceImpl.class);
    
    // Persistence dependencies used to coordinate payment and idempotency state.
    private final PaymentRepository paymentRepo;
    private final IdempotencyKeyRepository idempotencyRepo;
    private final OutboxEventRepository outboxRepo;
    private final ObjectMapper objectMapper;

    /**
     * Creates the persistence service with its required repositories and serializer.
     *
     * @param paymentRepo repository for payment records
     * @param idempotencyRepo repository for idempotency keys and cached responses
     * @param outboxRepo repository for transactional outbox events
     * @param objectMapper serializer used for cached responses and event payloads
     */
    public PaymentPersistenceServiceImpl(PaymentRepository paymentRepo,
                                     IdempotencyKeyRepository idempotencyRepo,
                                     OutboxEventRepository outboxRepo,
                                     ObjectMapper objectMapper) {
        this.paymentRepo = paymentRepo;
        this.idempotencyRepo = idempotencyRepo;
        this.outboxRepo = outboxRepo;
        this.objectMapper = objectMapper;
    }

    /**
     * FIX Step 1 (Short DB Transaction ~2-5ms):
     * Claim the idempotency key and save the payment as PENDING, then commit
     * and IMMEDIATELY release the DB connection back to HikariCP before any
     * slow external bank API call happens.
     */
    @Transactional
    public InitResult initiatePayment(String idempotencyKey, String requestHash, CreatePaymentRequest request) {
        // Reuse or validate an existing idempotency record before starting new work.
        var existingOpt = idempotencyRepo.findById(idempotencyKey);
        if(existingOpt.isPresent()) {
            IdempotencyKeyEntity existing = existingOpt.get();
            // Reject if the same key is reused with a different payment payload.
            if(!existing.getRequestHash().equals(requestHash)) {
                log.atWarn()
                        .addKeyValue("eventName", "payment.idempotency.conflict")
                        .addKeyValue("reason", "request_hash_mismatch")
                        .log("Idempotency key reused with a different request");
                throw new IllegalArgumentException("Idempotency key already used with a different request");
            }
            // Return the original result for a completed request so it is not charged twice.
            if("COMPLETED".equals(existing.getStatus())) {
                try {
                    PaymentResponse cached = objectMapper.readValue(existing.getResponseBody(), PaymentResponse.class);
                    return new InitResult(cached, null);
                } catch (Exception e) {
                    log.atError()
                            .addKeyValue("eventName", "payment.idempotency.cached_response_read_failed")
                            .addKeyValue("errorType", e.getClass().getSimpleName())
                            .setCause(e)
                            .log("Failed to deserialize cached payment response");
                    throw new RuntimeException("Failed to deserialize cached response", e);
                }
            }
            // Prevent concurrent or duplicate requests from starting a second charge.
            log.atInfo()
                    .addKeyValue("eventName", "payment.idempotency.in_progress")
                    .log("Payment request with this idempotency key is already in progress");
            throw new IllegalStateException("Payment with this Idempotency-Key is currently in progress");
        }
        
        // Claim the primary-key idempotency slot before creating the payment record.
        IdempotencyKeyEntity keyEntity = new IdempotencyKeyEntity();
        keyEntity.setIdempotencyKey(idempotencyKey);
        keyEntity.setRequestHash(requestHash);
        keyEntity.setStatus("IN_PROGRESS");
        keyEntity.setExpiresAt(Instant.now().plus(24,ChronoUnit.HOURS));
        idempotencyRepo.saveAndFlush(keyEntity);

        // Persist an auditable PENDING payment before invoking the external gateway.
        PaymentEntity payment = new PaymentEntity();
        payment.setId(UUID.randomUUID());
        payment.setAccountId(request.accountId());
        payment.setMerchantId(request.merchantId());
        payment.setAmount(request.amount());
        payment.setCurrency(request.currency());
        payment.setStatus("PENDING");
        payment.setCreatedAt(Instant.now());
        payment.setUpdatedAt(Instant.now());
        paymentRepo.save(payment);
        
        return new InitResult(null, payment.getId());
    }

    /**
     * FIX Step 3 (Short DB Transaction ~2-5ms):
     * After the external gateway finishes, open a fresh short transaction to
     * update the payment status, insert the outbox event, and mark the
     * idempotency key COMPLETED — all atomically (all succeed or all roll back).
     */

    @Transactional
    public PaymentResponse finalizePayment(UUID paymentId, String idempotencyKey, String status, String gatewayRef,
            String failureReason) {
       // Load the payment and apply the gateway's final outcome.
       PaymentEntity payment = paymentRepo.findById(paymentId).orElseThrow(() -> new IllegalStateException("Payment not found: " + paymentId));
       payment.setStatus(status);
       payment.setGatewayRef(gatewayRef);
       payment.setFailureReason(failureReason);
       payment.setUpdatedAt(Instant.now());
       paymentRepo.save(payment);
       
       // Select the event type that downstream consumers will receive.
       String eventType = "SUCCEEDED".equals(status) ? "PAYMENT_SUCCEEDED" : "PAYMENT_FAILED";
        
       PaymentResponse response = new PaymentResponse(payment.getId(), payment.getAccountId(), payment.getMerchantId(),
               payment.getAmount(), payment.getCurrency(), payment.getStatus(), payment.getGatewayRef(),
               payment.getFailureReason(), payment.getCreatedAt(), payment.getUpdatedAt());
       try{
        // Build the event payload as an immutable JSON-friendly map.
        String eventPayload = objectMapper.writeValueAsString(Map.of(
            "eventId", UUID.randomUUID().toString(),
            "eventType", eventType,
            "paymentId", payment.getId().toString(), 
            "accountId", payment.getAccountId(),
            "merchantId", payment.getMerchantId(), 
            "amount", payment.getAmount().toString(),
            "currency", payment.getCurrency(), 
            "status", payment.getStatus()
            
        ));
        // Save the outbox event in the same transaction as the payment status update.
        OutboxEventEntity outbox = new OutboxEventEntity();
        outbox.setId(UUID.randomUUID());
        outbox.setAggregateType("PAYMENT");
        outbox.setAggregateId(payment.getId());
        outbox.setEventType(eventType);
        outbox.setPayload(eventPayload);
        outbox.setStatus("PENDING");
        outboxRepo.save(outbox);

        // Cache the final response so repeated idempotent requests receive the same result.
        IdempotencyKeyEntity keyEntity = idempotencyRepo.findById(idempotencyKey)
                .orElseThrow(() -> new IllegalStateException("Idempotency key not found: " + idempotencyKey));
            keyEntity.setStatus("COMPLETED");
            keyEntity.setResponseCode(200);
            keyEntity.setResponseBody(objectMapper.writeValueAsString(response));
            idempotencyRepo.save(keyEntity);
       } catch (Exception e) {
           log.atError()
                   .addKeyValue("eventName", "payment.persistence.finalization_failed")
                   .addKeyValue("paymentId", paymentId)
                   .addKeyValue("eventType", eventType)
                   .addKeyValue("errorType", e.getClass().getSimpleName())
                   .setCause(e)
                   .log("Payment finalization persistence failed");
           throw new RuntimeException("Error serializing event payload", e);
       }
       return response;
    }
}

