package com.example.transaction_service.model;


import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(
    name = "outbox_events",
    indexes = @Index(
        name = "idx_outbox_unpublished",
        columnList = "published_at, id"
    )
)
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, length = 36)
    private String eventId;

    @Column(nullable = false, length = 50)
    private String eventType;

    @Column(nullable = false, length = 50)
    private String aggregateId;

    @Column(nullable = false, length = 50)
    private String partitionKey;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    private int attempts;

    @Column(length = 500)
    private String lastError;

    // JPA requires a no-argument constructor
    protected OutboxEvent() {
    }

    // Static factory method
    public static OutboxEvent of(
            String eventType,
            String aggregateId,
            String partitionKey,
            String payload) {

        OutboxEvent event = new OutboxEvent();

        event.eventId = UUID.randomUUID().toString();
        event.eventType = eventType;
        event.aggregateId = aggregateId;
        event.partitionKey = partitionKey;
        event.payload = payload;
        event.createdAt = Instant.now();
        event.attempts = 0;

        return event;
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public String getPartitionKey() {
        return partitionKey;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public int getAttempts() {
        return attempts;
    }

    public String getLastError() {
        return lastError;
    }

    public void setPublishedAt(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
    }
}
