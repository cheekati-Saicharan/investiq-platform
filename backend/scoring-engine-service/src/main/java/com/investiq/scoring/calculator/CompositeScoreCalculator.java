package com.investiq.scoring.calculator;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CompositeScoreCalculator {

    /**
     * Combine technical and fundamental scores into a final score
     * Technical: 60% (short-term momentum)
     * Fundamental: 40% (long-term value)
     */
    public CompositeScoreResult calculateCompositeScore(BigDecimal technicalScore, BigDecimal fundamentalScore) {
        if (technicalScore == null || fundamentalScore == null) {
            return new CompositeScoreResult(50.0, "HOLD", 0.0, "NEUTRAL");
        }

        // Weighted combination
        BigDecimal finalScore = technicalScore.multiply(BigDecimal.valueOf(0.60))
                .add(fundamentalScore.multiply(BigDecimal.valueOf(0.40)))
                .setScale(2, RoundingMode.HALF_UP);

        String signal = determineSignal(finalScore);
        Double confidence = calculateConfidence(technicalScore, fundamentalScore);
        String riskLevel = determineRiskLevel(technicalScore, fundamentalScore);

        return new CompositeScoreResult(
                finalScore.doubleValue(),
                signal,
                confidence,
                riskLevel
        );
    }

    /**
     * Determine BUY/HOLD/SELL signal based on final score
     * BUY: Score > 65
     * HOLD: Score 35-65
     * SELL: Score < 35
     */
    private String determineSignal(BigDecimal score) {
        double s = score.doubleValue();

        if (s >= 65) {
            return "BUY";
        } else if (s <= 35) {
            return "SELL";
        } else {
            return "HOLD";
        }
    }

    /**
     * Calculate confidence score (0-1)
     * Higher confidence when technical and fundamental align
     */
    private Double calculateConfidence(BigDecimal technicalScore, BigDecimal fundamentalScore) {
        double tech = technicalScore.doubleValue();
        double fund = fundamentalScore.doubleValue();

        // Alignment bonus: when both agree on direction
        double alignment = 1.0 - (Math.abs(tech - fund) / 100.0) * 0.5;

        // Distance from neutral (50)
        double techStrength = Math.abs(tech - 50) / 50.0;
        double fundStrength = Math.abs(fund - 50) / 50.0;

        // Confidence is higher when scores are far from neutral and aligned
        double confidence = alignment * Math.max(techStrength, fundStrength);

        return Math.min(1.0, Math.max(0.0, confidence));
    }

    /**
     * Determine risk level based on volatility and debt
     * Derived from technical and fundamental characteristics
     */
    private String determineRiskLevel(BigDecimal technicalScore, BigDecimal fundamentalScore) {
        double tech = technicalScore.doubleValue();
        double fund = fundamentalScore.doubleValue();

        // If both scores are far from neutral, consider higher risk
        double techDeviation = Math.abs(tech - 50) / 50.0;
        double fundDeviation = Math.abs(fund - 50) / 50.0;

        double riskScore = Math.max(techDeviation, fundDeviation);

        // Technical score < 40 indicates high volatility or negative momentum
        double technicalRisk = tech < 40 ? 0.3 : (tech > 60 ? -0.1 : 0);

        // Fundamental score < 40 indicates weak fundamentals
        double fundamentalRisk = fund < 40 ? 0.3 : (fund > 60 ? 0 : 0.1);

        double totalRisk = riskScore + technicalRisk + fundamentalRisk;

        if (totalRisk > 0.6) {
            return "HIGH";
        } else if (totalRisk > 0.3) {
            return "MODERATE";
        } else {
            return "LOW";
        }
    }

    /**
     * Result wrapper for composite scoring
     */
    public static class CompositeScoreResult {
        private Double finalScore;
        private String signal;
        private Double confidence;
        private String riskLevel;

        public CompositeScoreResult(Double finalScore, String signal, Double confidence, String riskLevel) {
            this.finalScore = finalScore;
            this.signal = signal;
            this.confidence = confidence;
            this.riskLevel = riskLevel;
        }

        public Double getFinalScore() {
            return finalScore;
        }

        public String getSignal() {
            return signal;
        }

        public Double getConfidence() {
            return confidence;
        }

        public String getRiskLevel() {
            return riskLevel;
        }
    }

}
