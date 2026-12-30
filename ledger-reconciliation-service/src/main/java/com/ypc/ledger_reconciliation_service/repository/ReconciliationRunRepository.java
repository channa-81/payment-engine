package com.ypc.ledger_reconciliation_service.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ypc.ledger_reconciliation_service.entity.ReconciliationRunEntity;

public interface ReconciliationRunRepository extends JpaRepository<ReconciliationRunEntity, UUID> {
    // Additional query methods can be defined here if needed.

}
