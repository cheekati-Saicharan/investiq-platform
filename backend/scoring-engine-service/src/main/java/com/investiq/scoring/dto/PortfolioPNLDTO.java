package com.investiq.scoring.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * PortfolioPNLDTO
 * Profit/Loss summary for a portfolio.
 */
public class PortfolioPNLDTO {

    private Long portfolioId;
    private String portfolioName;
    private BigDecimal totalInvested;
    private BigDecimal currentValue;
    private BigDecimal totalGain;
    private Double gainPercent;
    private BigDecimal cashBalance;
    private List<HoldingPNL> holdingPNLs;

    public PortfolioPNLDTO() {
    }

    public PortfolioPNLDTO(Long portfolioId, String portfolioName, BigDecimal totalInvested,
                          BigDecimal currentValue, BigDecimal cashBalance) {
        this.portfolioId = portfolioId;
        this.portfolioName = portfolioName;
        this.totalInvested = totalInvested;
        this.currentValue = currentValue;
        this.cashBalance = cashBalance;
        this.totalGain = currentValue.subtract(totalInvested);
        this.gainPercent = totalInvested.signum() != 0 ?
            totalGain.multiply(BigDecimal.valueOf(100))
                .divide(totalInvested, 2, java.math.RoundingMode.HALF_UP)
                .doubleValue() : 0.0;
    }

    public Long getPortfolioId() {
        return portfolioId;
    }

    public void setPortfolioId(Long portfolioId) {
        this.portfolioId = portfolioId;
    }

    public String getPortfolioName() {
        return portfolioName;
    }

    public void setPortfolioName(String portfolioName) {
        this.portfolioName = portfolioName;
    }

    public BigDecimal getTotalInvested() {
        return totalInvested;
    }

    public void setTotalInvested(BigDecimal totalInvested) {
        this.totalInvested = totalInvested;
    }

    public BigDecimal getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(BigDecimal currentValue) {
        this.currentValue = currentValue;
    }

    public BigDecimal getTotalGain() {
        return totalGain;
    }

    public void setTotalGain(BigDecimal totalGain) {
        this.totalGain = totalGain;
    }

    public Double getGainPercent() {
        return gainPercent;
    }

    public void setGainPercent(Double gainPercent) {
        this.gainPercent = gainPercent;
    }

    public BigDecimal getCashBalance() {
        return cashBalance;
    }

    public void setCashBalance(BigDecimal cashBalance) {
        this.cashBalance = cashBalance;
    }

    public List<HoldingPNL> getHoldingPNLs() {
        return holdingPNLs;
    }

    public void setHoldingPNLs(List<HoldingPNL> holdingPNLs) {
        this.holdingPNLs = holdingPNLs;
    }

    /**
     * Inner class for individual holding P&L
     */
    public static class HoldingPNL {
        public String symbol;
        public Integer quantity;
        public BigDecimal averageCost;
        public BigDecimal currentPrice;
        public BigDecimal gain;
        public Double gainPercent;

        public HoldingPNL() {
        }

        public HoldingPNL(String symbol, Integer quantity, BigDecimal averageCost,
                         BigDecimal currentPrice, BigDecimal gain, Double gainPercent) {
            this.symbol = symbol;
            this.quantity = quantity;
            this.averageCost = averageCost;
            this.currentPrice = currentPrice;
            this.gain = gain;
            this.gainPercent = gainPercent;
        }
    }
}
