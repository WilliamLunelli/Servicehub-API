package com.servicehub.api.model.dto;

import com.servicehub.api.model.ServiceCategory;
import com.servicehub.api.model.ServiceOffering;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ServiceOfferingResponse(Long id, String title, String description, BigDecimal price,
                                      ServiceCategory category, boolean active, Long providerId,
                                      String providerName, LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static ServiceOfferingResponse from(ServiceOffering s) {
        return new ServiceOfferingResponse(s.getId(), s.getTitle(), s.getDescription(), s.getPrice(),
                s.getCategory(), s.isActive(), s.getProvider().getId(), s.getProvider().getName(),
                s.getCreatedAt(), s.getUpdatedAt());
    }
}
