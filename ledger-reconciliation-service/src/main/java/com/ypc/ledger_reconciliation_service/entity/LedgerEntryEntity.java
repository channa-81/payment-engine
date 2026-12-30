package com.ypc.ledger_reconciliation_service.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ledger_entries")
/**
 * Represents one accounting entry associated with a payment.
 *
 * <p>Ledger entries are retained as an append-only audit record and identify
 * the account, entry type, amount, currency, and originating payment.</p>
 */
public class LedgerEntryEntity {
    // Unique identifier for this ledger entry.
    @Id
    private UUID id;

    // Payment that produced this accounting entry.
    @Column(name = "payment_id", nullable = false)
    private UUID paymentId;

    // Account affected by the entry.
    @Column(name = "account_id", nullable = false, length = 64)
    private String accountId;

    // Accounting direction or category, such as DEBIT or CREDIT.
    @Column(name = "entry_type", nullable = false, length = 10)
    private String entryType;

    // Monetary value stored with four decimal places.
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    // Three-character currency code for the entry.
    @Column(nullable = false, length = 3)
    private String currency;

    // Timestamp at which the ledger entry was created.
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(UUID paymentId) {
        this.paymentId = paymentId;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getEntryType() {
        return entryType;
    }

    public void setEntryType(String entryType) {
        this.entryType = entryType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
