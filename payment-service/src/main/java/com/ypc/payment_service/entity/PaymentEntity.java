package com.ypc.payment_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Persistent representation of a payment and its latest processing state.
 */
@Entity
@Table(name = "payments")
public class PaymentEntity {

    // Unique payment identifier.
    @Id
    private UUID id;

    // Account that initiated or owns the payment.
    @Column(name = "account_id", nullable = false, length = 64)
    private String accountId;

    // Merchant receiving the payment.
    @Column(name = "merchant_id", nullable = false, length = 64)
    private String merchantId;

    // Payment amount stored with four decimal places.
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    // ISO-style three-character currency code.
    @Column(nullable = false, length = 3)
    private String currency;

    // Current payment lifecycle status.
    @Column(nullable = false, length = 20)
    private String status;

    // Optional transaction reference returned by the external gateway.
    @Column(name = "gateway_ref", length = 100)
    private String gatewayRef;

    // Optional description of why payment processing failed.
    @Column(name = "failure_reason")
    private String failureReason;

    // Timestamp at which the payment record was created.
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    // Timestamp at which the payment record was last updated.
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getAccountId() { return accountId; }
    public void setAccountId(String accountId) { this.accountId = accountId; }

    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getGatewayRef() { return gatewayRef; }
    public void setGatewayRef(String gatewayRef) { this.gatewayRef = gatewayRef; }

    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
