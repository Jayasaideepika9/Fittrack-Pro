package com.fittrackpro.notification.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatusController {

    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
                "service", "notification-service",
                "status", "running",
                "api", "Use FitTrack Pro through the API gateway on http://localhost:8080"
        );
    }
}
