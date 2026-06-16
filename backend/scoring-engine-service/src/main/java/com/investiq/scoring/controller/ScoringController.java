package com.investiq.scoring.controller;

import com.investiq.scoring.dto.RankedScoresResponseDTO;
import com.investiq.scoring.dto.StockScoreResponseDTO;
import com.investiq.scoring.dto.ScoreHistoryDTO;
import com.investiq.scoring.service.ScoringService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/scores")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001", "*"})
public class ScoringController {

    private static final Logger logger = LoggerFactory.getLogger(ScoringController.class);
    private final ScoringService scoringService;

    public ScoringController(ScoringService scoringService) {
        this.scoringService = scoringService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("service", "scoring-engine-service");
        return ResponseEntity.ok(response);
    }

    /**
     * Score a specific stock
     * POST /api/scores/{symbol}
     */
    @PostMapping("/{symbol}")
    public ResponseEntity<StockScoreResponseDTO> scoreStock(@PathVariable String symbol) {
        logger.info("Scoring stock: {}", symbol);
        try {
            StockScoreResponseDTO score = scoringService.scoreStock(symbol);
            return ResponseEntity.ok(score);
        } catch (Exception e) {
            logger.error("Error scoring stock: {}", symbol, e);
            throw new RuntimeException("Failed to score stock: " + symbol);
        }
    }

    /**
     * Get score for a stock
     * GET /api/scores/{symbol}
     */
    @GetMapping("/{symbol}")
    public ResponseEntity<StockScoreResponseDTO> getScore(@PathVariable String symbol) {
        logger.info("Getting score for stock: {}", symbol);
        try {
            StockScoreResponseDTO score = scoringService.getScore(symbol);
            return ResponseEntity.ok(score);
        } catch (Exception e) {
            logger.error("Error getting score for stock: {}", symbol, e);
            throw new RuntimeException("Score not found for symbol: " + symbol);
        }
    }

    /**
     * Get top 10 scored stocks
     * GET /api/scores/top
     */
    @GetMapping("/top")
    public ResponseEntity<List<StockScoreResponseDTO>> getTopScores() {
        logger.info("Fetching top 10 scored stocks");
        try {
            List<StockScoreResponseDTO> topScores = scoringService.getTopScores();
            return ResponseEntity.ok(topScores);
        } catch (Exception e) {
            logger.error("Error fetching top scores", e);
            throw new RuntimeException("Failed to fetch top scores");
        }
    }

    /**
     * Get all scores ranked
     * GET /api/scores/ranked
     */
    @GetMapping("/ranked")
    public ResponseEntity<RankedScoresResponseDTO> getRankedScores() {
        logger.info("Fetching ranked scores");
        try {
            List<StockScoreResponseDTO> buyCandidates = scoringService.getRankedBySignal("BUY");
            List<StockScoreResponseDTO> holdCandidates = scoringService.getRankedBySignal("HOLD");
            List<StockScoreResponseDTO> sellCandidates = scoringService.getRankedBySignal("SELL");

            RankedScoresResponseDTO response = new RankedScoresResponseDTO(
                    buyCandidates,
                    holdCandidates,
                    sellCandidates
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error fetching ranked scores", e);
            throw new RuntimeException("Failed to fetch ranked scores");
        }
    }

    /**
     * Manually trigger scoring for all stocks
     * POST /api/scores/trigger-all
     */
    @PostMapping("/trigger-all")
    public ResponseEntity<Map<String, String>> triggerAllScoring() {
        logger.info("Manually triggering all stock scoring");
        try {
            scoringService.scoreAllStocks();
            Map<String, String> response = new HashMap<>();
            response.put("status", "Scoring triggered");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error triggering scoring", e);
            throw new RuntimeException("Failed to trigger scoring");
        }
    }

    /**
     * Get historical scores for a stock (last 30 days)
     * GET /api/scores/history/{symbol}
     */
    @GetMapping({"/history/{symbol}", "/{symbol}/history"})
    public ResponseEntity<List<ScoreHistoryDTO>> getScoreHistory(@PathVariable String symbol) {
        logger.info("Fetching score history for stock: {}", symbol);
        try {
            List<ScoreHistoryDTO> history = scoringService.getScoreHistory(symbol);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            logger.error("Error fetching score history for stock: {}", symbol, e);
            throw new RuntimeException("Failed to fetch score history for: " + symbol);
        }
    }

    /**
     * Get score trend for charting
     * GET /api/scores/{symbol}/trend?days=30
     */
    @GetMapping("/{symbol}/trend")
    public ResponseEntity<List<ScoreHistoryDTO>> getScoreTrend(
            @PathVariable String symbol,
            @RequestParam(value = "days", defaultValue = "30") int days) {
        logger.info("Fetching score trend for stock: {} (last {} days)", symbol, days);
        try {
            List<ScoreHistoryDTO> trend = scoringService.getScoreTrend(symbol, days);
            return ResponseEntity.ok(trend);
        } catch (Exception e) {
            logger.error("Error fetching score trend for stock: {}", symbol, e);
            throw new RuntimeException("Failed to fetch score trend for: " + symbol);
        }
    }

    /**
     * Get all scores for a specific date
     * GET /api/scores/date/{date}
     */
    @GetMapping("/date/{date}")
    public ResponseEntity<List<ScoreHistoryDTO>> getScoresForDate(@PathVariable String date) {
        logger.info("Fetching scores for date: {}", date);
        try {
            LocalDate parsedDate = LocalDate.parse(date);
            List<ScoreHistoryDTO> scores = scoringService.getScoresForDate(parsedDate);
            return ResponseEntity.ok(scores);
        } catch (Exception e) {
            logger.error("Error fetching scores for date: {}", date, e);
            throw new RuntimeException("Failed to fetch scores for date: " + date);
        }
    }

}
