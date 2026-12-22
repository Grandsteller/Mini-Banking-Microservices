package com.example.customer_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.customer_service.dto.AccountEvent;
import com.example.customer_service.entity.CustomerStatus;
import com.example.customer_service.entity.ProcessedEvent;
import com.example.customer_service.repository.CustomerRepository;
import com.example.customer_service.repository.ProcessedEventRepository;

@Service
public class CustomerStatusService {

    private static final Logger log = LoggerFactory.getLogger(CustomerStatusService.class);

    private final CustomerRepository customerRepo;
    private final ProcessedEventRepository processedRepo;

    public CustomerStatusService(CustomerRepository customerRepo,
                                 ProcessedEventRepository processedRepo) {
        this.customerRepo  = customerRepo;
        this.processedRepo = processedRepo;
    }

    /** AccountOpened → PENDING_ACCOUNT → ACTIVE */
    @Transactional
    public void activate(String eventId, AccountEvent event) {
        if (processedRepo.existsById(eventId)) {
            log.info("Duplicate AccountOpened event {} skipped", eventId);
            return;
        }
        processedRepo.save(new ProcessedEvent(eventId));

        customerRepo.findById(event.customerId()).ifPresentOrElse(c -> {
            if (c.getStatus() != CustomerStatus.PENDING_ACCOUNT) {
                log.warn("Customer {} already in status {}, ignoring AccountOpened", event.customerId(), c.getStatus());
                return;
            }
            c.setStatus(CustomerStatus.ACTIVE);
            customerRepo.save(c);
            log.info("Customer {} activated (AccountOpened)", event.customerId());
        }, () -> log.warn("Customer {} not found for AccountOpened", event.customerId()));
    }

    /** AccountOpeningFailed → PENDING_ACCOUNT → REJECTED */
    @Transactional
    public void reject(String eventId, AccountEvent event) {
        if (processedRepo.existsById(eventId)) {
            log.info("Duplicate AccountOpeningFailed event {} skipped", eventId);
            return;
        }
        processedRepo.save(new ProcessedEvent(eventId));

        customerRepo.findById(event.customerId()).ifPresentOrElse(c -> {
            if (c.getStatus() != CustomerStatus.PENDING_ACCOUNT) {
                log.warn("Customer {} already in status {}, ignoring AccountOpeningFailed", event.customerId(), c.getStatus());
                return;
            }
            c.setStatus(CustomerStatus.REJECTED);
            customerRepo.save(c);
            log.info("Customer {} rejected (AccountOpeningFailed: {})", event.customerId(), event.reason());
        }, () -> log.warn("Customer {} not found for AccountOpeningFailed", event.customerId()));
    }
}
