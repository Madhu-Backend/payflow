package com.payflow.payment.web;

import com.payflow.payment.entity.Payment;
import com.payflow.payment.service.PaymentService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public PaymentView pay(@RequestBody PayRequest request) {
        Payment p = service.pay(request.accountId(), request.amount(), request.currency(), request.ownerEmail());
        return new PaymentView(p.getId(), p.getAccountId(), p.getAmount(), p.getCurrency(), p.getStatus());
    }

    public record PayRequest(UUID accountId, BigDecimal amount, String currency, String ownerEmail) {
    }

    public record PaymentView(UUID id, UUID accountId, BigDecimal amount, String currency, String status) {
    }
}
