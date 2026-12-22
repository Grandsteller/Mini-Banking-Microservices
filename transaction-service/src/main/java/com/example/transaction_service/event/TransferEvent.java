package com.example.transaction_service.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.example.transaction_service.model.Transfer;

public class TransferEvent {

    private final String eventId;
    private final String eventType;
    private final Instant occurredAt;
    private final Long transferId;
    private final Long fromAccount;
    private final Long toAccount;
    private final BigDecimal amount;

    private TransferEvent(String eventId, String eventType, Instant occurredAt,
                          Long transferId, Long fromAccount, Long toAccount, BigDecimal amount) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.occurredAt = occurredAt;
        this.transferId = transferId;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
    }

    public static TransferEvent completed(Transfer t) {
        return new TransferEvent(
                UUID.randomUUID().toString(),
                "TransferCompleted",
                Instant.now(),
                t.getId(),
                t.getFromAccountId(),
                t.getToAccountId(),
                t.getAmount()
        );
    }

    public String getEventId()     { return eventId; }
    public String getEventType()   { return eventType; }
    public Instant getOccurredAt() { return occurredAt; }
    public Long getTransferId()    { return transferId; }
    public Long getFromAccount()   { return fromAccount; }
    public Long getToAccount()     { return toAccount; }
    public BigDecimal getAmount()  { return amount; }
}
