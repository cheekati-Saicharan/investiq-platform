package com.investiq.scoring.service;

import com.investiq.scoring.calculator.*;
import com.investiq.scoring.client.MarketDataServiceClient;
import com.investiq.scoring.dto.StockDataFromMarketServiceDTO;
import com.investiq.scoring.dto.StockScoreResponseDTO;
import com.investiq.scoring.dto.ScoreHistoryDTO;
import com.investiq.scoring.dto.ScoreUpdateMessageDTO;
import com.investiq.scoring.entity.StockScore;
import com.investiq.scoring.entity.ScoreHistory;
import com.investiq.scoring.model.FundamentalMetrics;
import com.investiq.scoring.model.TechnicalIndicators;
import com.investiq.scoring.repository.StockScoreRepository;
import com.investiq.scoring.repository.ScoreHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ScoringService {

    private static final Logger logger = LoggerFactory.getLogger(ScoringService.class);

    private final StockScoreRepository stockScoreRepository;
    private final ScoreHistoryRepository scoreHistoryRepository;
    private final ScoreStreamService scoreStreamService;
    private final MarketDataServiceClient marketDataClient;
    private final TechnicalIndicatorCalculator technicalCalculator;
    private final TechnicalScoreCalculator technicalScorer;
    private final FundamentalScoreCalculator fundamentalScorer;
    private final CompositeScoreCalculator compositeScorer;

    public ScoringService(StockScoreRepository stockScoreRepository,
                         ScoreHistoryRepository scoreHistoryRepository,
                         ScoreStreamService scoreStreamService,
                         MarketDataServiceClient marketDataClient,
                         TechnicalIndicatorCalculator technicalCalculator,
                         TechnicalScoreCalculator technicalScorer,
                         FundamentalScoreCalculator fundamentalScorer,
                         CompositeScoreCalculator compositeScorer) {
        this.stockScoreRepository = stockScoreRepository;
        this.scoreHistoryRepository = scoreHistoryRepository;
        this.scoreStreamService = scoreStreamService;
        this.marketDataClient = marketDataClient;
        this.technicalCalculator = technicalCalculator;
        this.technicalScorer = technicalScorer;
        this.fundamentalScorer = fundamentalScorer;
        this.compositeScorer = compositeScorer;
    }

    /**
     * Score all stocks - runs every 30 minutes
     */
    @Scheduled(fixedRate = 1800000) // 30 minutes
    public void scoreAllStocks() {
        logger.info("Starting comprehensive stock scoring");
        
        try {
            List<StockDataFromMarketServiceDTO> allStocks = marketDataClient.getAllStocks();
            
            for (StockDataFromMarketServiceDTO stock : allStocks) {
                try {
                    scoreStock(stock.getSymbol());
                } catch (Exception e) {
                    logger.error("Error scoring stock: {}", stock.getSymbol(), e);
                }
            }
            
            logger.info("Stock scoring completed for {} stocks", allStocks.size());
        } catch (Exception e) {
            logger.error("Error in scoreAllStocks", e);
        }
    }

    /**
     * Score a single stock
     */
    public StockScoreResponseDTO scoreStock(String symbol) {
        logger.info("Scoring stock: {}", symbol);

        // Fetch stock data from market service
        StockDataFromMarketServiceDTO stockData = marketDataClient.getStockData(symbol);

        // Calculate technical indicators (using mock data for now)
        TechnicalIndicators technicalIndicators = generateMockTechnicalIndicators(stockData);

        // Calculate fundamental metrics (using mock data for now)
        FundamentalMetrics fundamentalMetrics = generateMockFundamentalMetrics(stockData);

        // Generate scores
        BigDecimal technicalScore = technicalScorer.calculateTechnicalScore(technicalIndicators);
        BigDecimal fundamentalScore = fundamentalScorer.calculateFundamentalScore(fundamentalMetrics);

        // Composite score
        CompositeScoreCalculator.CompositeScoreResult composite = compositeScorer
                .calculateCompositeScore(technicalScore, fundamentalScore);

        // Save current score to database
        StockScore scoreEntity = stockScoreRepository
                .findTopBySymbolOrderByUpdatedAtDesc(stockData.getSymbol())
                .orElseGet(StockScore::new);

        scoreEntity.setSymbol(stockData.getSymbol());
        scoreEntity.setName(stockData.getName());
        scoreEntity.setTechnicalScore(technicalScore);
        scoreEntity.setFundamentalScore(fundamentalScore);
        scoreEntity.setFinalScore(BigDecimal.valueOf(composite.getFinalScore()));
        scoreEntity.setSignal(composite.getSignal());
        scoreEntity.setConfidence(BigDecimal.valueOf(composite.getConfidence()));
        scoreEntity.setRiskLevel(composite.getRiskLevel());
        scoreEntity.setCurrentPrice(BigDecimal.valueOf(stockData.getCurrentPrice()));

        StockScore savedScore = stockScoreRepository.save(scoreEntity);
        saveScoreHistory(savedScore);

        logger.info("Scored stock {}: finalScore={}, signal={}", 
                symbol, composite.getFinalScore(), composite.getSignal());

        // Publish real-time update via WebSocket
        try {
            ScoreUpdateMessageDTO updateMessage = new ScoreUpdateMessageDTO(
                    symbol,
                    composite.getFinalScore(),
                    composite.getSignal(),
                    stockData.getChangePercent() != null ? stockData.getChangePercent() : 0.0,
                    technicalScore.doubleValue(),
                    fundamentalScore.doubleValue(),
                    composite.getConfidence(),
                    composite.getRiskLevel(),
                    stockData.getCurrentPrice()
            );

            scoreStreamService.publishScoreUpdate(symbol, updateMessage);
            scoreStreamService.publishScoreUpdateToAll(updateMessage);
        } catch (Exception e) {
            logger.warn("Failed to publish WebSocket update for {}: {}", symbol, e.getMessage());
        }

        // Convert to DTO
        return convertToDTO(savedScore);
    }

    /**
     * Get score for a specific stock
     */
    public StockScoreResponseDTO getScore(String symbol) {
        StockScore score = stockScoreRepository.findTopBySymbolOrderByUpdatedAtDesc(symbol)
                .orElseGet(() -> {
                    scoreStock(symbol);
                    return stockScoreRepository.findTopBySymbolOrderByUpdatedAtDesc(symbol)
                            .orElseThrow(() -> new RuntimeException("Score not found for symbol: " + symbol));
                });

        return convertToDTO(score);
    }

    /**
     * Get top scored stocks
     */
    public List<StockScoreResponseDTO> getTopScores() {
        List<StockScore> topScores = stockScoreRepository.findTop10ByOrderByFinalScoreDesc();
        if (topScores.isEmpty()) {
            scoreAllStocks();
            topScores = stockScoreRepository.findTop10ByOrderByFinalScoreDesc();
        }
        return topScores.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /**
     * Get ranked scores by signal
     */
    @Transactional(readOnly = true)
    public List<StockScoreResponseDTO> getRankedBySignal(String signal) {
        List<StockScore> scores = stockScoreRepository.findBySignal(signal);
        return scores.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /**
     * Get all scores ranked by final score
     */
    @Transactional(readOnly = true)
    public List<StockScoreResponseDTO> getAllRanked() {
        List<StockScore> scores = stockScoreRepository.findAllRanked();
        return scores.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /**
     * Generate mock technical indicators (replace with real calculation when price history available)
     */
    private TechnicalIndicators generateMockTechnicalIndicators(StockDataFromMarketServiceDTO stockData) {
        TechnicalIndicators indicators = new TechnicalIndicators();

        // Use price change to estimate RSI
        double change = stockData.getChangePercent() != null ? stockData.getChangePercent() : 0;
        indicators.setRsi(BigDecimal.valueOf(50 + change * 2));
        indicators.setRsiSignal(BigDecimal.valueOf(change > 0 ? 0.5 : -0.5));

        // MACD based on volume ratio
        double volumeRatio = stockData.getVolume() != null ? stockData.getVolume() / 1000000.0 : 1.0;
        indicators.setMacd(BigDecimal.valueOf(change * 0.1));
        indicators.setMacdSignal(BigDecimal.valueOf(change * 0.05));
        indicators.setMacdHistogram(BigDecimal.valueOf(change * 0.05));

        // Moving averages (mock)
        indicators.setEma12(BigDecimal.valueOf(stockData.getCurrentPrice() * 0.98));
        indicators.setEma26(BigDecimal.valueOf(stockData.getCurrentPrice() * 0.96));
        indicators.setSma50(BigDecimal.valueOf(stockData.getCurrentPrice() * 0.94));
        indicators.setSma200(BigDecimal.valueOf(stockData.getCurrentPrice() * 0.90));

        // Volume metrics
        indicators.setVolumeAverage(2000000L);
        indicators.setVolumeRatio(volumeRatio);
        indicators.setPriceChange(BigDecimal.valueOf(change));
        indicators.setVolatility(BigDecimal.valueOf(Math.abs(change)));

        return indicators;
    }

    /**
     * Generate mock fundamental metrics (replace with real data when available)
     */
    private FundamentalMetrics generateMockFundamentalMetrics(StockDataFromMarketServiceDTO stockData) {
        FundamentalMetrics metrics = new FundamentalMetrics();

        // Use P/E if available, otherwise mock it
        if (stockData.getPe() != null) {
            metrics.setPeRatio(BigDecimal.valueOf(stockData.getPe()));
        } else {
            metrics.setPeRatio(BigDecimal.valueOf(18.5));
        }

        // PEG Ratio (mock)
        metrics.setPegRatio(BigDecimal.valueOf(1.2));

        // ROE (mock - positive)
        metrics.setRoe(BigDecimal.valueOf(18.5));

        // Debt-to-Equity (mock - healthy)
        metrics.setDebtToEquity(BigDecimal.valueOf(0.45));

        // Revenue Growth (mock - positive)
        metrics.setRevenueGrowth(BigDecimal.valueOf(12.0));

        // Profit Margin (mock)
        metrics.setProfitMargin(BigDecimal.valueOf(16.0));

        // Current Ratio (mock - healthy)
        metrics.setCurrentRatio(BigDecimal.valueOf(1.8));

        // Book Value (mock)
        metrics.setBookValue(BigDecimal.valueOf(stockData.getCurrentPrice() * 0.8));

        return metrics;
    }

    /**
     * Convert StockScore entity to DTO
     */
    private StockScoreResponseDTO convertToDTO(StockScore score) {
        return new StockScoreResponseDTO(
                score.getSymbol(),
                score.getName(),
                score.getFinalScore().doubleValue(),
                score.getSignal(),
                score.getConfidence().doubleValue(),
                score.getRiskLevel(),
                score.getTechnicalScore().doubleValue(),
                score.getFundamentalScore().doubleValue(),
                score.getCurrentPrice().doubleValue()
        );
    }

    /**
     * Daily market close snapshot: Save current scores to history
     * Runs at 15:30 IST (after market close)
     */
    @Scheduled(cron = "0 30 15 * * MON-FRI") // 3:30 PM IST, Mon-Fri (market close)
    public void captureEndOfDayScores() {
        logger.info("Capturing end-of-day score snapshots");

        try {
            List<StockScore> allScores = stockScoreRepository.findAllRanked();

            LocalDate today = LocalDate.now();

            for (StockScore score : allScores) {
                saveScoreHistory(score, today);
            }

            logger.info("End-of-day snapshot captured for {} stocks", allScores.size());
        } catch (Exception e) {
            logger.error("Error in captureEndOfDayScores", e);
        }
    }

    /**
     * Get historical scores for a stock (last 30 days)
     */
    public List<ScoreHistoryDTO> getScoreHistory(String symbol) {
        List<ScoreHistory> history = scoreHistoryRepository.findRecentHistory(symbol, 30);
        if (history.isEmpty()) {
            try {
                scoreStock(symbol);
                history = scoreHistoryRepository.findRecentHistory(symbol, 30);
            } catch (Exception e) {
                logger.warn("Unable to generate score history for {}: {}", symbol, e.getMessage());
            }
        }

        return history.stream()
                .map(h -> new ScoreHistoryDTO(
                        h.getSymbol(),
                        h.getDate(),
                        h.getTechnicalScore(),
                        h.getFundamentalScore(),
                        h.getFinalScore(),
                        h.getSignal(),
                        h.getConfidence()
                ))
                .collect(Collectors.toList());
    }

    /**
     * Get historical scores for a specific date
     */
    @Transactional(readOnly = true)
    public List<ScoreHistoryDTO> getScoresForDate(LocalDate date) {
        List<ScoreHistory> history = scoreHistoryRepository.findByDate(date);

        return history.stream()
                .map(h -> new ScoreHistoryDTO(
                        h.getSymbol(),
                        h.getDate(),
                        h.getTechnicalScore(),
                        h.getFundamentalScore(),
                        h.getFinalScore(),
                        h.getSignal(),
                        h.getConfidence()
                ))
                .collect(Collectors.toList());
    }

    /**
     * Get historical score trend for charting
     */
    public List<ScoreHistoryDTO> getScoreTrend(String symbol, int days) {
        List<ScoreHistory> history = scoreHistoryRepository.findRecentHistory(symbol, days);
        if (history.isEmpty()) {
            try {
                scoreStock(symbol);
                history = scoreHistoryRepository.findRecentHistory(symbol, days);
            } catch (Exception e) {
                logger.warn("Unable to generate score trend for {}: {}", symbol, e.getMessage());
            }
        }

        return history.stream()
                .map(h -> new ScoreHistoryDTO(
                        h.getSymbol(),
                        h.getDate(),
                        h.getTechnicalScore(),
                        h.getFundamentalScore(),
                        h.getFinalScore(),
                        h.getSignal(),
                        h.getConfidence()
                ))
                .collect(Collectors.toList());
    }

    private void saveScoreHistory(StockScore score) {
        saveScoreHistory(score, LocalDate.now());
    }

    private void saveScoreHistory(StockScore score, LocalDate date) {
        if (scoreHistoryRepository.existsBySymbolAndDate(score.getSymbol(), date)) {
            return;
        }

        ScoreHistory history = new ScoreHistory(
                score.getSymbol(),
                date,
                score.getTechnicalScore(),
                score.getFundamentalScore(),
                score.getFinalScore(),
                score.getSignal(),
                score.getConfidence()
        );
        scoreHistoryRepository.save(history);
        logger.debug("Saved history for {}: score={}", score.getSymbol(), score.getFinalScore());
    }

}
