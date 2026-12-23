package com.payflow.notification.web;

import com.payflow.notification.entity.Notification;
import com.payflow.notification.repository.NotificationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Served by the monolith today and by notification-service after the cutover, unchanged.
 * The gateway decides which one the caller reaches.
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationRepository notifications;

    public NotificationController(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    public List<NotificationView> list() {
        return notifications.findAll().stream().map(NotificationView::from).toList();
    }

    @GetMapping("/{id}")
    public NotificationView get(@PathVariable UUID id) {
        Notification n = notifications.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No notification " + id));
        return NotificationView.from(n);
    }

    public record NotificationView(UUID id, UUID paymentId, String recipient, String subject, String status) {
        static NotificationView from(Notification n) {
            return new NotificationView(n.getId(), n.getPaymentId(), n.getRecipient(), n.getSubject(), n.getStatus());
        }
    }
}
