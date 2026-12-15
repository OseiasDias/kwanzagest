package com.kwanzagest.transacao.mapper;

import com.kwanzagest.categoria.entity.Category;
import com.kwanzagest.conta.entity.FinancialAccount;
import com.kwanzagest.transacao.dto.request.CreateTransactionRequest;
import com.kwanzagest.transacao.dto.request.UpdateTransactionRequest;
import com.kwanzagest.transacao.dto.response.TransactionResponse;
import com.kwanzagest.transacao.entity.Transaction;
import com.kwanzagest.utilizador.entity.User;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public Transaction toEntity(CreateTransactionRequest request,
                                User user,
                                FinancialAccount account,
                                Category category) {
        return Transaction.builder()
                .user(user)
                .account(account)
                .category(category)
                .type(request.getType())
                .amount(request.getAmount())
                .description(request.getDescription())
                .transactionDate(request.getTransactionDate())
                .paymentMethod(request.getPaymentMethod() != null
                        ? request.getPaymentMethod() : com.kwanzagest.transacao.enums.PaymentMethod.CASH)
                .status(com.kwanzagest.transacao.enums.TransactionStatus.COMPLETED)
                .reference(request.getReference())
                .notes(request.getNotes())
                .build();
    }

    public TransactionResponse toResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .accountId(t.getAccount().getId())
                .accountName(t.getAccount().getName())
                .categoryId(t.getCategory().getId())
                .categoryName(t.getCategory().getName())
                .type(t.getType())
                .amount(t.getAmount())
                .description(t.getDescription())
                .transactionDate(t.getTransactionDate())
                .paymentMethod(t.getPaymentMethod())
                .status(t.getStatus())
                .reference(t.getReference())
                .notes(t.getNotes())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }

    public void applyUpdate(Transaction t, UpdateTransactionRequest request) {
        if (request.getCategoryId() != null) {
            // A categoria é resolvida no service e injetada via parâmetro alternativo
            // Ver método applyUpdateWithCategory abaixo
        }
        if (request.getAmount() != null) {
            t.setAmount(request.getAmount());
        }
        if (request.getDescription() != null) {
            t.setDescription(request.getDescription());
        }
        if (request.getTransactionDate() != null) {
            t.setTransactionDate(request.getTransactionDate());
        }
        if (request.getPaymentMethod() != null) {
            t.setPaymentMethod(request.getPaymentMethod());
        }
        if (request.getReference() != null) {
            t.setReference(request.getReference());
        }
        if (request.getNotes() != null) {
            t.setNotes(request.getNotes());
        }
    }

    public void applyUpdateWithCategory(Transaction t, UpdateTransactionRequest request, Category newCategory) {
        applyUpdate(t, request);
        if (newCategory != null) {
            t.setCategory(newCategory);
        }
    }
}