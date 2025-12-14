package com.cloudeagle.integration.repository;

import com.cloudeagle.integration.entity.FetchedUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FetchedUserRepository extends JpaRepository<FetchedUser, Long> {

    /**
     * Find all users for a specific app
     */
    List<FetchedUser> findByAppName(String appName);

    /**
     * Find user by app name and external ID
     */
    Optional<FetchedUser> findByAppNameAndExternalId(String appName, String externalId);

    /**
     * Delete all users for a specific app
     */
    @Modifying
    @Query("DELETE FROM FetchedUser f WHERE f.appName = :appName")
    void deleteByAppName(@Param("appName") String appName);

    /**
     * Count users for a specific app
     */
    long countByAppName(String appName);

    /**
     * Find users by email
     */
    List<FetchedUser> findByEmail(String email);
}