package com.kwanzagest.comum.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    // 400
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Erro de validação"),
    INVALID_ARGUMENT(HttpStatus.BAD_REQUEST, "Argumento inválido"),
    INVALID_OPERATION(HttpStatus.BAD_REQUEST, "Operação inválida"),

    // 401
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Não autenticado"),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "Token inválido ou expirado"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"),

    // 403
    FORBIDDEN(HttpStatus.FORBIDDEN, "Acesso negado"),

    // 404
    NOT_FOUND(HttpStatus.NOT_FOUND, "Recurso não encontrado"),

    // 409
    CONFLICT(HttpStatus.CONFLICT, "Conflito de dados"),
    DUPLICATE_RESOURCE(HttpStatus.CONFLICT, "Recurso duplicado"),
    INSUFFICIENT_BALANCE(HttpStatus.CONFLICT, "Saldo insuficiente"),

    // 422
    BUSINESS_ERROR(HttpStatus.UNPROCESSABLE_ENTITY, "Erro de negócio"),

    // 500
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }
}