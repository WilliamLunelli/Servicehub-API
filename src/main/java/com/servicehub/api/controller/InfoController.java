package com.servicehub.api.controller;

import com.servicehub.api.model.dto.InfoResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Info")
@RestController
public class InfoController {

    @GetMapping("/api/v1/info")
    public InfoResponse info() {
        return new InfoResponse("OK", "1.0.0", "ServiceHub API");
    }
}
