package com.example.customer_service.event;

import java.nio.charset.StandardCharsets;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.example.customer_service.dto.AccountEvent;
import com.example.customer_service.exception.InvalidEventException;
import com.example.customer_service.service.CustomerStatusService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class AccountEventListener {

    private static final Logger log = LoggerFactory.getLogger(AccountEventListener.class);

    private final CustomerStatusService customerStatusService;
    private final ObjectMapper objectMapper;

    public AccountEventListener(CustomerStatusService customerStatusService,
                                ObjectMapper objectMapper) {
        this.customerStatusService = customerStatusService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "account-events", groupId = "customer-service")
    public void onAccountEvent(ConsumerRecord<String, String> record) {
        String eventType = header(record, "eventType");
        String eventId   = header(record, "eventId");
        AccountEvent event = parse(record);

        switch (eventType) {
            case "AccountOpened"        -> customerStatusService.activate(eventId, event);
            case "AccountOpeningFailed" -> customerStatusService.reject(eventId, event);
            default -> log.debug("Ignoring account event type '{}' at offset {}", eventType, record.offset());
        }
    }

    private String header(ConsumerRecord<String, String> record, String key) {
        Header h = record.headers().lastHeader(key);
        if (h == null) {
            throw new InvalidEventException("Missing header '" + key + "' at offset " + record.offset(), null);
        }
        return new String(h.value(), StandardCharsets.UTF_8);
    }

    private AccountEvent parse(ConsumerRecord<String, String> record) {
        try {
            return objectMapper.readValue(record.value(), AccountEvent.class);
        } catch (Exception e) {
            throw new InvalidEventException("Unparseable account event at offset " + record.offset(), e);
        }
    }
}
