package com.cloudeagle.integration.repository;

import com.cloudeagle.integration.entity.ApiConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApiConfigurationRepository extends JpaRepository<ApiConfiguration, Long> {

    /**
     * Find active configuration by app name
     */
    Optional<ApiConfiguration> findByAppNameAndActiveTrue(String appName);

    /**
     * Find configuration by app name (active or inactive)
     */
    Optional<ApiConfiguration> findByAppName(String appName);

    /**
     * Find all active configurations
     */
    List<ApiConfiguration> findAllByActiveTrue();

    /**
     * Check if configuration exists for app
     */
    boolean existsByAppName(String appName);
}
