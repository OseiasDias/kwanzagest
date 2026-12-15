package com.kwanzagest.conta.mapper;

import com.kwanzagest.conta.dto.request.CreateAccountRequest;
import com.kwanzagest.conta.dto.request.UpdateAccountRequest;
import com.kwanzagest.conta.dto.response.AccountResponse;
import com.kwanzagest.conta.entity.FinancialAccount;
import com.kwanzagest.utilizador.entity.User;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public FinancialAccount toEntity(CreateAccountRequest request, User user) {
        return FinancialAccount.builder()
                .user(user)
                .name(request.getName())
                .accountType(request.getAccountType())
                .institution(request.getInstitution())
                .initialBalance(request.getInitialBalance())
                .currentBalance(request.getInitialBalance())
                .currency(request.getCurrency() != null ? request.getCurrency() : "AOA")
                .description(request.getDescription())
                .active(true)
                .build();
    }

    public AccountResponse toResponse(FinancialAccount account) {
        return AccountResponse.builder()
                .id(account.getId())
                .name(account.getName())
                .accountType(account.getAccountType())
                .institution(account.getInstitution())
                .initialBalance(account.getInitialBalance())
                .currentBalance(account.getCurrentBalance())
                .currency(account.getCurrency())
                .description(account.getDescription())
                .active(account.isActive())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }

    public void applyUpdate(FinancialAccount account, UpdateAccountRequest request) {
        if (request.getName() != null) {
            account.setName(request.getName());
        }
        if (request.getAccountType() != null) {
            account.setAccountType(request.getAccountType());
        }
        if (request.getInstitution() != null) {
            account.setInstitution(request.getInstitution());
        }
        if (request.getCurrency() != null) {
            account.setCurrency(request.getCurrency());
        }
        if (request.getDescription() != null) {
            account.setDescription(request.getDescription());
        }
    }
}