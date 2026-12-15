package com.kwanzagest.excecao;

import com.kwanzagest.comum.enums.ErrorCode;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class InsufficientBalanceException extends RuntimeException {

    private final ErrorCode errorCode = ErrorCode.INSUFFICIENT_BALANCE;
    private final BigDecimal available;
    private final BigDecimal required;

    public InsufficientBalanceException(String message) {
        super(message);
        this.available = null;
        this.required = null;
    }

    public InsufficientBalanceException(String accountName,
                                        BigDecimal available,
                                        BigDecimal required) {
        super(String.format(
                "Saldo insuficiente na conta '%s'. Disponível: %s, necessário: %s",
                accountName, available, required));
        this.available = available;
        this.required = required;
    }
}