package com.investiq.scoring.repository;

import com.investiq.scoring.entity.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * PortfolioRepository
 * Data access layer for portfolios.
 */
@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {

    /**
     * Get all portfolios for a user
     */
    List<Portfolio> findByUserId(String userId);

    /**
     * Get a specific portfolio by user and name
     */
    Optional<Portfolio> findByUserIdAndName(String userId, String name);

    /**
     * Check if portfolio exists for user
     */
    boolean existsByUserIdAndName(String userId, String name);
}
