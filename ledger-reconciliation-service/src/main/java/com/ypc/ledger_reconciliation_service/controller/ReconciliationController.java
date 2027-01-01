package com.ypc.ledger_reconciliation_service.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ypc.ledger_reconciliation_service.repository.ReconciliationRunRepository;

@RestController
@RequestMapping("/api/v1/reconciliation")
public class ReconciliationController {

    private static final Logger log = LoggerFactory.getLogger(ReconciliationController.class);

    private final ReconciliationRunRepository reconciliationRunRepository;

    public ReconciliationController(ReconciliationRunRepository reconciliationRunRepository) {
        this.reconciliationRunRepository = reconciliationRunRepository;
    }

    @GetMapping("/runs")
    public List<?> getAllReconciliationRuns() {
        List<?> runs = reconciliationRunRepository.findAll();
        log.atInfo()
                .addKeyValue("eventName", "reconciliation.runs.listed")
                .addKeyValue("runCount", runs.size())
                .log("Reconciliation runs retrieved");
        return runs;
    }

}
