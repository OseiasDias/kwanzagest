package com.kwanzagest.excecao;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kwanzagest.comum.enums.ErrorCode;
import lombok.*;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private boolean success;
    private int status;
    private ErrorCode errorCode;
    private String message;
    private String path;
    private Map<String, String> fieldErrors;
    private Instant timestamp;

    public static ErrorResponse of(int status,
                                   ErrorCode errorCode,
                                   String message,
                                   String path) {
        return ErrorResponse.builder()
                .success(false)
                .status(status)
                .errorCode(errorCode)
                .message(message)
                .path(path)
                .timestamp(Instant.now())
                .build();
    }

    public static ErrorResponse of(int status,
                                   ErrorCode errorCode,
                                   String message,
                                   String path,
                                   Map<String, String> fieldErrors) {
        return ErrorResponse.builder()
                .success(false)
                .status(status)
                .errorCode(errorCode)
                .message(message)
                .path(path)
                .fieldErrors(fieldErrors)
                .timestamp(Instant.now())
                .build();
    }
}