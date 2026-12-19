package com.cafegaming.backend;

import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {
    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/db")
    public ResponseEntity<Map<String, Object>> database() {
        try {
            Map<String, Object> info = jdbcTemplate.queryForMap(
                "SELECT USER AS DB_USER, SYS_CONTEXT('USERENV','SERVICE_NAME') AS SERVICE_NAME, 1 AS OK FROM DUAL"
            );
            return ResponseEntity.ok(Map.of("status", "UP", "database", info));
        } catch (DataAccessException ex) {
            // Do not return connection strings, usernames, or passwords in API responses.
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("status", "DOWN", "message", "Oracle connection failed. Check DB_URL, DB_USERNAME and DB_PASSWORD in the backend environment."));
        }
    }
}
