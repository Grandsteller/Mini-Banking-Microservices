package com.example.statement_service.entity;

import com.example.statement_service.dto.TransferCompletedEvent;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
    name = "account_activity",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_activity_transfer_direction",
        columnNames = {"transfer_id", "direction"}
    )
)
public class AccountActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "transfer_id", nullable = false)
    private Long transferId;

    /** SENT or RECEIVED */
    @Column(nullable = false, length = 10)
    private String direction;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "counterparty_account_id")
    private Long counterpartyAccountId;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected AccountActivity() {}

    public static AccountActivity sent(TransferCompletedEvent e) {
        AccountActivity a = new AccountActivity();
        a.accountId = e.fromAccountId();
        a.transferId = e.transferId();
        a.direction = "SENT";
        a.amount = e.amount();
        a.counterpartyAccountId = e.toAccountId();
        a.occurredAt = Instant.now();
        return a;
    }

    public static AccountActivity received(TransferCompletedEvent e) {
        AccountActivity a = new AccountActivity();
        a.accountId = e.toAccountId();
        a.transferId = e.transferId();
        a.direction = "RECEIVED";
        a.amount = e.amount();
        a.counterpartyAccountId = e.fromAccountId();
        a.occurredAt = Instant.now();
        return a;
    }

    public Long getId() { return id; }
    public Long getAccountId() { return accountId; }
    public Long getTransferId() { return transferId; }
    public String getDirection() { return direction; }
    public BigDecimal getAmount() { return amount; }
    public Long getCounterpartyAccountId() { return counterpartyAccountId; }
    public Instant getOccurredAt() { return occurredAt; }
}
