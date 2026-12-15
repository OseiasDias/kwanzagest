package com.kwanzagest.integracao;

import com.kwanzagest.autenticacao.dto.request.RegisterRequest;
import com.kwanzagest.conta.dto.request.CreateAccountRequest;
import com.kwanzagest.conta.enums.AccountType;
import com.kwanzagest.transacao.dto.request.CreateTransactionRequest;
import com.kwanzagest.transacao.enums.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    private String token;
    private UUID accountId;
    private UUID expenseCategoryId;

    @BeforeEach
    void setUp() {
        String email = "tx-" + UUID.randomUUID() + "@kwanzagest.ao";
        RegisterRequest reg = RegisterRequest.builder()
                .fullName("TX Teste").email(email).password("Kwanza2026!").build();

        ResponseEntity<String> regResp = rest.postForEntity("/api/v1/auth/register", reg, String.class);
        // extrair token com JsonPath ou Jackson (simplificado aqui com regex)
        String body = regResp.getBody();
        token = body.replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");

        // criar conta
        CreateAccountRequest acc = CreateAccountRequest.builder()
                .name("Conta Teste").accountType(AccountType.BANK)
                .initialBalance(new BigDecimal("100000.00")).build();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> accResp = rest.exchange(
                "/api/v1/accounts", HttpMethod.POST, new HttpEntity<>(acc, headers), String.class);
        accountId = UUID.fromString(
                accResp.getBody().replaceAll(".*\"id\":\"([^\"]+)\".*", "$1"));

        // listar categorias e escolher a primeira de despesa
        ResponseEntity<String> catResp = rest.exchange(
                "/api/v1/categories?type=EXPENSE", HttpMethod.GET,
                new HttpEntity<>(headers), String.class);
        expenseCategoryId = UUID.fromString(
                catResp.getBody().replaceAll(".*\"id\":\"([^\"]+)\".*", "$1"));
    }

    @Test
    void createExpense_shouldUpdateBalance() {
        CreateTransactionRequest tx = CreateTransactionRequest.builder()
                .accountId(accountId).categoryId(expenseCategoryId)
                .type(TransactionType.EXPENSE)
                .amount(new BigDecimal("1000.00"))
                .transactionDate(LocalDate.now())
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> resp = rest.exchange(
                "/api/v1/transactions", HttpMethod.POST,
                new HttpEntity<>(tx, headers), String.class);

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<String> accResp = rest.exchange(
                "/api/v1/accounts/" + accountId, HttpMethod.GET,
                new HttpEntity<>(headers), String.class);
        assertThat(accResp.getBody()).contains("99000.00");
    }
}