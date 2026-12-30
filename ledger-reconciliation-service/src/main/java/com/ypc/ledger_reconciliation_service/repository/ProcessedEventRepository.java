package com.ypc.ledger_reconciliation_service.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ypc.ledger_reconciliation_service.entity.ProcessedEventEntity;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEventEntity, UUID> {
    // Additional query methods can be defined here if needed.

}
