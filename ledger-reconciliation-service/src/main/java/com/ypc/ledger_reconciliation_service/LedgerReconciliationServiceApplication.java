package com.ypc.ledger_reconciliation_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LedgerReconciliationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(LedgerReconciliationServiceApplication.class, args);
	}

}
