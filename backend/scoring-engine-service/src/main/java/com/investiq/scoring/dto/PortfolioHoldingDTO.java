package com.investiq.scoring.dto;

import java.math.BigDecimal;

/**
 * PortfolioHoldingDTO
 * API response for individual portfolio holdings.
 */
public class PortfolioHoldingDTO {

    private Long id;
    private String symbol;
    private Integer quantity;
    private BigDecimal averageCost;
    private BigDecimal currentPrice;
    private BigDecimal totalCost;
    private BigDecimal currentValue;
    private BigDecimal gain;
    private Double gainPercent;

    public PortfolioHoldingDTO() {
    }

    public PortfolioHoldingDTO(String symbol, Integer quantity, BigDecimal averageCost,
                             BigDecimal currentPrice, BigDecimal totalCost, BigDecimal currentValue) {
        this.symbol = symbol;
        this.quantity = quantity;
        this.averageCost = averageCost;
        this.currentPrice = currentPrice;
        this.totalCost = totalCost;
        this.currentValue = currentValue;
        this.gain = currentValue.subtract(totalCost);
        this.gainPercent = totalCost.signum() != 0 ? 
            gain.multiply(BigDecimal.valueOf(100))
                .divide(totalCost, 2, java.math.RoundingMode.HALF_UP)
                .doubleValue() : 0.0;
    }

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

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getAverageCost() {
        return averageCost;
    }

    public void setAverageCost(BigDecimal averageCost) {
        this.averageCost = averageCost;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public BigDecimal getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(BigDecimal currentValue) {
        this.currentValue = currentValue;
    }

    public BigDecimal getGain() {
        return gain;
    }

    public void setGain(BigDecimal gain) {
        this.gain = gain;
    }

    public Double getGainPercent() {
        return gainPercent;
    }

    public void setGainPercent(Double gainPercent) {
        this.gainPercent = gainPercent;
    }
}
