package com.ypc.ledger_reconciliation_service.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ypc.ledger_reconciliation_service.entity.LedgerEntryEntity;
import com.ypc.ledger_reconciliation_service.entity.ProcessedEventEntity;
import com.ypc.ledger_reconciliation_service.repository.LedgerEntryRepository;
import com.ypc.ledger_reconciliation_service.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Component
public class PaymentEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);
    private final ProcessedEventRepository processedEventRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final ObjectMapper objectMapper;

    public PaymentEventConsumer(ProcessedEventRepository processedEventRepository, LedgerEntryRepository ledgerEntryRepository,
                                ObjectMapper objectMapper){
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.processedEventRepository = processedEventRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "payment-events")
    @Transactional
    public void consume(String message) throws Exception{
        UUID eventId = null;
        UUID paymentId = null;
        String eventType = null;
        try {
            JsonNode node = objectMapper.readTree(message);
            eventId = UUID.fromString(node.get("eventId").asText());
            eventType = node.get("eventType").asText();

            // Idempotency check: bypass if already processed.
            if (processedEventRepository.existsById(eventId)) {
                log.atInfo()
                        .addKeyValue("eventName", "ledger.event.duplicate")
                        .addKeyValue("eventId", eventId)
                        .addKeyValue("eventType", eventType)
                        .log("Skipping duplicate payment event");
                return;
            }

            int entriesCreated = 0;
            if ("PAYMENT_SUCCEEDED".equals(eventType)) {
                paymentId = UUID.fromString(node.get("paymentId").asText());
                BigDecimal amount = new BigDecimal(node.get("amount").asText());
                String currency = node.get("currency").asText();

                // Double-entry record creation: DEBIT payer, CREDIT payee.
                LedgerEntryEntity debit = buildEntry(paymentId, node.get("accountId").asText(), "DEBIT", amount, currency);
                LedgerEntryEntity credit = buildEntry(paymentId, node.get("merchantId").asText(), "CREDIT", amount, currency);
                ledgerEntryRepository.save(debit);
                ledgerEntryRepository.save(credit);
                entriesCreated = 2;
            }

            ProcessedEventEntity processedEventEntity = new ProcessedEventEntity();
            processedEventEntity.setEventId(eventId);
            processedEventEntity.setEventType(eventType);
            processedEventEntity.setProcessedAt(Instant.now());
            processedEventRepository.save(processedEventEntity);
            log.atInfo()
                    .addKeyValue("eventName", "ledger.event.processed")
                    .addKeyValue("eventId", eventId)
                    .addKeyValue("eventType", eventType)
                    .addKeyValue("paymentId", paymentId)
                    .addKeyValue("ledgerEntriesCreated", entriesCreated)
                    .log("Payment event processed");
        } catch (Exception ex) {
            log.atError()
                    .addKeyValue("eventName", "ledger.event.processing_failed")
                    .addKeyValue("eventId", eventId)
                    .addKeyValue("eventType", eventType)
                    .addKeyValue("paymentId", paymentId)
                    .addKeyValue("errorType", ex.getClass().getSimpleName())
                    .setCause(ex)
                    .log("Payment event processing failed");
            throw ex;
        }
    }

    private LedgerEntryEntity buildEntry(UUID paymentId, String accountId, String type, BigDecimal amount, String currency){
        LedgerEntryEntity ledgerEntryEntity = new LedgerEntryEntity();
        ledgerEntryEntity.setId(UUID.randomUUID());
        ledgerEntryEntity.setPaymentId(paymentId);
        ledgerEntryEntity.setAccountId(accountId);
        ledgerEntryEntity.setAmount(amount);
        ledgerEntryEntity.setEntryType(type);
        ledgerEntryEntity.setCurrency(currency);
        ledgerEntryEntity.setCreatedAt(Instant.now());
        return ledgerEntryEntity;
    }
}
