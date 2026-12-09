package com.example.transaction_service.dto;


import java.math.BigDecimal;

public class TransactionResponse {

    private Long accountId;
    private BigDecimal balance;
    private String operation;
    private BigDecimal amount;
    private String idempotencyKey;

    public TransactionResponse(Long accountId, BigDecimal balance, String operation,
                               BigDecimal amount, String idempotencyKey) {
        this.accountId = accountId;
        this.balance = balance;
        this.operation = operation;
        this.amount = amount;
        this.idempotencyKey = idempotencyKey;
    }

    public Long getAccountId() { return accountId; }
    public BigDecimal getBalance() { return balance; }
    public String getOperation() { return operation; }
    public BigDecimal getAmount() { return amount; }
    public String getIdempotencyKey() { return idempotencyKey; }
}
