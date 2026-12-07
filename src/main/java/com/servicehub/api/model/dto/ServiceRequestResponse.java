package com.servicehub.api.model.dto;

import com.servicehub.api.model.RequestStatus;
import com.servicehub.api.model.ServiceRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ServiceRequestResponse(Long id, Long serviceId, String serviceTitle, Long clientId, String clientName,
                                     Long providerId, RequestStatus status, BigDecimal totalPrice,
                                     LocalDateTime scheduledAt, String notes,
                                     LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static ServiceRequestResponse from(ServiceRequest r) {
        return new ServiceRequestResponse(r.getId(), r.getService().getId(), r.getService().getTitle(),
                r.getClient().getId(), r.getClient().getName(), r.getService().getProvider().getId(),
                r.getStatus(), r.getTotalPrice(), r.getScheduledAt(), r.getNotes(),
                r.getCreatedAt(), r.getUpdatedAt());
    }
}
