package com.payflow.fraud.service;

import org.springframework.stereotype.Component;

/**
 * Stands in for the real vendor call. Replace this with an HTTP client when you wire the real thing;
 * the rest of the codebase will not notice.
 */
@Component
public class StubThirdPartyFraudApi implements ThirdPartyFraudApi {

    @Override
    public int riskScore(String accountRef, long amountInMinorUnits) {
        // Naive rule: anything over 10,000 units is treated as risky.
        return amountInMinorUnits > 1_000_000L ? 90 : 10;
    }
}
