package com.cloudeagle.integration.service;

import com.cloudeagle.integration.entity.ApiConfiguration;
import com.cloudeagle.integration.entity.FetchedUser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class GenericApiService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    /**
     * GENERIC METHOD to fetch users from ANY external API
     * This method works for Calendly, Dropbox, or any other API
     */
    @Retryable(
            retryFor = {RestClientException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public List<FetchedUser> fetchUsers(ApiConfiguration config, String apiToken) {
        log.info("=== Starting user fetch for app: {} ===", config.getAppName());

        List<FetchedUser> allUsers = new ArrayList<>();
        String nextPageToken = null;
        int pageCount = 0;

        try {
            do {
                pageCount++;
                log.debug("Fetching page {} for {}", pageCount, config.getAppName());

                // Step 1: Build URL with pagination
                String url = buildUrl(config, nextPageToken);
                log.debug("Request URL: {}", url);

                // Step 2: Create headers with authentication
                HttpHeaders headers = createHeaders(config, apiToken);
                HttpEntity<String> entity = new HttpEntity<>(headers);

                // Step 3: Make API call
                ResponseEntity<String> response = restTemplate.exchange(
                        url,
                        HttpMethod.valueOf(config.getHttpMethod()),
                        entity,
                        String.class
                );

                // Step 4: Validate response
                if (!response.getStatusCode().is2xxSuccessful()) {
                    throw new IntegrationException(
                            String.format("API call failed with status: %s",
                                    response.getStatusCode())
                    );
                }

                String responseBody = response.getBody();
                if (responseBody == null || responseBody.isEmpty()) {
                    log.warn("Empty response body from {}", config.getAppName());
                    break;
                }

                // Step 5: Parse JSON response
                JsonNode rootNode = objectMapper.readTree(responseBody);
                log.debug("Raw response: {}", rootNode.toPrettyString());

                // Step 6: Extract users from response
                List<FetchedUser> pageUsers = extractUsers(rootNode, config);
                allUsers.addAll(pageUsers);

                log.info("Fetched {} users from page {} of {}",
                        pageUsers.size(), pageCount, config.getAppName());

                // Step 7: Get next page token for pagination
                nextPageToken = extractNextPageToken(rootNode, config);

                // Safety check: prevent infinite loops
                if (pageCount > 100) {
                    log.warn("Reached maximum page limit (100) for {}",
                            config.getAppName());
                    break;
                }

            } while (nextPageToken != null && !nextPageToken.isEmpty());

            log.info("=== Successfully fetched {} total users from {} ===",
                    allUsers.size(), config.getAppName());

        } catch (Exception e) {
            log.error("Error fetching users from {}: {}",
                    config.getAppName(), e.getMessage(), e);
            throw new IntegrationException(
                    "Failed to fetch users from " + config.getAppName() + ": " + e.getMessage(),
                    e
            );
        }

        return allUsers;
    }

    /**
     * Build URL with query parameters and pagination
     */
    private String buildUrl(ApiConfiguration config, String pageToken) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromHttpUrl(config.getBaseUrl() + config.getUsersEndpoint());

        // Add configured query parameters
        if (config.getQueryParameters() != null && !config.getQueryParameters().isEmpty()) {
            config.getQueryParameters().forEach(builder::queryParam);
        }

        // Add pagination parameter if exists
        if (pageToken != null && config.getPaginationParam() != null) {
            builder.queryParam(config.getPaginationParam(), pageToken);
        }

        return builder.toUriString();
    }

    /**
     * Create HTTP headers with authentication
     */
    private HttpHeaders createHeaders(ApiConfiguration config, String apiToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        // Add authentication based on config
        switch (config.getAuthType().toUpperCase()) {
            case "BEARER":
                headers.setBearerAuth(apiToken);
                break;
            case "API_KEY":
                String headerName = config.getAuthHeaderName() != null
                        ? config.getAuthHeaderName()
                        : "X-API-Key";
                headers.set(headerName, apiToken);
                break;
            case "BASIC":
                // For basic auth, apiToken should be base64 encoded
                headers.set("Authorization", "Basic " + apiToken);
                break;
            default:
                log.warn("Unknown auth type: {}", config.getAuthType());
        }

        return headers;
    }

    /**
     * Extract users from JSON response using configured path
     */
    private List<FetchedUser> extractUsers(JsonNode rootNode, ApiConfiguration config)
            throws Exception {
        List<FetchedUser> users = new ArrayList<>();

        // Navigate to collection path
        JsonNode usersNode = navigateToNode(rootNode, config.getResponseCollectionPath());

        // Handle single object vs array
        if (usersNode == null) {
            log.warn("No users node found at path: {}",
                    config.getResponseCollectionPath());
            return users;
        }

        if (usersNode.isArray()) {
            // Multiple users
            for (JsonNode userNode : usersNode) {
                FetchedUser user = mapUser(userNode, config);
                users.add(user);
            }
        } else if (usersNode.isObject()) {
            // Single user (e.g., Calendly /users/me returns single object)
            FetchedUser user = mapUser(usersNode, config);
            users.add(user);
        }

        return users;
    }

    /**
     * Map JSON node to FetchedUser using configured field mappings
     */
    private FetchedUser mapUser(JsonNode userNode, ApiConfiguration config)
            throws Exception {
        FetchedUser user = new FetchedUser();
        user.setAppName(config.getAppName());

        // Store complete raw JSON
        user.setRawData(objectMapper.writeValueAsString(userNode));

        // Map fields using configuration
        Map<String, String> mappings = config.getFieldMappings();

        if (mappings != null && !mappings.isEmpty()) {
            for (Map.Entry<String, String> entry : mappings.entrySet()) {
                String sourcePath = entry.getKey();
                String targetField = entry.getValue();

                JsonNode valueNode = navigateToNode(userNode, sourcePath);
                String value = (valueNode != null && !valueNode.isNull())
                        ? valueNode.asText()
                        : null;

                // Map to appropriate field
                setUserField(user, targetField, value);
            }
        }

        return user;
    }

    /**
     * Set field value on FetchedUser object
     */
    private void setUserField(FetchedUser user, String fieldName, String value) {
        switch (fieldName.toLowerCase()) {
            case "externalid":
                user.setExternalId(value);
                break;
            case "name":
                user.setName(value);
                break;
            case "email":
                user.setEmail(value);
                break;
            case "timezone":
                user.setTimezone(value);
                break;
            case "avatarurl":
                user.setAvatarUrl(value);
                break;
            default:
                log.debug("Unknown field mapping: {}", fieldName);
        }
    }

    /**
     * Extract next page token from response
     */
    private String extractNextPageToken(JsonNode rootNode, ApiConfiguration config) {
        if (config.getNextPagePath() == null || config.getNextPagePath().isEmpty()) {
            return null;
        }

        JsonNode nextTokenNode = navigateToNode(rootNode, config.getNextPagePath());

        if (nextTokenNode == null || nextTokenNode.isNull()) {
            return null;
        }

        return nextTokenNode.asText();
    }

    /**
     * Navigate to nested node using dot notation
     * Example: "pagination.next_page" navigates from root to root.pagination.next_page
     */
    private JsonNode navigateToNode(JsonNode root, String path) {
        if (path == null || path.isEmpty() || path.equals("root")) {
            return root;
        }

        JsonNode current = root;
        String[] parts = path.split("\\.");

        for (String part : parts) {
            if (current == null) {
                return null;
            }
            current = current.get(part);
        }

        return current;
    }
}
