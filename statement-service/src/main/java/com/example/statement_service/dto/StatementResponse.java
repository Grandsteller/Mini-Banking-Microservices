package com.example.statement_service.dto;

import com.example.statement_service.entity.AccountSummary;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record StatementResponse(
        Long accountId,
        String accountNumber,
        String ownerUsername,
        BigDecimal totalSent,
        BigDecimal totalReceived,
        Instant lastActivityAt,
        List<ActivityDto> recentActivities
) {
    public static StatementResponse of(AccountSummary summary, List<ActivityDto> activities) {
        return new StatementResponse(
                summary.getAccountId(),
                summary.getAccountNumber(),
                summary.getOwnerUsername(),
                summary.getTotalSent(),
                summary.getTotalReceived(),
                summary.getLastActivityAt(),
                activities
        );
    }
}
