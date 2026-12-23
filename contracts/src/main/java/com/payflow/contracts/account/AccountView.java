package com.payflow.contracts.account;

import java.math.BigDecimal;
import java.util.UUID;

/** A read-only snapshot of an account. Deliberately not the JPA entity. */
public record AccountView(UUID id, String ownerName, BigDecimal balance, String currency) {
}
