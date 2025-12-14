package com.cloudeagle.integration.controller;

import com.cloudeagle.integration.entity.ApiConfiguration;
import com.cloudeagle.integration.repository.ApiConfigurationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/configurations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // For development only
public class ConfigurationController {

    private final ApiConfigurationRepository configRepository;

    /**
     * Create or update API configuration
     * POST /api/v1/configurations
     */
    @PostMapping
    public ResponseEntity<ApiConfiguration> createConfiguration(
            @RequestBody ApiConfiguration config) {

        log.info("Creating/updating configuration for app: {}", config.getAppName());

        ApiConfiguration saved = configRepository.save(config);
        return ResponseEntity.ok(saved);
    }

    /**
     * Get all configurations
     * GET /api/v1/configurations
     */
    @GetMapping
    public ResponseEntity<List<ApiConfiguration>> getAllConfigurations() {
        return ResponseEntity.ok(configRepository.findAll());
    }

    /**
     * Get configuration by app name
     * GET /api/v1/configurations/calendly
     */
    @GetMapping("/{appName}")
    public ResponseEntity<ApiConfiguration> getConfiguration(
            @PathVariable String appName) {

        return configRepository.findByAppName(appName)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Delete configuration
     * DELETE /api/v1/configurations/5
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteConfiguration(
            @PathVariable Long id) {

        configRepository.deleteById(id);

        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Configuration deleted");

        return ResponseEntity.ok(response);
    }

    /**
     * Activate/deactivate configuration
     * PATCH /api/v1/configurations/5/toggle
     */
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ApiConfiguration> toggleConfiguration(
            @PathVariable Long id) {

        return configRepository.findById(id)
                .map(config -> {
                    config.setActive(!config.getActive());
                    return ResponseEntity.ok(configRepository.save(config));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}