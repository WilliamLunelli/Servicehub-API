package com.servicehub.api.model.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record ServiceRequestCreate(
        @NotNull(message = "O serviceId e obrigatorio")
        @Positive(message = "O serviceId deve ser positivo")
        Long serviceId,
        @Future(message = "A data agendada deve estar no futuro")
        LocalDateTime scheduledAt,
        @Size(max = 1000, message = "As observacoes devem ter no maximo 1000 caracteres")
        String notes) {
}
