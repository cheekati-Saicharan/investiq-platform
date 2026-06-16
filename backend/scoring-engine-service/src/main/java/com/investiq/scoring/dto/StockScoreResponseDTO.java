package com.investiq.scoring.dto;

public class StockScoreResponseDTO {

    private String symbol;
    private String name;
    private Double finalScore;
    private String signal;
    private Double confidence;
    private String riskLevel;
    
    private Double technicalScore;
    private Double fundamentalScore;
    
    private Double currentPrice;
    private Long timestamp;

    public StockScoreResponseDTO() {}

    public StockScoreResponseDTO(String symbol, String name, Double finalScore, 
                                String signal, Double confidence, String riskLevel,
                                Double technicalScore, Double fundamentalScore,
                                Double currentPrice) {
        this.symbol = symbol;
        this.name = name;
        this.finalScore = finalScore;
        this.signal = signal;
        this.confidence = confidence;
        this.riskLevel = riskLevel;
        this.technicalScore = technicalScore;
        this.fundamentalScore = fundamentalScore;
        this.currentPrice = currentPrice;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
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

    public Double getFinalScore() {
        return finalScore;
    }

    public void setFinalScore(Double finalScore) {
        this.finalScore = finalScore;
    }

    public String getSignal() {
        return signal;
    }

    public void setSignal(String signal) {
        this.signal = signal;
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

    public Double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(Double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

}
