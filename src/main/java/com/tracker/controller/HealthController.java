package com.tracker.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Cloud Health Check controller for Render, Railway, AWS, and external uptime monitors.
 * Returns 200 OK without requiring database transactions or authentication.
 */
@RestController
public class HealthController {

    @GetMapping(value = {"/health", "/ping"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "CareerPulse - Job Application Tracker",
                "timestamp", System.currentTimeMillis()
        ));
    }
}
