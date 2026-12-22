package com.example.notification_service.service;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.notification_service.dto.AccountOpenedEvent;
import com.example.notification_service.dto.TransferCompletedEvent;
import com.example.notification_service.model.Notification;
import com.example.notification_service.model.ProcessedEvent;
import com.example.notification_service.repository.NotificationRepository;
import com.example.notification_service.repository.ProcessedEventRepository;

import jakarta.transaction.Transactional;
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final ProcessedEventRepository processedRepo;
    private final NotificationRepository notificationRepo;

    // constructor
    public NotificationService(ProcessedEventRepository processedRepo,NotificationRepository notificationRepo) {
		this.processedRepo = processedRepo;
		this.notificationRepo = notificationRepo;
    	
    }

    @Transactional
    public void handleAccountOpened(String eventId, AccountOpenedEvent event) {
        if (processedRepo.existsByEventId(eventId)) {
            log.info("Duplicate AccountOpened event {} skipped", eventId);
            return;
        }
        processedRepo.save(new ProcessedEvent(eventId));

        notificationRepo.save(Notification.welcomeSms(event));
        log.info("Welcome SMS queued for customer {} (account {} / {})",
                event.customerId(), event.accountId(), event.accountNumber());
    }

    @Transactional
    public void handleTransferCompleted(TransferCompletedEvent event) {
        if (processedRepo.existsByEventId(event.eventId())) {
            log.info("Duplicate event {} skipped", event.eventId());
            return;
        }
        processedRepo.save(new ProcessedEvent(event.eventId()));   // unique constraint = race guard

        notificationRepo.save(Notification.transferCompleted(event));
        log.info("SMS sent for transfer {} to owner of account {}",
                event.transferId(), event.fromAccountId());          // simulated SMS
    }
}
