package com.tracker.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cloud Health Check controller for Render, Railway, AWS, and external uptime monitors.
 * Reports actual service and database connection status accurately.
 */
@RestController
public class HealthController {

    @Autowired(required = false)
    private DataSource dataSource;

    @GetMapping(value = {"/health", "/ping"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("service", "CareerPulse - Smart Job Application Tracker");
        response.put("timestamp", System.currentTimeMillis());

        boolean dbUp = false;
        String dbDetails = "NO_DATASOURCE";

        if (dataSource != null) {
            try (Connection conn = dataSource.getConnection()) {
                if (conn.isValid(1)) {
                    dbUp = true;
                    dbDetails = "CONNECTED (" + conn.getMetaData().getDatabaseProductName() + ")";
                } else {
                    dbDetails = "CONNECTION_INVALID";
                }
            } catch (Exception ex) {
                dbDetails = "UNAVAILABLE (" + ex.getClass().getSimpleName() + ")";
            }
        }

        response.put("database", dbDetails);

        if (dbUp) {
            response.put("status", "UP");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "STARTING_OR_DEGRADED");
            // Return 200 so container remains alive during DB cold-start, but accurately reports status
            return ResponseEntity.ok(response);
        }
    }
}
