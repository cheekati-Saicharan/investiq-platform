package com.investiq.scoring.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ScoreHistory Entity
 * Stores daily snapshots of stock scores for historical trending and analysis.
 * Purpose: Track score evolution over time for charting and pattern detection.
 */
@Entity
@Table(name = "stock_score_history", indexes = {
    @Index(name = "idx_score_history_symbol_date", columnList = "symbol,date DESC"),
    @Index(name = "idx_score_history_date", columnList = "date DESC")
})
public class ScoreHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal technicalScore;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal fundamentalScore;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal finalScore;

    @Column(nullable = false, length = 10)
    private String signal;

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal confidence;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ScoreHistory() {
    }

    public ScoreHistory(String symbol, LocalDate date, BigDecimal technicalScore,
                        BigDecimal fundamentalScore, BigDecimal finalScore,
                        String signal, BigDecimal confidence) {
        this.symbol = symbol;
        this.date = date;
        this.technicalScore = technicalScore;
        this.fundamentalScore = fundamentalScore;
        this.finalScore = finalScore;
        this.signal = signal;
        this.confidence = confidence;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "ScoreHistory{" +
                "id=" + id +
                ", symbol='" + symbol + '\'' +
                ", date=" + date +
                ", technicalScore=" + technicalScore +
                ", fundamentalScore=" + fundamentalScore +
                ", finalScore=" + finalScore +
                ", signal='" + signal + '\'' +
                ", confidence=" + confidence +
                ", createdAt=" + createdAt +
                '}';
    }
}
