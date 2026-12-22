package com.example.notification_service.dto;

public record AccountOpenedEvent(
        Long customerId,
        Long accountId,
        String accountNumber,
        String ownerUsername
) {}
