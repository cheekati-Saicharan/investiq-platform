package com.investiq.scoring.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_scores", indexes = {
    @Index(name = "idx_stock_scores_symbol", columnList = "symbol"),
    @Index(name = "idx_stock_scores_signal", columnList = "signal"),
    @Index(name = "idx_stock_scores_final_score", columnList = "final_score"),
    @Index(name = "idx_stock_scores_created_at", columnList = "created_at")
})
public class StockScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Column(nullable = false, length = 255)
    private String name;

    // Scores
    @Column(name = "technical_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal technicalScore;

    @Column(name = "fundamental_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal fundamentalScore;

    @Column(name = "final_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal finalScore;

    // Signal
    @Column(nullable = false, length = 10)
    private String signal; // BUY, HOLD, SELL

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal confidence;

    @Column(name = "risk_level", nullable = false, length = 20)
    private String riskLevel; // LOW, MODERATE, HIGH

    // Price at time of scoring
    @Column(name = "current_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal currentPrice;

    // Metadata
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Constructors
    public StockScore() {}

    public StockScore(String symbol, String name, BigDecimal technicalScore, 
                     BigDecimal fundamentalScore, BigDecimal finalScore,
                     String signal, BigDecimal confidence, String riskLevel,
                     BigDecimal currentPrice) {
        this.symbol = symbol;
        this.name = name;
        this.technicalScore = technicalScore;
        this.fundamentalScore = fundamentalScore;
        this.finalScore = finalScore;
        this.signal = signal;
        this.confidence = confidence;
        this.riskLevel = riskLevel;
        this.currentPrice = currentPrice;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

}
