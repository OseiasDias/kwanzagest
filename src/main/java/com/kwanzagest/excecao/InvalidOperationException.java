package com.kwanzagest.excecao;

import com.kwanzagest.comum.enums.ErrorCode;
import lombok.Getter;

@Getter
public class InvalidOperationException extends RuntimeException {

    private final ErrorCode errorCode = ErrorCode.INVALID_OPERATION;

    public InvalidOperationException(String message) {
        super(message);
    }

    public InvalidOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}