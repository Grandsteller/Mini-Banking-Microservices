package com.example.transaction_service.model;

public enum TransferStatus {
    PENDING,
    DEBITED,
    COMPLETED, COMPENSATING, COMPENSATED,
    UNKNOWN, FAILED
}
