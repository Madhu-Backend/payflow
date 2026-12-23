package com.payflow.contracts.fraud;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Inbound port for the Fraud bounded context.
 *
 * <p>Fraud wraps a third-party scoring API. The third party's language (account refs, minor units)
 * stops at Fraud's anti-corruption layer and never leaks to callers, who only see {@link FraudDecision}.
 */
public interface FraudPort {

    FraudDecision check(UUID paymentId, UUID accountId, BigDecimal amount);
}
