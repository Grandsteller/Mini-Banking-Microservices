package com.example.customer_service.dto;

/**
 * Covers both AccountOpened and AccountOpeningFailed payloads from account-events.
 * Fields not present in a given event type will be null.
 */
public record AccountEvent(
        Long customerId,
        Long accountId,
        String accountNumber,
        String ownerUsername,
        String reason
) {}
