package com.investiq.scoring.repository;

import com.investiq.scoring.entity.PortfolioTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * PortfolioTransactionRepository
 * Data access layer for portfolio transactions.
 */
@Repository
public interface PortfolioTransactionRepository extends JpaRepository<PortfolioTransaction, Long> {

    /**
     * Get all transactions for a portfolio, ordered by date descending
     */
    List<PortfolioTransaction> findByPortfolioIdOrderByTransactionDateDesc(Long portfolioId);

    /**
     * Get all transactions for a specific symbol in a portfolio
     */
    List<PortfolioTransaction> findByPortfolioIdAndSymbolOrderByTransactionDateDesc(Long portfolioId, String symbol);

    /**
     * Get transactions within a date range
     */
    List<PortfolioTransaction> findByPortfolioIdAndTransactionDateBetween(
            Long portfolioId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Get all buy transactions for a portfolio
     */
    List<PortfolioTransaction> findByPortfolioIdAndTransactionType(Long portfolioId, String transactionType);
}
