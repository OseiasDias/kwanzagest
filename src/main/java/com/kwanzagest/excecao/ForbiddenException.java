package com.kwanzagest.excecao;

import com.kwanzagest.comum.enums.ErrorCode;
import lombok.Getter;

@Getter
public class ForbiddenException extends RuntimeException {

    private final ErrorCode errorCode = ErrorCode.FORBIDDEN;

    public ForbiddenException(String message) {
        super(message);
    }

    public ForbiddenException() {
        super(ErrorCode.FORBIDDEN.getDefaultMessage());
    }
}