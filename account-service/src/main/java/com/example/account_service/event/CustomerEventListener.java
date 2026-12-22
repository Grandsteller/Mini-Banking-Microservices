package com.example.account_service.event;

import com.example.account_service.dto.CustomerRegisteredEvent;
import com.example.account_service.service.AccountOpeningService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CustomerEventListener {

    private static final Logger log = LoggerFactory.getLogger(CustomerEventListener.class);

    private final AccountOpeningService accountOpeningService;
    private final ObjectMapper objectMapper;

    public CustomerEventListener(AccountOpeningService accountOpeningService,
                                 ObjectMapper objectMapper) {
        this.accountOpeningService = accountOpeningService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "customer-events", groupId = "account-service")
    public void onCustomerEvent(ConsumerRecord<String, String> record) {
        CustomerRegisteredEvent event = parse(record);
        if (!"CustomerRegistered".equals(event.eventType())) {
            return; // ignore events we don't care about
        }
        log.info("Processing CustomerRegistered for customerId={}", event.customerId());
        accountOpeningService.openFor(event);
    }

    private CustomerRegisteredEvent parse(ConsumerRecord<String, String> record) {
        try {
            return objectMapper.readValue(record.value(), CustomerRegisteredEvent.class);
        } catch (Exception e) {
            throw new InvalidEventException("Failed to parse customer event: " + e.getMessage(), e);
        }
    }
}
