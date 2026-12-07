package com.servicehub.api.controller;

import com.servicehub.api.model.dto.ReviewResponse;
import com.servicehub.api.model.dto.ServiceOfferingRequest;
import com.servicehub.api.model.dto.ServiceOfferingResponse;
import com.servicehub.api.service.ReviewService;
import com.servicehub.api.service.ServiceOfferingService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Tag(name = "Servicos", description = "Catalogo de servicos")
@RestController
@RequestMapping("/api/v1/services")
public class ServiceOfferingController {

    private final ServiceOfferingService service;
    private final ReviewService reviewService;

    public ServiceOfferingController(ServiceOfferingService service, ReviewService reviewService) {
        this.service = service;
        this.reviewService = reviewService;
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @PreAuthorize("hasRole('PROVIDER')")
    public ResponseEntity<ServiceOfferingResponse> create(@Valid @RequestBody ServiceOfferingRequest request) {
        ServiceOfferingResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/services/" + created.id())).body(created);
    }

    @GetMapping
    public PagedModel<ServiceOfferingResponse> findAll(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(service.findActive(pageable));
    }

    @GetMapping("/{id}")
    public ServiceOfferingResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/reviews")
    public PagedModel<ReviewResponse> findReviews(@PathVariable Long id,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(reviewService.findByService(id, pageable));
    }
}
