package com.ypc.ledger_reconciliation_service.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ypc.ledger_reconciliation_service.entity.LedgerEntryEntity;
import com.ypc.ledger_reconciliation_service.entity.ProcessedEventEntity;
import com.ypc.ledger_reconciliation_service.repository.LedgerEntryRepository;
import com.ypc.ledger_reconciliation_service.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;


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

    @KafkaListener
    @Transactional
    public void consume(String message) throws Exception{
        JsonNode node = objectMapper.readTree(message);
        UUID eventId = UUID.fromString(node.get("eventId").asText());
        String eventType = node.get("evenType").asText();

        // Idempotency check: bypass if already processed
        if(processedEventRepository.existsById(eventId)){
            log.info("Skipping dublicate event: {}", eventId);
            return;
        }

        if("PAYMENT_SUCCEEDED".equals(eventType)){
            UUID paymentId =UUID.fromString(node.get("paymentId").asText());
            BigDecimal amount = new BigDecimal(node.get("amount").asText());
            String currency = node.get("currency").asText();

            // Double-entry record creation: DEBIT payer, CREDIT payee
            LedgerEntryEntity debit = buildEntry(paymentId, node.get("accountId").asText(), "DEBIT", amount, currency);
            LedgerEntryEntity credit = buildEntry(paymentId, node.get("merchantId").asText(), "CREDIT", amount, currency);
            ledgerEntryRepository.save(debit);
            ledgerEntryRepository.save(credit);
        }

        ProcessedEventEntity processedEventEntity = new ProcessedEventEntity();
        processedEventEntity.setEventId(eventId);
        processedEventEntity.setEventType(eventType);
        processedEventEntity.setProcessedAt(Instant.now());
        processedEventRepository.save(processedEventEntity);
        log.info("processed event {} ({})", eventId, eventType);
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
