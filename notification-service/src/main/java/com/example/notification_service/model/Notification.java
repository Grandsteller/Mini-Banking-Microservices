package com.example.notification_service.model;

import com.example.notification_service.dto.AccountOpenedEvent;
import com.example.notification_service.dto.TransferCompletedEvent;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String eventId;
    private Long transferId;
    private Long accountId;
    private String message;
    private String status;

    protected Notification() {}

    public static Notification welcomeSms(AccountOpenedEvent event) {
        Notification n = new Notification();
        n.accountId = event.accountId();
        n.message   = "Welcome! Your savings account " + event.accountNumber() + " is now open.";
        n.status    = "PENDING";
        return n;
    }

    public static Notification transferCompleted(TransferCompletedEvent event) {
        Notification notification = new Notification();

        notification.eventId = event.eventId();
        notification.transferId = event.transferId();
        notification.accountId = event.fromAccountId();
        notification.message = "Your transfer of "
                + event.amount() + " was completed successfully.";
        notification.status = "PENDING";

        return notification;
    }
}