package com.example.notification_service.EventListener;

import java.nio.charset.StandardCharsets;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.example.notification_service.dto.AccountOpenedEvent;
import com.example.notification_service.model.execption.InvalidEventException;
import com.example.notification_service.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class AccountEventListener {

    private static final Logger log = LoggerFactory.getLogger(AccountEventListener.class);

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public AccountEventListener(NotificationService notificationService,
                                ObjectMapper objectMapper) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "account-events", groupId = "notification-service")
    public void onAccountEvent(ConsumerRecord<String, String> record) {
        String eventType = header(record, "eventType");
        String eventId   = header(record, "eventId");

        if (!"AccountOpened".equals(eventType)) {
            log.debug("Ignoring account event type '{}' at offset {}", eventType, record.offset());
            return;
        }

        AccountOpenedEvent event = parse(record);
        notificationService.handleAccountOpened(eventId, event);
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
            throw new InvalidEventException("Unparseable account event at offset " + record.offset(), e);
        }
    }
}
