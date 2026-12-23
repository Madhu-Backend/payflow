package com.payflow.ledger.service;

import com.payflow.contracts.event.PaymentCompleted;
import com.payflow.ledger.entity.LedgerEntry;
import com.payflow.ledger.repository.LedgerEntryRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Reacts to the event instead of being called by Payment. Keeps the two contexts decoupled. */
@Component
public class LedgerListener {

    private final LedgerEntryRepository entries;

    public LedgerListener(LedgerEntryRepository entries) {
        this.entries = entries;
    }

    @EventListener
    @Transactional
    public void on(PaymentCompleted event) {
        entries.save(new LedgerEntry(
                UUID.randomUUID(),
                event.paymentId(),
                event.accountId(),
                event.amount(),
                "DEBIT"));
    }
}
