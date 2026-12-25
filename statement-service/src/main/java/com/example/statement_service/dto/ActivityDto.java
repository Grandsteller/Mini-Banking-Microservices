package com.example.statement_service.dto;

import com.example.statement_service.entity.AccountActivity;
import java.math.BigDecimal;
import java.time.Instant;

public record ActivityDto(
        Long id,
        Long transferId,
        String direction,
        BigDecimal amount,
        Long counterpartyAccountId,
        Instant occurredAt
) {
    public static ActivityDto from(AccountActivity a) {
        return new ActivityDto(
                a.getId(),
                a.getTransferId(),
                a.getDirection(),
                a.getAmount(),
                a.getCounterpartyAccountId(),
                a.getOccurredAt()
        );
    }
}
