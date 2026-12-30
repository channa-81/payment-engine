package com.ypc.ledger_reconciliation_service.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "processed_events")
/**
 * Records a Kafka event that was successfully processed by the ledger service.
 *
 * <p>The event ID acts as an idempotency key so duplicate deliveries can be ignored.</p>
 */
public class ProcessedEventEntity {

    // Unique identifier of the processed payment event.
    @Id
    @Column(name = "event_id")
    private UUID eventId;

    // Logical event type, such as PAYMENT_SUCCEEDED or PAYMENT_FAILED.
    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    // Timestamp at which the event was recorded as processed.
    @Column(name = "processed_at", nullable = false)
    private Instant processedAt;

    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(Instant processedAt) {
        this.processedAt = processedAt;
    }
}
