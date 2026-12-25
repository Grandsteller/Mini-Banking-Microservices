package com.example.statement_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "account_summary")
public class AccountSummary {

    @Id
    @Column(name = "account_id")
    private Long accountId;

    @Column(name = "account_number", length = 30)
    private String accountNumber;

    @Column(name = "owner_username", length = 100)
    private String ownerUsername;

    @Column(name = "total_sent", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalSent = BigDecimal.ZERO;

    @Column(name = "total_received", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalReceived = BigDecimal.ZERO;

    @Column(name = "last_activity_at")
    private Instant lastActivityAt;

    protected AccountSummary() {}

    /** Used when a TransferCompleted arrives before AccountOpened (out-of-order). */
    public static AccountSummary placeholder(Long accountId) {
        AccountSummary s = new AccountSummary();
        s.accountId = accountId;
        s.totalSent = BigDecimal.ZERO;
        s.totalReceived = BigDecimal.ZERO;
        return s;
    }

    public void addSent(BigDecimal amount) {
        this.totalSent = this.totalSent.add(amount);
        this.lastActivityAt = Instant.now();
    }

    public void addReceived(BigDecimal amount) {
        this.totalReceived = this.totalReceived.add(amount);
        this.lastActivityAt = Instant.now();
    }

    public Long getAccountId() { return accountId; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public String getOwnerUsername() { return ownerUsername; }
    public void setOwnerUsername(String ownerUsername) { this.ownerUsername = ownerUsername; }
    public BigDecimal getTotalSent() { return totalSent; }
    public BigDecimal getTotalReceived() { return totalReceived; }
    public Instant getLastActivityAt() { return lastActivityAt; }
}
