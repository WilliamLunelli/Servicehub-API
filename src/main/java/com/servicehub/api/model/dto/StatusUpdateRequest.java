package com.servicehub.api.model.dto;

import com.servicehub.api.model.RequestStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull(message = "O status e obrigatorio") RequestStatus status) {
}
