package com.example.account_service.service;

import com.example.account_service.dto.CustomerRegisteredEvent;
import com.example.account_service.entity.Account;
import com.example.account_service.entity.OutboxEvent;
import com.example.account_service.entity.ProcessedEvent;
import com.example.account_service.repository.AccountRepository;
import com.example.account_service.repository.OutboxEventRepository;
import com.example.account_service.repository.ProcessedEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class AccountOpeningService {

    private final AccountRepository accountRepo;
    private final ProcessedEventRepository processedRepo;
    private final OutboxEventRepository outboxRepo;
    private final ObjectMapper objectMapper;

    public AccountOpeningService(AccountRepository accountRepo,
                                 ProcessedEventRepository processedRepo,
                                 OutboxEventRepository outboxRepo,
                                 ObjectMapper objectMapper) {
        this.accountRepo = accountRepo;
        this.processedRepo = processedRepo;
        this.outboxRepo = outboxRepo;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void openFor(CustomerRegisteredEvent event) {
        // idempotency guard
        if (processedRepo.existsByEventId(event.eventId())) return;
        processedRepo.save(new ProcessedEvent(event.eventId()));

        // stand-in KYC / sanctions check
        if (event.fullName().toUpperCase().contains("BLOCKED")) {
            outboxRepo.save(OutboxEvent.of(
                    "AccountOpeningFailed",
                    String.valueOf(event.customerId()),
                    String.valueOf(event.customerId()),
                    toJson(Map.of(
                            "customerId", event.customerId(),
                            "reason", "KYC check failed"))
            ));
            return;
        }

        Account account = accountRepo.save(Account.newSavings(event.customerId(), event.username()));

        outboxRepo.save(OutboxEvent.of(
                "AccountOpened",
                String.valueOf(event.customerId()),
                String.valueOf(event.customerId()),
                toJson(Map.of(
                        "customerId", event.customerId(),
                        "accountId", account.getId(),
                        "accountNumber", account.getAccountNumber(),
                        "ownerUsername", event.username()))
        ));
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize outbox payload", e);
        }
    }
}
