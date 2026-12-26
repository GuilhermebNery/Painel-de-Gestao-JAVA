package com.oxynhub.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ApiErrorResponse(
        int status,
        String erro,
        String mensagem,
        LocalDateTime timestamp,
        List<String> detalhes
) {
    public ApiErrorResponse(int status, String erro, String mensagem) {
        this(status, erro, mensagem, LocalDateTime.now(), List.of());
    }
}
