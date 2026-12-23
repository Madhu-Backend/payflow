package com.payflow.account.web;

import com.payflow.account.service.AccountService;
import com.payflow.contracts.account.AccountView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public AccountView get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    public AccountView create(@RequestBody CreateAccountRequest request) {
        return service.create(request.ownerName(), request.ownerEmail(), request.balance(), request.currency());
    }

    public record CreateAccountRequest(String ownerName, String ownerEmail, BigDecimal balance, String currency) {
    }
}
