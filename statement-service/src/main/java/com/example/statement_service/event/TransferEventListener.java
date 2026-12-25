package com.example.statement_service.event;

import com.example.statement_service.dto.TransferCompletedEvent;
import com.example.statement_service.service.StatementProjectionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class TransferEventListener {

    private static final Logger log = LoggerFactory.getLogger(TransferEventListener.class);

    private final StatementProjectionService projectionService;
    private final ObjectMapper objectMapper;

    public TransferEventListener(StatementProjectionService projectionService,
                                 ObjectMapper objectMapper) {
        this.projectionService = projectionService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "transfer-events", groupId = "statement-service")
    public void onTransferEvent(ConsumerRecord<String, String> record) {
        String eventType = headerOrNull(record, "eventType");

        // Guard: only process TransferCompleted (future-proof against new event types on the topic)
        if (eventType != null && !"TransferCompleted".equals(eventType)) {
            log.debug("Ignoring transfer event type '{}' at offset {}", eventType, record.offset());
            return;
        }

        TransferCompletedEvent event = parse(record);
        if (event.eventId() == null || event.transferId() == null) {
            throw new InvalidEventException("Missing required fields at offset " + record.offset(), null);
        }

        log.info("Projecting TransferCompleted transferId={}", event.transferId());
        projectionService.handleTransferCompleted(event.eventId(), event);
    }

    private String headerOrNull(ConsumerRecord<String, String> record, String key) {
        Header h = record.headers().lastHeader(key);
        return h == null ? null : new String(h.value(), StandardCharsets.UTF_8);
    }

    private TransferCompletedEvent parse(ConsumerRecord<String, String> record) {
        try {
            return objectMapper.readValue(record.value(), TransferCompletedEvent.class);
        } catch (Exception e) {
            throw new InvalidEventException("Unparseable TransferCompleted event at offset " + record.offset(), e);
        }
    }
}
