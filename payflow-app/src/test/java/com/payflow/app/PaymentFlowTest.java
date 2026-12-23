package com.payflow.app;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payflow.account.service.AccountService;
import com.payflow.contracts.account.AccountPort;
import com.payflow.contracts.account.AccountView;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end smoke test for the happy path: create account -> pay -> notification appears.
 * Run with: mvn -q -pl payflow-app -am test
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PaymentFlowTest {

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    @Autowired
    AccountPort accounts;

    @Autowired
    ObjectMapper json;

    @Test
    void paying_moves_money_and_notifies() throws Exception {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        // 1. create an account with 500.00 through the API
        Map<String, Object> account = Map.of(
                "ownerName", "Ada Lovelace",
                "ownerEmail", "ada@example.com",
                "balance", "500.00",
                "currency", "GBP");
        ResponseEntity<String> created = rest.postForEntity(
                "http://localhost:" + port + "/api/accounts",
                new HttpEntity<>(account, headers), String.class);
        assertThat(created.getStatusCode().is2xxSuccessful()).isTrue();
        UUID accountId = UUID.fromString(json.readTree(created.getBody()).get("id").asText());

        // 2. pay 120.00
        Map<String, Object> body = Map.of(
                "accountId", accountId.toString(),
                "amount", "120.00",
                "currency", "GBP",
                "ownerEmail", "ada@example.com");
        ResponseEntity<String> pay = rest.postForEntity(
                "http://localhost:" + port + "/api/payments",
                new HttpEntity<>(body, headers), String.class);
        assertThat(pay.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(json.readTree(pay.getBody()).get("status").asText()).isEqualTo("COMPLETED");

        // 3. balance is now 380.00
        AccountView after = accounts.get(accountId);
        assertThat(after.balance()).isEqualByComparingTo("380.00");

        // 4. a notification was produced by the event listener
        JsonNode notifications = json.readTree(
                rest.getForObject("http://localhost:" + port + "/api/notifications", String.class));
        assertThat(notifications.isArray()).isTrue();
        assertThat(notifications.size()).isGreaterThanOrEqualTo(1);
    }
}
