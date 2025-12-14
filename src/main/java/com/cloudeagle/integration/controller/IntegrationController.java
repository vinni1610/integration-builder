package com.cloudeagle.integration.controller;

import com.cloudeagle.integration.entity.FetchedUser;
import com.cloudeagle.integration.service.IntegrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/integrations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // For development only
public class IntegrationController {

    private final IntegrationService integrationService;

    /**
     * Sync users from external system
     * POST /api/v1/integrations/sync/calendly
     * Header: X-API-Token: your_calendly_token
     */
    @PostMapping("/sync/{appName}")
    public ResponseEntity<Map<String, Object>> syncUsers(
            @PathVariable String appName,
            @RequestHeader("X-API-Token") String apiToken) {

        log.info("Received sync request for app: {}", appName);

        List<FetchedUser> users = integrationService.syncUsers(appName, apiToken);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("app", appName);
        response.put("userCount", users.size());
        response.put("message", "Users synced successfully");
        response.put("users", users);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all synced users for an app
     * GET /api/v1/integrations/users/calendly
     */
    @GetMapping("/users/{appName}")
    public ResponseEntity<Map<String, Object>> getUsers(
            @PathVariable String appName) {

        log.info("Fetching users for app: {}", appName);

        List<FetchedUser> users = integrationService.getUsers(appName);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("app", appName);
        response.put("count", users.size());
        response.put("users", users);

        return ResponseEntity.ok(response);
    }

    /**
     * Get user count for an app
     * GET /api/v1/integrations/count/calendly
     */
    @GetMapping("/count/{appName}")
    public ResponseEntity<Map<String, Object>> getUserCount(
            @PathVariable String appName) {

        long count = integrationService.getUserCount(appName);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("app", appName);
        response.put("count", count);

        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint
     * GET /api/v1/integrations/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Integration service is running");
        return ResponseEntity.ok(response);
    }
}