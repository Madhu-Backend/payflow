package com.payflow.notification.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "notifications", schema = "notification")
public class Notification {

    @Id
    private UUID id;
    private UUID paymentId;
    private String recipient;
    private String subject;
    private String body;
    private String status;

    protected Notification() {
    }

    public Notification(UUID id, UUID paymentId, String recipient, String subject, String body, String status) {
        this.id = id;
        this.paymentId = paymentId;
        this.recipient = recipient;
        this.subject = subject;
        this.body = body;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPaymentId() {
        return paymentId;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public String getStatus() {
        return status;
    }
}
