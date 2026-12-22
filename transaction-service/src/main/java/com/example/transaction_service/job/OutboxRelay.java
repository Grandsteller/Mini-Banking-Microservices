package com.example.transaction_service.job;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.transaction_service.model.OutboxEvent;
import com.example.transaction_service.repository.OutboxEventRepository;

@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);
    private static final String TOPIC = "transfer-events";

    private final OutboxEventRepository outboxRepo;
    private final KafkaTemplate<String, String> kafkaTemplate;
    
	public OutboxRelay(
            OutboxEventRepository outboxRepo,
            KafkaTemplate<String, String> kafkaTemplate) {

        this.outboxRepo = outboxRepo;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelayString = "${outbox.relay.fixed-delay-ms:1000}")
    public void publishPending() {
        for (OutboxEvent e : outboxRepo.findTop100ByPublishedAtIsNullOrderByIdAsc()) {
            try {
                ProducerRecord<String, String> record =
                        new ProducerRecord<>(TOPIC, e.getPartitionKey(), e.getPayload());
                record.headers().add("eventId", e.getEventId().getBytes(StandardCharsets.UTF_8));
                record.headers().add("eventType", e.getEventType().getBytes(StandardCharsets.UTF_8));

                kafkaTemplate.send(record).get(5, TimeUnit.SECONDS);   // wait for the broker's ack

                e.setPublishedAt(Instant.now());
                outboxRepo.save(e);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();                     // restore the flag (Week 0!)
                return;
            } catch (Exception ex) {
                e.setAttempts(e.getAttempts() + 1);
                e.setLastError(StringUtils.abbreviate(ex.getMessage(), 500));
                outboxRepo.save(e);
                log.warn("Outbox publish failed for event {} (attempt {}), retrying next cycle",
                        e.getEventId(), e.getAttempts());
                break;                                                  // stop to preserve order
            }
        }
    }
}
