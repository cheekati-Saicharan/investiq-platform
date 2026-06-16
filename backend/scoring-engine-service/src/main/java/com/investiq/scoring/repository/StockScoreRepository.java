package com.investiq.scoring.repository;

import com.investiq.scoring.entity.StockScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockScoreRepository extends JpaRepository<StockScore, Long> {

    Optional<StockScore> findTopBySymbolOrderByUpdatedAtDesc(String symbol);

    List<StockScore> findTop10ByOrderByFinalScoreDesc();

    @Query("SELECT s FROM StockScore s WHERE s.signal = :signal ORDER BY s.finalScore DESC")
    List<StockScore> findBySignal(@Param("signal") String signal);

    @Query("SELECT s FROM StockScore s ORDER BY s.finalScore DESC")
    List<StockScore> findAllRanked();

    @Query("SELECT s FROM StockScore s WHERE s.updatedAt = (SELECT MAX(score.updatedAt) FROM StockScore score)")
    List<StockScore> findLatestScores();

}
