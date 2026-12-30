package com.ypc.ledger_reconciliation_service.config;

import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Configures Kafka consumer failure handling and dead-letter publication.
 */
@Configuration
public class KafkaErrorConfig {

    /**
     * Creates an error handler that retries failed records and then publishes
     * them to a dead-letter topic.
     *
     * @param kafkaTemplate Kafka template used to publish failed records
     * @return a handler configured for three retries and dead-letter recovery
     */
    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<String, String> kafkaTemplate) {
        // Route exhausted records to a dead-letter topic on the same partition.
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (record, ex) -> new TopicPartition(
                        record.topic() + ".dlt",
                        record.partition()));

        // Retry failed records three times, with a two-second delay between attempts.
        return new DefaultErrorHandler(recoverer, new FixedBackOff(2000L, 3));
    }
}
