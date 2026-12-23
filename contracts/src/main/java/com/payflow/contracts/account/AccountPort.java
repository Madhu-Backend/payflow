package com.payflow.contracts.account;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Inbound port for the Account bounded context.
 *
 * <p>Other modules depend on THIS interface, never on Account's entity or repository.
 * The Account module provides the implementation; the composition root (payflow-app) wires them.
 */
public interface AccountPort {

    AccountView get(UUID accountId);

    /** Move money out of the account, or fail loudly if the balance is short. */
    void debit(UUID accountId, BigDecimal amount);
}
