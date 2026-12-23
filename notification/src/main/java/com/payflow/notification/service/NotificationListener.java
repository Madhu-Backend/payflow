package com.payflow.notification.service;

import com.payflow.contracts.event.PaymentCompleted;
import com.payflow.notification.entity.Notification;
import com.payflow.notification.repository.NotificationRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * This is the context the exercise extracts first: it is the lowest risk, fire-and-forget,
 * and a bug in it should never take down checkout. Once it runs as its own service, the
 * event listener becomes a queue consumer.
 */
@Component
public class NotificationListener {

    private final NotificationRepository notifications;

    public NotificationListener(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @EventListener
    @Transactional
    public void on(PaymentCompleted event) {
        String subject = "Payment " + event.paymentId() + " completed";
        String body = "We received your payment of " + event.amount() + " " + event.currency() + ".";
        notifications.save(new Notification(
                UUID.randomUUID(), event.paymentId(), event.ownerEmail(), subject, body, "SENT"));
    }
}
