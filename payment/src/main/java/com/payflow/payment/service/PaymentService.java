package com.payflow.payment.service;

import com.payflow.contracts.account.AccountPort;
import com.payflow.contracts.event.PaymentCompleted;
import com.payflow.contracts.fraud.FraudDecision;
import com.payflow.contracts.fraud.FraudPort;
import com.payflow.payment.entity.Payment;
import com.payflow.payment.repository.PaymentRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * The heart of the saga, done in-process for now:
 *   1. ask Fraud (through its port)
 *   2. debit Account (through its port) - this is the cross-context call that becomes a network hop
 *   3. store the Payment
 *   4. publish PaymentCompleted for Ledger and Notification to react to
 */
@Service
public class PaymentService {

    private final PaymentRepository payments;
    private final AccountPort accounts;
    private final FraudPort fraud;
    private final ApplicationEventPublisher events;

    public PaymentService(PaymentRepository payments,
                          AccountPort accounts,
                          FraudPort fraud,
                          ApplicationEventPublisher events) {
        this.payments = payments;
        this.accounts = accounts;
        this.fraud = fraud;
        this.events = events;
    }

    @Transactional
    public Payment pay(UUID accountId, BigDecimal amount, String currency, String ownerEmail) {
        UUID paymentId = UUID.randomUUID();

        FraudDecision decision = fraud.check(paymentId, accountId, amount);
        if (!decision.allowed()) {
            Payment rejected = new Payment(paymentId, accountId, amount, currency, "REJECTED");
            payments.save(rejected);
            return rejected;
        }

        accounts.debit(accountId, amount);

        Payment payment = new Payment(paymentId, accountId, amount, currency, "COMPLETED");
        payments.save(payment);
        events.publishEvent(new PaymentCompleted(paymentId, accountId, amount, currency, ownerEmail));
        return payment;
    }
}
