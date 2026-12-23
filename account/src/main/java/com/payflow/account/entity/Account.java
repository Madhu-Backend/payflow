package com.payflow.account.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Owned by the Account context. Lives only in the {@code account} schema.
 * No other module may import this class (enforced by ModuleBoundaryTest).
 */
@Entity
@Table(name = "accounts", schema = "account")
public class Account {

    @Id
    private UUID id;
    private String ownerName;
    private String ownerEmail;
    private BigDecimal balance;
    private String currency;

    protected Account() {
        // for JPA
    }

    public Account(UUID id, String ownerName, String ownerEmail, BigDecimal balance, String currency) {
        this.id = id;
        this.ownerName = ownerName;
        this.ownerEmail = ownerEmail;
        this.balance = balance;
        this.currency = currency;
    }

    public UUID getId() {
        return id;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getCurrency() {
        return currency;
    }
}
