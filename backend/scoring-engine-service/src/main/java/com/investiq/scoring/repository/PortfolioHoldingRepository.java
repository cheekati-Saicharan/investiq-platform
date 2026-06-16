package com.investiq.scoring.repository;

import com.investiq.scoring.entity.PortfolioHolding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * PortfolioHoldingRepository
 * Data access layer for portfolio holdings.
 */
@Repository
public interface PortfolioHoldingRepository extends JpaRepository<PortfolioHolding, Long> {

    /**
     * Get all holdings in a portfolio
     */
    List<PortfolioHolding> findByPortfolioId(Long portfolioId);

    /**
     * Get specific holding by portfolio and symbol
     */
    Optional<PortfolioHolding> findByPortfolioIdAndSymbol(Long portfolioId, String symbol);

    /**
     * Check if holding exists
     */
    boolean existsByPortfolioIdAndSymbol(Long portfolioId, String symbol);
}
