package com.ypc.payment_service.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.UUID;

/**
 * Outbox record used to reliably publish domain events after a database transaction.
 */
@Entity
@Table(name = "outbox_events")
public class OutboxEventEntity {

    // Unique identifier for this outbox event.
    @Id
    private UUID id;

    // Type of aggregate that generated the event.
    @Column(name = "aggregate_type", nullable = false, length = 50)
    private String aggregateType;

    // Identifier of the source aggregate.
    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;

    // Logical event type used by downstream consumers.
    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    // JSON event payload published to the message broker.
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String payload;

    // Publishing lifecycle status, initially PENDING.
    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    // Number of attempts made to publish this event.
    @Column(name = "retry_count", nullable = false)
    private int retryCount = 0;

    // Timestamp at which this event was added to the outbox.
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    // Timestamp at which publication completed successfully.
    @Column(name = "published_at")
    private Instant publishedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getAggregateType() { return aggregateType; }
    public void setAggregateType(String aggregateType) { this.aggregateType = aggregateType; }

    public UUID getAggregateId() { return aggregateId; }
    public void setAggregateId(UUID aggregateId) { this.aggregateId = aggregateId; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getRetryCount() { return retryCount; }
    public void setRetryCount(int retryCount) { this.retryCount = retryCount; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }
}
