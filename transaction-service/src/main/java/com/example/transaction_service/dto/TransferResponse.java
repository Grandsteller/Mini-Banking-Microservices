package com.example.transaction_service.dto;

import com.example.transaction_service.model.Transfer;
import com.example.transaction_service.model.TransferStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransferResponse {

    private Long id;
    private Long fromAccountId;
    private Long toAccountId;
    private BigDecimal amount;
    private TransferStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static TransferResponse from(Transfer transfer) {
        TransferResponse response = new TransferResponse();
        response.id = transfer.getId();
        response.fromAccountId = transfer.getFromAccountId();
        response.toAccountId = transfer.getToAccountId();
        response.amount = transfer.getAmount();
        response.status = transfer.getStatus();
        response.createdAt = transfer.getCreatedAt();
        response.updatedAt = transfer.getUpdatedAt();
        return response;
    }

    public Long getId() { return id; }
    public Long getFromAccountId() { return fromAccountId; }
    public Long getToAccountId() { return toAccountId; }
    public BigDecimal getAmount() { return amount; }
    public TransferStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
