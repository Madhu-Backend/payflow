package com.payflow.account.service;

import com.payflow.account.entity.Account;
import com.payflow.account.repository.AccountRepository;
import com.payflow.audit.autoconfigure.AuditService;
import com.payflow.contracts.account.AccountPort;
import com.payflow.contracts.account.AccountView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.UUID;

/** Implements the shared port. This is the only door into Account's data. */
@Service
@Transactional
public class AccountService implements AccountPort {

    private final AccountRepository repository;
    private final AuditService auditService;

    public AccountService(AccountRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public AccountView get(UUID accountId) {
        auditService.log("Account get Start");
        Account a = find(accountId);
        return new AccountView(a.getId(), a.getOwnerName(), a.getBalance(), a.getCurrency());
    }

    @Override
    public void debit(UUID accountId, BigDecimal amount) {
        auditService.log("Account Debit Start");
        Account a = find(accountId);
        if (a.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance for account " + accountId);
        }
        a.setBalance(a.getBalance().subtract(amount));
        repository.save(a);
    }

    public AccountView create(String ownerName, String ownerEmail, BigDecimal balance, String currency) {
        auditService.log("Account Create Start");
        Account a = new Account(UUID.randomUUID(), ownerName, ownerEmail, balance, currency);
        repository.save(a);
        return new AccountView(a.getId(), a.getOwnerName(), a.getBalance(), a.getCurrency());
    }

    private Account find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No account " + id));
    }
}
