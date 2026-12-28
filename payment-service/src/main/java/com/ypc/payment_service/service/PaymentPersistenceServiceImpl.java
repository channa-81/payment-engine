package com.ypc.payment_service.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ypc.payment_service.entity.IdempotencyKeyEntity;
import com.ypc.payment_service.entity.PaymentEntity;
import com.ypc.payment_service.repository.IdempotencyKeyRepository;
import com.ypc.payment_service.repository.OutboxEventRepository;
import com.ypc.payment_service.repository.PaymentRepository;
import com.ypc.payment_service.requestDtos.CreatePaymentRequest;
import com.ypc.payment_service.responseDtos.InitResult;
import com.ypc.payment_service.responseDtos.PaymentResponse;

import jakarta.transaction.Transactional;

@Service
public class PaymentPersistenceServiceImpl implements PaymentPersistenceService {
    
    private final PaymentRepository paymentRepo;
    private final IdempotencyKeyRepository idempotencyRepo;
    private final OutboxEventRepository outboxRepo;
    private final ObjectMapper objectMapper;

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
        var existingOpt = idempotencyRepo.findById(idempotencyKey);
        if(existingOpt.isPresent()) {
            IdempotencyKeyEntity existing = existingOpt.get();
            // Reject if the same key is reused with a different amount/payload
            if(!existing.getRequestHash().equals(requestHash)) {
                throw new IllegalArgumentException("Idempotency key already used with a different request");
            }
            // Safe retry: return the original cached response without charging again
            if("COMPLETED".equals(existing.getStatus())) {
                try {
                    PaymentResponse cached = objectMapper.readValue(existing.getResponseBody(), PaymentResponse.class);
                    return new InitResult(cached, null);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to deserialize cached response", e);
                }
            }
            // Another request with the same key is currently waiting on the bank gateway
            throw new IllegalStateException("Payment with this Idempotency-Key is currently in progress");
        }
        
        // Atomically claim the key (PRIMARY KEY constraint blocks concurrent duplicate inserts)
        IdempotencyKeyEntity keyEntity = new IdempotencyKeyEntity();
        keyEntity.setIdempotencyKey(idempotencyKey);
        keyEntity.setRequestHash(requestHash);
        keyEntity.setStatus("IN_PROGRESS");
        keyEntity.setExpiresAt(Instant.now().plus(24,ChronoUnit.HOURS));
        idempotencyRepo.saveAndFlush(keyEntity);

        // Record PENDING payment so we always have an audit trail even if the app crashes mid-charge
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

    @Override
    public PaymentResponse finalizePayment(UUID paymentId, String idempotencyKey, String status, String gatewayRef,
            String failureReason) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'finalizePayment'");
    }
}
