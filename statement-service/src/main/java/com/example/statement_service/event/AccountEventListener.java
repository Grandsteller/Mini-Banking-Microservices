package com.example.statement_service.event;

import com.example.statement_service.dto.AccountOpenedEvent;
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
public class AccountEventListener {

    private static final Logger log = LoggerFactory.getLogger(AccountEventListener.class);

    private final StatementProjectionService projectionService;
    private final ObjectMapper objectMapper;

    public AccountEventListener(StatementProjectionService projectionService,
                                ObjectMapper objectMapper) {
        this.projectionService = projectionService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "account-events", groupId = "statement-service")
    public void onAccountEvent(ConsumerRecord<String, String> record) {
        String eventType = header(record, "eventType");
        String eventId   = header(record, "eventId");

        if (!"AccountOpened".equals(eventType)) {
            log.debug("Ignoring account event type '{}' at offset {}", eventType, record.offset());
            return;
        }

        AccountOpenedEvent event = parse(record);
        log.info("Projecting AccountOpened for accountId={}", event.accountId());
        projectionService.handleAccountOpened(eventId, event);
    }

    private String header(ConsumerRecord<String, String> record, String key) {
        Header h = record.headers().lastHeader(key);
        if (h == null) {
            throw new InvalidEventException("Missing header '" + key + "' at offset " + record.offset(), null);
        }
        return new String(h.value(), StandardCharsets.UTF_8);
    }

    private AccountOpenedEvent parse(ConsumerRecord<String, String> record) {
        try {
            return objectMapper.readValue(record.value(), AccountOpenedEvent.class);
        } catch (Exception e) {
            throw new InvalidEventException("Unparseable AccountOpened event at offset " + record.offset(), e);
        }
    }
}
