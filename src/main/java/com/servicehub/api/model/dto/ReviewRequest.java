package com.servicehub.api.model.dto;

import jakarta.validation.constraints.*;

public record ReviewRequest(
        @NotNull(message = "A nota e obrigatoria")
        @Min(value = 1, message = "A nota minima e 1")
        @Max(value = 5, message = "A nota maxima e 5")
        Integer rating,
        @Size(max = 1000, message = "O comentario deve ter no maximo 1000 caracteres")
        String comment) {
}
