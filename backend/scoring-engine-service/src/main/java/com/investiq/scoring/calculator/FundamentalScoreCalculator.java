package com.investiq.scoring.calculator;

import com.investiq.scoring.model.FundamentalMetrics;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class FundamentalScoreCalculator {

    /**
     * Convert fundamental metrics into a 0-100 score
     * Weights:
     * - P/E Ratio: 25%
     * - ROE: 25%
     * - Debt-to-Equity: 20%
     * - Growth: 20%
     * - Profitability: 10%
     */
    public BigDecimal calculateFundamentalScore(FundamentalMetrics metrics) {
        if (metrics == null) {
            return BigDecimal.valueOf(50); // Neutral
        }

        BigDecimal peScore = calculatePEScore(metrics.getPeRatio()).multiply(BigDecimal.valueOf(0.25));
        BigDecimal roeScore = calculateROEScore(metrics.getRoe()).multiply(BigDecimal.valueOf(0.25));
        BigDecimal debtScore = calculateDebtScore(metrics.getDebtToEquity()).multiply(BigDecimal.valueOf(0.20));
        BigDecimal growthScore = calculateGrowthScore(metrics.getRevenueGrowth()).multiply(BigDecimal.valueOf(0.20));
        BigDecimal profitScore = calculateProfitabilityScore(metrics.getProfitMargin()).multiply(BigDecimal.valueOf(0.10));

        BigDecimal totalScore = peScore
                .add(roeScore)
                .add(debtScore)
                .add(growthScore)
                .add(profitScore);

        return totalScore.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * P/E Ratio Score (0-100)
     * Lower P/E = Undervalued (higher score)
     * Target: P/E between 10-25 for good value
     */
    private BigDecimal calculatePEScore(BigDecimal peRatio) {
        if (peRatio == null || peRatio.doubleValue() <= 0) return BigDecimal.valueOf(50);

        double pe = peRatio.doubleValue();

        if (pe < 10) {
            // Very cheap - could be value trap or genuinely cheap
            return BigDecimal.valueOf(60 + (10 - pe) * 4); // Maps to 60-100
        } else if (pe > 50) {
            // Very expensive
            return BigDecimal.valueOf(20 - Math.min((pe - 50) / 10, 20)); // Maps to 20-0
        } else if (pe >= 10 && pe <= 25) {
            // Sweet spot
            return BigDecimal.valueOf(80 - Math.abs(pe - 17.5) * 2.67);
        } else {
            // Moderate
            return BigDecimal.valueOf(50);
        }
    }

    /**
     * ROE Score (0-100)
     * Higher ROE = Better profitability
     * Target: ROE > 15% is excellent
     */
    private BigDecimal calculateROEScore(BigDecimal roe) {
        if (roe == null) return BigDecimal.valueOf(50);

        double roeValue = roe.doubleValue();

        if (roeValue < 0) {
            // Negative ROE - company losing money
            return BigDecimal.valueOf(Math.max(0, 20 + roeValue * 2)); // Maps to 0-20
        } else if (roeValue > 30) {
            // Exceptional ROE
            return BigDecimal.valueOf(90 + Math.min((roeValue - 30) * 0.5, 10)); // Maps to 90-100
        } else if (roeValue >= 15) {
            // Good ROE
            return BigDecimal.valueOf(70 + (roeValue - 15) * 1.33);
        } else {
            // Below average
            return BigDecimal.valueOf(20 + roeValue * 3.33);
        }
    }

    /**
     * Debt-to-Equity Score (0-100)
     * Lower debt = Lower risk
     * Target: D/E < 0.5 is healthy
     */
    private BigDecimal calculateDebtScore(BigDecimal debtToEquity) {
        if (debtToEquity == null) return BigDecimal.valueOf(50);

        double de = debtToEquity.doubleValue();

        if (de < 0.3) {
            // Very healthy balance sheet
            return BigDecimal.valueOf(85 + Math.min(0.3 - de, 0.1) * 150);
        } else if (de > 2.0) {
            // High leverage - risky
            return BigDecimal.valueOf(Math.max(5, 40 - (de - 2.0) * 5));
        } else if (de >= 0.3 && de <= 1.0) {
            // Healthy range
            return BigDecimal.valueOf(80 - (de - 0.3) * 25);
        } else {
            // 1.0 - 2.0 range - moderate risk
            return BigDecimal.valueOf(60 - (de - 1.0) * 20);
        }
    }

    /**
     * Revenue Growth Score (0-100)
     * Higher growth = Better prospects
     * Target: Growth > 10% annually is good
     */
    private BigDecimal calculateGrowthScore(BigDecimal revenueGrowth) {
        if (revenueGrowth == null) return BigDecimal.valueOf(50);

        double growth = revenueGrowth.doubleValue();

        if (growth < 0) {
            // Declining revenue
            return BigDecimal.valueOf(Math.max(10, 40 + growth * 2)); // Maps to 10-40
        } else if (growth > 30) {
            // Exceptional growth
            return BigDecimal.valueOf(90 + Math.min((growth - 30) / 3, 10)); // Maps to 90-100
        } else if (growth >= 15) {
            // Strong growth
            return BigDecimal.valueOf(75 + (growth - 15) * 1.0);
        } else if (growth >= 10) {
            // Decent growth
            return BigDecimal.valueOf(60 + (growth - 10) * 3);
        } else {
            // Slow growth
            return BigDecimal.valueOf(30 + growth * 3);
        }
    }

    /**
     * Profitability Score (0-100)
     * Higher profit margin = Better profitability
     * Target: Profit margin > 15% is strong
     */
    private BigDecimal calculateProfitabilityScore(BigDecimal profitMargin) {
        if (profitMargin == null) return BigDecimal.valueOf(50);

        double margin = profitMargin.doubleValue();

        if (margin < 0) {
            // Negative profit - losing money
            return BigDecimal.valueOf(Math.max(10, 30 + margin * 3)); // Maps to 10-30
        } else if (margin > 25) {
            // Excellent profitability
            return BigDecimal.valueOf(85 + Math.min((margin - 25) * 0.6, 15)); // Maps to 85-100
        } else if (margin >= 15) {
            // Strong margins
            return BigDecimal.valueOf(70 + (margin - 15) * 1.0);
        } else if (margin >= 5) {
            // Moderate margins
            return BigDecimal.valueOf(50 + (margin - 5) * 2);
        } else {
            // Low margins
            return BigDecimal.valueOf(20 + margin * 6);
        }
    }

}
