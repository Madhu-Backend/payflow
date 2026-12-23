package com.payflow.contracts.event;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Published by Payment when money has moved.
 *
 * <p>Ledger and Notification react to it. This is the seam that lets Notification be lifted out
 * into its own service later: today it is an in-process event, tomorrow it is a message on a broker.
 */
public record PaymentCompleted(
        UUID paymentId,
        UUID accountId,
        BigDecimal amount,
        String currency,
        String ownerEmail) {
}
