package com.payflow.fraud.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "fraud_checks", schema = "fraud")
public class FraudCheck {

    @Id
    private UUID id;
    private UUID paymentId;
    private UUID accountId;
    private int score;
    private String decision;

    protected FraudCheck() {
    }

    public FraudCheck(UUID id, UUID paymentId, UUID accountId, int score, String decision) {
        this.id = id;
        this.paymentId = paymentId;
        this.accountId = accountId;
        this.score = score;
        this.decision = decision;
    }

    public UUID getId() {
        return id;
    }

    public int getScore() {
        return score;
    }

    public String getDecision() {
        return decision;
    }
}
