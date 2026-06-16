package com.investiq.scoring.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * ScoreHistoryDTO
 * API response for historical score data.
 * Used for charting and time-series analysis on frontend.
 */
public class ScoreHistoryDTO {

    private String symbol;
    private LocalDate date;
    private BigDecimal technicalScore;
    private BigDecimal fundamentalScore;
    private BigDecimal finalScore;
    private String signal;
    private BigDecimal confidence;

    public ScoreHistoryDTO() {
    }

    public ScoreHistoryDTO(String symbol, LocalDate date, BigDecimal technicalScore,
                          BigDecimal fundamentalScore, BigDecimal finalScore,
                          String signal, BigDecimal confidence) {
        this.symbol = symbol;
        this.date = date;
        this.technicalScore = technicalScore;
        this.fundamentalScore = fundamentalScore;
        this.finalScore = finalScore;
        this.signal = signal;
        this.confidence = confidence;
    }

    // Getters and Setters
    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public BigDecimal getTechnicalScore() {
        return technicalScore;
    }

    public void setTechnicalScore(BigDecimal technicalScore) {
        this.technicalScore = technicalScore;
    }

    public BigDecimal getFundamentalScore() {
        return fundamentalScore;
    }

    public void setFundamentalScore(BigDecimal fundamentalScore) {
        this.fundamentalScore = fundamentalScore;
    }

    public BigDecimal getFinalScore() {
        return finalScore;
    }

    public void setFinalScore(BigDecimal finalScore) {
        this.finalScore = finalScore;
    }

    public String getSignal() {
        return signal;
    }

    public void setSignal(String signal) {
        this.signal = signal;
    }

    public BigDecimal getConfidence() {
        return confidence;
    }

    public void setConfidence(BigDecimal confidence) {
        this.confidence = confidence;
    }

    @Override
    public String toString() {
        return "ScoreHistoryDTO{" +
                "symbol='" + symbol + '\'' +
                ", date=" + date +
                ", technicalScore=" + technicalScore +
                ", fundamentalScore=" + fundamentalScore +
                ", finalScore=" + finalScore +
                ", signal='" + signal + '\'' +
                ", confidence=" + confidence +
                '}';
    }
}
