package com.cloudeagle.integration.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "api_configurations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String appName;

    @Column(nullable = false)
    private String baseUrl;

    @Column(nullable = false)
    private String authType;

    @Column(name = "auth_header_name")
    private String authHeaderName;

    @Column(name = "users_endpoint", nullable = false)
    private String usersEndpoint;

    @Column(name = "http_method", nullable = false)
    private String httpMethod = "GET";

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "field_mappings",
            joinColumns = @JoinColumn(name = "config_id")
    )
    @MapKeyColumn(name = "source_field")
    @Column(name = "target_field")
    private Map<String, String> fieldMappings = new HashMap<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "query_parameters",
            joinColumns = @JoinColumn(name = "config_id")
    )
    @MapKeyColumn(name = "param_key")
    @Column(name = "param_value")
    private Map<String, String> queryParameters = new HashMap<>();

    @Column(name = "pagination_type")
    private String paginationType;

    @Column(name = "pagination_param")
    private String paginationParam;

    @Column(name = "response_collection_path")
    private String responseCollectionPath;

    @Column(name = "next_page_path")
    private String nextPagePath;

    private Boolean active = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
