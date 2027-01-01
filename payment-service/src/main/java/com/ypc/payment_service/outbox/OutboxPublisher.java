package com.ypc.payment_service.outbox;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.ypc.payment_service.entity.OutboxEventEntity;
import com.ypc.payment_service.repository.OutboxEventRepository;

import jakarta.transaction.Transactional;

/**
 * Publishes pending transactional outbox events to Kafka.
 *
 * <p>Events are processed in creation order and retried until they either publish
 * successfully or reach the configured failure threshold.</p>
 */
@Component
public class OutboxPublisher {

    private static final Logger logger = LoggerFactory.getLogger(OutboxPublisher.class);

    // Kafka topic used for all payment-domain events.
    private static final String TOPIC = "payment-events";

    // Persistence and messaging dependencies used for outbox publication.
    private final OutboxEventRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    /**
     * Creates the publisher with its repository and Kafka template dependencies.
     *
     * @param outboxRepository repository containing pending and completed events
     * @param kafkaTemplate Kafka client used to publish event payloads
     */
    public OutboxPublisher(OutboxEventRepository outboxRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Publishes the oldest pending events, processing at most 50 rows per run.
     *
     * <p>The payment identifier is used as the Kafka partition key to preserve
     * event ordering for each payment.</p>
     */
    @Scheduled(fixedRate = 2000) // Run every 2 seconds
    @Transactional
    public void publishPendingEvents() {
        // Process the oldest pending events first.
        List<OutboxEventEntity> pending = outboxRepository.findTop50ByStatusOrderByCreatedAtAsc("PENDING");
        for (OutboxEventEntity event : pending) {
            try {
                // The aggregate ID is the Kafka partition key, preserving per-payment ordering.
                kafkaTemplate.send(TOPIC, event.getAggregateId().toString(), event.getPayload()).get();

                // Mark publication complete only after Kafka confirms the send.
                event.setStatus("PUBLISHED");
                event.setPublishedAt(Instant.now());
                outboxRepository.save(event);
                logger.atInfo()
                        .addKeyValue("eventName", "outbox.event.published")
                        .addKeyValue("outboxEventId", event.getId())
                        .addKeyValue("paymentId", event.getAggregateId())
                        .addKeyValue("topic", TOPIC)
                        .log("Outbox event published");

            } catch (Exception e) {
                // Increment the retry count and stop retrying after five failed attempts.
                event.setRetryCount(event.getRetryCount() + 1);
                if (event.getRetryCount() >= 5) {
                    event.setStatus("FAILED");
                }
                outboxRepository.save(event);
                logger.atError()
                        .addKeyValue("eventName", "outbox.event.publish_failed")
                        .addKeyValue("outboxEventId", event.getId())
                        .addKeyValue("paymentId", event.getAggregateId())
                        .addKeyValue("topic", TOPIC)
                        .addKeyValue("retryCount", event.getRetryCount())
                        .addKeyValue("terminalFailure", "FAILED".equals(event.getStatus()))
                        .addKeyValue("errorType", e.getClass().getSimpleName())
                        .setCause(e)
                        .log("Outbox event publication failed");
            }
        }
    }
}
