package com.servicehub.api.model.dto;

import com.servicehub.api.model.ServiceCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/** Sem providerId: o prestador vem sempre do token (protecao contra mass assignment). */
public record ServiceOfferingRequest(
        @NotBlank(message = "O titulo e obrigatorio")
        @Size(min = 3, max = 150, message = "O titulo deve ter entre 3 e 150 caracteres")
        String title,
        @Size(max = 2000, message = "A descricao deve ter no maximo 2000 caracteres")
        String description,
        @NotNull(message = "O preco e obrigatorio")
        @DecimalMin(value = "0.01", message = "O preco deve ser maior que zero")
        @DecimalMax(value = "99999999.99", message = "O preco excede o limite")
        BigDecimal price,
        @NotNull(message = "A categoria e obrigatoria")
        ServiceCategory category) {
}
