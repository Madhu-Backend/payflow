package com.payflow.ledger.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "ledger_entries", schema = "ledger")
public class LedgerEntry {

    @Id
    private UUID id;
    private UUID paymentId;
    private UUID accountId;
    private BigDecimal amount;
    private String direction;

    protected LedgerEntry() {
    }

    public LedgerEntry(UUID id, UUID paymentId, UUID accountId, BigDecimal amount, String direction) {
        this.id = id;
        this.paymentId = paymentId;
        this.accountId = accountId;
        this.amount = amount;
        this.direction = direction;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPaymentId() {
        return paymentId;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDirection() {
        return direction;
    }
}
