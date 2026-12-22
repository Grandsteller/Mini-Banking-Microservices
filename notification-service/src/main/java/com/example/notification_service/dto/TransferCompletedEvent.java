package com.example.notification_service.dto;


import java.math.BigDecimal;

public record TransferCompletedEvent(

        String eventId,

        Long transferId,

        Long fromAccountId,

        Long toAccountId,

        BigDecimal amount,

        String status

) {}

