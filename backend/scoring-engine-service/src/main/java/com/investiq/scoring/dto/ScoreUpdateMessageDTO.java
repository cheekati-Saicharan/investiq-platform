package com.investiq.scoring.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ScoreUpdateMessageDTO
 * WebSocket message format for real-time score updates.
 * Sent to frontend when scores are recalculated.
 */
public class ScoreUpdateMessageDTO {

    private String symbol;
    private Double score;
    private String signal;
    private Double change;
    private Double technicalScore;
    private Double fundamentalScore;
    private Double confidence;
    private String riskLevel;
    private Double currentPrice;
    private LocalDateTime timestamp;

    public ScoreUpdateMessageDTO() {
    }

    public ScoreUpdateMessageDTO(String symbol, Double score, String signal, Double change,
                                 Double technicalScore, Double fundamentalScore,
                                 Double confidence, String riskLevel, Double currentPrice) {
        this.symbol = symbol;
        this.score = score;
        this.signal = signal;
        this.change = change;
        this.technicalScore = technicalScore;
        this.fundamentalScore = fundamentalScore;
        this.confidence = confidence;
        this.riskLevel = riskLevel;
        this.currentPrice = currentPrice;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public String getSignal() {
        return signal;
    }

    public void setSignal(String signal) {
        this.signal = signal;
    }

    public Double getChange() {
        return change;
    }

    public void setChange(Double change) {
        this.change = change;
    }

    public Double getTechnicalScore() {
        return technicalScore;
    }

    public void setTechnicalScore(Double technicalScore) {
        this.technicalScore = technicalScore;
    }

    public Double getFundamentalScore() {
        return fundamentalScore;
    }

    public void setFundamentalScore(Double fundamentalScore) {
        this.fundamentalScore = fundamentalScore;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public Double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(Double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "ScoreUpdateMessageDTO{" +
                "symbol='" + symbol + '\'' +
                ", score=" + score +
                ", signal='" + signal + '\'' +
                ", change=" + change +
                ", timestamp=" + timestamp +
                '}';
    }
}
