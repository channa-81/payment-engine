package com.ypc.ledger_reconciliation_service.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "reconciliation_runs")
public class ReconciliationRunEntity {
    @Id
    private UUID id;

    @Column(name = "run_at", nullable = false)
    private Instant runAt = Instant.now();

    @Column(name = "payments_checked", nullable = false)
    private int paymentsChecked;

    @Column(name = "mismatches_found", nullable = false)
    private int mismatchesFound;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "mismatched_details", columnDefinition = "jsonb")
    private String mismatchedDetails;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Instant getRunAt() {
        return runAt;
    }

    public void setRunAt(Instant runAt) {
        this.runAt = runAt;
    }

    public int getPaymentsChecked() {
        return paymentsChecked;
    }

    public void setPaymentsChecked(int paymentsChecked) {
        this.paymentsChecked = paymentsChecked;
    }

    public int getMismatchesFound() {
        return mismatchesFound;
    }

    public void setMismatchesFound(int mismatchesFound) {
        this.mismatchesFound = mismatchesFound;
    }

    public String getMismatchedDetails() {
        return mismatchedDetails;
    }

    public void setMismatchedDetails(String mismatchedDetails) {
        this.mismatchedDetails = mismatchedDetails;
    }

}
