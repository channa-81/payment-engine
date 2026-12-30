package com.ypc.ledger_reconciliation_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ypc.ledger_reconciliation_service.repository.ReconciliationRunRepository;

@RestController
@RequestMapping("/api/v1/reconciliation")
public class ReconciliationController {

    private final ReconciliationRunRepository reconciliationRunRepository;

    public ReconciliationController(ReconciliationRunRepository reconciliationRunRepository) {
        this.reconciliationRunRepository = reconciliationRunRepository;
    }

    @GetMapping("/runs")
    public List<?> getAllReconciliationRuns() {
        return reconciliationRunRepository.findAll();
    }

}
