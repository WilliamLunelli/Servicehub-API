package com.servicehub.api.controller;

import com.servicehub.api.model.dto.ReviewResponse;
import com.servicehub.api.service.ReviewService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Avaliacoes")
@RestController
public class ReviewController {

    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    @GetMapping("/api/v1/reviews/{id}")
    public ReviewResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }
}
