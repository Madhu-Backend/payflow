package com.payflow.contracts.fraud;

/** Our language for a fraud outcome. */
public record FraudDecision(boolean allowed, int score) {
}
