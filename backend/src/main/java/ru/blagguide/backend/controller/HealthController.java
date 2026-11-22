package ru.blagguide.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        try {
            Map<String, Object> versions = jdbcTemplate.queryForMap(
                    "SELECT version() AS pg_version, PostGIS_Version() AS postgis_version"
            );
            body.put("status", "OK");
            body.put("city", "Blagoveshchensk");
            body.put("postgres", versions.get("pg_version"));
            body.put("postgis", versions.get("postgis_version"));
            return ResponseEntity.ok(body);
        } catch (Exception ex) {
            body.put("status", "ERROR");
            body.put("city", "Blagoveshchensk");
            body.put("error", ex.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
        }
    }
}
