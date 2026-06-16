package com.investiq.scoring.repository;

import com.investiq.scoring.entity.ScoreHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * ScoreHistoryRepository
 * Data access layer for historical score snapshots.
 * Supports time-series queries for trending and charting.
 */
@Repository
public interface ScoreHistoryRepository extends JpaRepository<ScoreHistory, Long> {

    /**
     * Get all historical scores for a symbol, ordered by date descending
     */
    List<ScoreHistory> findBySymbolOrderByDateDesc(String symbol);

    /**
     * Get historical scores for a symbol within a date range
     */
    List<ScoreHistory> findBySymbolAndDateBetween(String symbol, LocalDate startDate, LocalDate endDate);

    /**
     * Get the most recent score history for a symbol
     */
    ScoreHistory findFirstBySymbolOrderByDateDesc(String symbol);

    /**
     * Get all symbols that have history on a specific date
     */
    List<ScoreHistory> findByDate(LocalDate date);

    /**
     * Check if history exists for a symbol on a specific date
     */
    boolean existsBySymbolAndDate(String symbol, LocalDate date);

    /**
     * Get scores for multiple symbols on a specific date
     */
    @Query("SELECT sh FROM ScoreHistory sh WHERE sh.symbol IN :symbols AND sh.date = :date ORDER BY sh.finalScore DESC")
    List<ScoreHistory> findBySymbolsAndDate(@Param("symbols") List<String> symbols, @Param("date") LocalDate date);

    /**
     * Get last N days of history for a symbol (for charting)
     */
    @Query(value = "SELECT * FROM stock_score_history WHERE symbol = :symbol ORDER BY date DESC LIMIT :days", nativeQuery = true)
    List<ScoreHistory> findRecentHistory(@Param("symbol") String symbol, @Param("days") int days);
}
