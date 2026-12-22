package com.example.customer_service.dto;

public record CustomerRegisteredEvent(
        String eventId,
        String eventType,
        String occurredAt,
        Long customerId,
        String username,
        String fullName
) {}
