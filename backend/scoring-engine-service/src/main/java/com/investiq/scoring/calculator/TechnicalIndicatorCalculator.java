package com.investiq.scoring.calculator;

import com.investiq.scoring.model.TechnicalIndicators;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
public class TechnicalIndicatorCalculator {

    /**
     * Calculate all technical indicators from price history
     */
    public TechnicalIndicators calculate(List<Double> closePrices, List<Long> volumes) {
        if (closePrices == null || closePrices.isEmpty()) {
            return new TechnicalIndicators();
        }

        TechnicalIndicators indicators = new TechnicalIndicators();

        // Basic calculations
        indicators.setRsi(calculateRSI(closePrices));
        indicators.setMacd(calculateMACD(closePrices));
        indicators.setMacdSignal(calculateMACDSignal(closePrices));
        indicators.setMacdHistogram(calculateMACDHistogram(closePrices));
        
        indicators.setEma12(calculateEMA(closePrices, 12));
        indicators.setEma26(calculateEMA(closePrices, 26));
        indicators.setSma50(calculateSMA(closePrices, 50));
        indicators.setSma200(calculateSMA(closePrices, 200));

        if (volumes != null && !volumes.isEmpty()) {
            indicators.setVolumeAverage(calculateAverageVolume(volumes));
            indicators.setVolumeRatio(calculateVolumeRatio(volumes));
        }

        if (closePrices.size() > 1) {
            double currentPrice = closePrices.get(0);
            double previousPrice = closePrices.get(closePrices.size() - 1);
            indicators.setPriceChange(BigDecimal.valueOf((currentPrice - previousPrice) / previousPrice * 100));
            indicators.setVolatility(calculateVolatility(closePrices));
        }

        return indicators;
    }

    /**
     * RSI (Relative Strength Index) - 14 period standard
     * Formula: RSI = 100 - (100 / (1 + RS))
     * RS = Average Gain / Average Loss
     */
    private BigDecimal calculateRSI(List<Double> prices) {
        if (prices.size() < 15) return BigDecimal.valueOf(50); // Neutral if not enough data

        double[] gains = new double[prices.size() - 1];
        double[] losses = new double[prices.size() - 1];

        for (int i = 0; i < prices.size() - 1; i++) {
            double change = prices.get(i) - prices.get(i + 1);
            gains[i] = change > 0 ? change : 0;
            losses[i] = change < 0 ? -change : 0;
        }

        double avgGain = calculateAverage(gains, 14);
        double avgLoss = calculateAverage(losses, 14);

        if (avgLoss == 0) {
            return BigDecimal.valueOf(avgGain > 0 ? 100 : 50);
        }

        double rs = avgGain / avgLoss;
        double rsi = 100 - (100 / (1 + rs));

        return BigDecimal.valueOf(rsi).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * MACD (Moving Average Convergence Divergence)
     * MACD = 12-EMA - 26-EMA
     */
    private BigDecimal calculateMACD(List<Double> prices) {
        BigDecimal ema12 = calculateEMA(prices, 12);
        BigDecimal ema26 = calculateEMA(prices, 26);

        if (ema12 == null || ema26 == null) return BigDecimal.ZERO;

        return ema12.subtract(ema26).setScale(4, RoundingMode.HALF_UP);
    }

    /**
     * MACD Signal Line - 9-period EMA of MACD
     */
    private BigDecimal calculateMACDSignal(List<Double> prices) {
        if (prices.size() < 35) return BigDecimal.ZERO;

        List<Double> macdValues = new java.util.ArrayList<>();
        for (int i = 0; i <= prices.size() - 26; i++) {
            List<Double> subset = prices.subList(i, i + 26);
            BigDecimal macd = calculateMACD(subset);
            macdValues.add(macd.doubleValue());
        }

        return calculateEMA(macdValues, 9);
    }

    /**
     * MACD Histogram = MACD - Signal Line
     */
    private BigDecimal calculateMACDHistogram(List<Double> prices) {
        BigDecimal macd = calculateMACD(prices);
        BigDecimal signal = calculateMACDSignal(prices);

        if (macd == null || signal == null) return BigDecimal.ZERO;

        return macd.subtract(signal).setScale(4, RoundingMode.HALF_UP);
    }

    /**
     * EMA (Exponential Moving Average)
     * Smoothing Factor = 2 / (N + 1)
     */
    private BigDecimal calculateEMA(List<Double> prices, int period) {
        if (prices.size() < period) return null;

        double sma = calculateAverage(prices.subList(0, period).stream().mapToDouble(Double::doubleValue).toArray(), period);
        double ema = sma;

        double multiplier = 2.0 / (period + 1);

        for (int i = period; i < prices.size(); i++) {
            ema = (prices.get(i) * multiplier) + (ema * (1 - multiplier));
        }

        return BigDecimal.valueOf(ema).setScale(4, RoundingMode.HALF_UP);
    }

    /**
     * SMA (Simple Moving Average)
     */
    private BigDecimal calculateSMA(List<Double> prices, int period) {
        if (prices.size() < period) return null;

        double sum = prices.subList(0, period).stream().mapToDouble(Double::doubleValue).sum();
        double sma = sum / period;

        return BigDecimal.valueOf(sma).setScale(4, RoundingMode.HALF_UP);
    }

    /**
     * Calculate average of array
     */
    private double calculateAverage(double[] values, int period) {
        int count = Math.min(values.length, period);
        double sum = 0;
        for (int i = 0; i < count; i++) {
            sum += values[i];
        }
        return sum / count;
    }

    /**
     * Calculate average volume
     */
    private Long calculateAverageVolume(List<Long> volumes) {
        if (volumes.isEmpty()) return 0L;
        long sum = volumes.stream().mapToLong(Long::longValue).sum();
        return sum / volumes.size();
    }

    /**
     * Volume Ratio = Current Volume / Average Volume
     */
    private Double calculateVolumeRatio(List<Long> volumes) {
        if (volumes.isEmpty() || volumes.get(0) == 0) return 1.0;
        
        long currentVolume = volumes.get(0);
        long avgVolume = calculateAverageVolume(volumes);
        
        if (avgVolume == 0) return 1.0;
        
        return (double) currentVolume / avgVolume;
    }

    /**
     * Calculate volatility (standard deviation of returns)
     */
    private BigDecimal calculateVolatility(List<Double> prices) {
        if (prices.size() < 2) return BigDecimal.ZERO;

        List<Double> returns = new java.util.ArrayList<>();
        for (int i = 0; i < prices.size() - 1; i++) {
            double ret = (prices.get(i) - prices.get(i + 1)) / prices.get(i + 1);
            returns.add(ret);
        }

        double mean = returns.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double variance = returns.stream()
                .mapToDouble(r -> Math.pow(r - mean, 2))
                .average().orElse(0);
        double stdDev = Math.sqrt(variance);

        return BigDecimal.valueOf(stdDev * 100).setScale(2, RoundingMode.HALF_UP);
    }

}
