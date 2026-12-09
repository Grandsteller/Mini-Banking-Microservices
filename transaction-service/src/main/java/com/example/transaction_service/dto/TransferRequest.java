package com.example.transaction_service.dto;

import java.math.BigDecimal;

public class TransferRequest {

    private Long fromAccount;
    private Long toAccount;
    private BigDecimal amount;
    private String idempotencyKey;
    public String getIdempotencyKey() {
		return idempotencyKey;
	}

	public void setIdempotencyKey(String idempotencyKey) {
		this.idempotencyKey = idempotencyKey;
	}

	public TransferRequest() {}

    public TransferRequest(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        this.fromAccount = fromAccountId;
        this.toAccount = toAccountId;
        this.amount = amount;
    }

    public Long fromAccount() { return fromAccount; }
    public void setFromAccount(Long fromAccount) { this.fromAccount = fromAccount; }

    public Long toAccount() { return toAccount; }
    public void setToAccount(Long toAccount) { this.toAccount = toAccount; }

    public BigDecimal amount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
