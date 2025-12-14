package com.cloudeagle.integration.service;

import com.cloudeagle.integration.entity.ApiConfiguration;
import com.cloudeagle.integration.entity.FetchedUser;
import com.cloudeagle.integration.repository.ApiConfigurationRepository;
import com.cloudeagle.integration.repository.FetchedUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class IntegrationService {

    private final ApiConfigurationRepository configRepository;
    private final FetchedUserRepository userRepository;
    private final GenericApiService genericApiService;

    /**
     * Main method: Sync users from external system
     */
    @Transactional
    public List<FetchedUser> syncUsers(String appName, String apiToken) {
        log.info("Starting user sync for app: {}", appName);

        // 1. Get configuration from database
        ApiConfiguration config = configRepository
                .findByAppNameAndActiveTrue(appName)
                .orElseThrow(() -> new IntegrationException(
                        "No active configuration found for app: " + appName
                ));

        log.info("Found configuration for {}: endpoint={}, auth={}",
                appName, config.getUsersEndpoint(), config.getAuthType());

        // 2. Fetch users using generic API service
        List<FetchedUser> users = genericApiService.fetchUsers(config, apiToken);

        // 3. Clear old data for this app
        log.info("Clearing old user data for {}", appName);
        userRepository.deleteByAppName(appName);

        // 4. Save new data
        log.info("Saving {} new users for {}", users.size(), appName);
        userRepository.saveAll(users);

        log.info("User sync completed successfully for {}", appName);
        return users;
    }

    /**
     * Get all synced users for an app
     */
    public List<FetchedUser> getUsers(String appName) {
        return userRepository.findByAppName(appName);
    }

    /**
     * Get user count for an app
     */
    public long getUserCount(String appName) {
        return userRepository.countByAppName(appName);
    }
}