package com.payflow.fraud.service;

import com.payflow.contracts.fraud.FraudDecision;
import com.payflow.contracts.fraud.FraudPort;
import com.payflow.fraud.entity.FraudCheck;
import com.payflow.fraud.repository.FraudCheckRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * The anti-corruption layer. It translates OUR request into the vendor's language, calls out,
 * and translates the vendor's answer back into OUR {@link FraudDecision}. If the vendor is swapped,
 * only this class and its API interface change.
 */
@Service
public class FraudService implements FraudPort {

    private final ThirdPartyFraudApi vendor;
    private final FraudCheckRepository checks;

    public FraudService(ThirdPartyFraudApi vendor, FraudCheckRepository checks) {
        this.vendor = vendor;
        this.checks = checks;
    }

    @Override
    @Transactional
    public FraudDecision check(UUID paymentId, UUID accountId, BigDecimal amount) {
        long minorUnits = amount.movePointRight(2).longValueExact();
        int score = vendor.riskScore(accountId.toString(), minorUnits);

        boolean allowed = score < 80;
        checks.save(new FraudCheck(UUID.randomUUID(), paymentId, accountId, score, allowed ? "ALLOW" : "BLOCK"));
        return new FraudDecision(allowed, score);
    }
}
