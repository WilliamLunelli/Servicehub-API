package com.servicehub.api.controller;

import com.servicehub.api.model.dto.*;
import com.servicehub.api.service.ReviewService;
import com.servicehub.api.service.ServiceRequestService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Tag(name = "Ordens de servico", description = "Contratacao, andamento e avaliacao")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/service-requests")
public class ServiceRequestController {

    private final ServiceRequestService service;
    private final ReviewService reviewService;

    public ServiceRequestController(ServiceRequestService service, ReviewService reviewService) {
        this.service = service;
        this.reviewService = reviewService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENT', 'PROVIDER')")
    public ResponseEntity<ServiceRequestResponse> create(@Valid @RequestBody ServiceRequestCreate request) {
        ServiceRequestResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/service-requests/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public ServiceRequestResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PatchMapping("/{id}/status")
    public ServiceRequestResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return service.changeStatus(id, request.status());
    }

    @PostMapping("/{id}/reviews")
    public ResponseEntity<ReviewResponse> review(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        ReviewResponse created = reviewService.create(id, request);
        return ResponseEntity.created(URI.create("/api/v1/reviews/" + created.id())).body(created);
    }
}
