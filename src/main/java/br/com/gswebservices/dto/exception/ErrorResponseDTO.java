package br.com.gswebservices.dto.exception;

import java.time.Instant;

public record ErrorResponseDTO(
        String error,
        String message,
        Integer status,
        Instant timestamp
) {
}