package com.investiq.scoring.calculator;

import com.investiq.scoring.model.TechnicalIndicators;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class TechnicalScoreCalculator {

    /**
     * Convert technical indicators into a 0-100 score
     * Weights:
     * - RSI: 30%
     * - MACD: 25%
     * - Moving Averages: 25%
     * - Volume: 15%
     * - Volatility: 5%
     */
    public BigDecimal calculateTechnicalScore(TechnicalIndicators indicators) {
        if (indicators == null) {
            return BigDecimal.valueOf(50); // Neutral
        }

        BigDecimal rsiScore = calculateRSIScore(indicators.getRsi()).multiply(BigDecimal.valueOf(0.30));
        BigDecimal macdScore = calculateMACDScore(indicators).multiply(BigDecimal.valueOf(0.25));
        BigDecimal maScore = calculateMovingAverageScore(indicators).multiply(BigDecimal.valueOf(0.25));
        BigDecimal volumeScore = calculateVolumeScore(indicators).multiply(BigDecimal.valueOf(0.15));
        BigDecimal volatilityScore = calculateVolatilityScore(indicators.getVolatility()).multiply(BigDecimal.valueOf(0.05));

        BigDecimal totalScore = rsiScore
                .add(macdScore)
                .add(maScore)
                .add(volumeScore)
                .add(volatilityScore);

        return totalScore.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * RSI Score (0-100)
     * - RSI < 30: Oversold (bullish) → High score
     * - RSI > 70: Overbought (bearish) → Low score
     * - RSI 30-70: Neutral
     */
    private BigDecimal calculateRSIScore(BigDecimal rsi) {
        if (rsi == null) return BigDecimal.valueOf(50);

        double rsiValue = rsi.doubleValue();

        if (rsiValue < 30) {
            // Oversold - Strong Buy Signal
            return BigDecimal.valueOf(50 + (30 - rsiValue) * 0.67); // Maps 0-30 to 50-100
        } else if (rsiValue > 70) {
            // Overbought - Sell Signal
            return BigDecimal.valueOf(50 - (rsiValue - 70) * 0.67); // Maps 70-100 to 50-0
        } else {
            // Neutral zone - Map 30-70 to 40-60
            return BigDecimal.valueOf(40 + (rsiValue - 30) * 0.33);
        }
    }

    /**
     * MACD Score (0-100)
     * - Positive MACD & MACD > Signal: Bullish
     * - Negative MACD & MACD < Signal: Bearish
     */
    private BigDecimal calculateMACDScore(TechnicalIndicators indicators) {
        BigDecimal macd = indicators.getMacd();
        BigDecimal signal = indicators.getMacdSignal();
        BigDecimal histogram = indicators.getMacdHistogram();

        if (macd == null || signal == null) return BigDecimal.valueOf(50);

        double macdVal = macd.doubleValue();
        double signalVal = signal.doubleValue();
        double histogramVal = histogram != null ? histogram.doubleValue() : 0;

        // MACD above signal line = bullish
        double macdStrength = macdVal - signalVal;
        
        // Base score from histogram
        double baseScore = 50;
        if (histogramVal > 0) {
            baseScore = 50 + Math.min(Math.abs(histogramVal) * 10, 50); // 50-100
        } else {
            baseScore = 50 - Math.min(Math.abs(histogramVal) * 10, 50); // 0-50
        }

        return BigDecimal.valueOf(baseScore).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Moving Average Score (0-100)
     * - Price above EMA12 > EMA26 > SMA50 > SMA200: Bullish
     * - Price below EMA12 < EMA26 < SMA50 < SMA200: Bearish
     */
    private BigDecimal calculateMovingAverageScore(TechnicalIndicators indicators) {
        BigDecimal ema12 = indicators.getEma12();
        BigDecimal ema26 = indicators.getEma26();
        BigDecimal sma50 = indicators.getSma50();
        BigDecimal sma200 = indicators.getSma200();

        if (ema12 == null || ema26 == null) return BigDecimal.valueOf(50);

        double score = 50;
        
        // Check alignment of moving averages
        int bullishSignals = 0;
        int totalSignals = 0;

        if (ema12.compareTo(ema26) > 0) bullishSignals++;
        totalSignals++;

        if (ema26.compareTo(sma50 != null ? sma50 : ema26) > 0) bullishSignals++;
        totalSignals++;

        if (sma50 != null && sma200 != null && sma50.compareTo(sma200) > 0) bullishSignals++;
        totalSignals++;

        // Calculate score based on alignment
        score = 50 + (bullishSignals - (totalSignals - bullishSignals)) * 16.67;

        return BigDecimal.valueOf(Math.max(0, Math.min(100, score))).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Volume Score (0-100)
     * - High volume with price rise: Bullish
     * - High volume with price fall: Bearish
     * - Low volume: Neutral
     */
    private BigDecimal calculateVolumeScore(TechnicalIndicators indicators) {
        Double volumeRatio = indicators.getVolumeRatio();
        BigDecimal priceChange = indicators.getPriceChange();

        if (volumeRatio == null || priceChange == null) return BigDecimal.valueOf(50);

        double ratio = volumeRatio;
        double change = priceChange.doubleValue();

        // Volume ratio > 1.0 means above average
        // Volume ratio < 1.0 means below average
        
        double volumeStrength = Math.min(ratio / 2.0, 1.0); // Normalize 0-2 to 0-1

        // Combine volume with price direction
        double score = 50;
        if (change >= 0) {
            // Price going up - higher score with high volume
            score = 50 + (volumeStrength * 50);
        } else {
            // Price going down - lower score with high volume
            score = 50 - (volumeStrength * 50);
        }

        return BigDecimal.valueOf(Math.max(0, Math.min(100, score))).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Volatility Score (0-100)
     * - Very high volatility (>5%): Risky - Lower score
     * - Moderate volatility (1-3%): Normal - Neutral
     * - Low volatility (<1%): Stable - Slight positive
     */
    private BigDecimal calculateVolatilityScore(BigDecimal volatility) {
        if (volatility == null) return BigDecimal.valueOf(50);

        double vol = volatility.doubleValue();

        double score = 50;
        if (vol > 5) {
            // Very high volatility - risky
            score = 50 - Math.min((vol - 5) * 5, 30);
        } else if (vol < 1) {
            // Low volatility - stable
            score = 50 + (1 - vol) * 10;
        }

        return BigDecimal.valueOf(Math.max(0, Math.min(100, score))).setScale(2, RoundingMode.HALF_UP);
    }

}
