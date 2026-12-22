package com.example.notification_service.EventListener;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.example.notification_service.dto.TransferCompletedEvent;
import com.example.notification_service.model.execption.InvalidEventException;
import com.example.notification_service.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;


@Component
public class TransferEventListener {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;   // or Jackson 3's JsonMapper on Spring Boot 4

    public TransferEventListener(
            NotificationService notificationService,
            ObjectMapper objectMapper) {

        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }
    
    @KafkaListener(topics = "transfer-events", groupId = "notification-service")
    public void onMessage(ConsumerRecord<String, String> record) {
        TransferCompletedEvent event;
        try {
            event = objectMapper.readValue(record.value(), TransferCompletedEvent.class);
        } catch (Exception e) {
            throw new InvalidEventException("Unparseable event at offset " + record.offset(), e);
        }
        if (event.eventId() == null || event.transferId() == null) {
            throw new InvalidEventException("Missing required fields at offset " + record.offset(), null);
        }
        notificationService.handleTransferCompleted(event);
    }
}