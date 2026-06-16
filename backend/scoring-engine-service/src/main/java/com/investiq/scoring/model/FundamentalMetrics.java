package com.investiq.scoring.model;

import java.math.BigDecimal;

public class FundamentalMetrics {

    private BigDecimal peRatio;                // Price-to-Earnings
    private BigDecimal pegRatio;               // Price/Earnings to Growth
    private BigDecimal roe;                    // Return on Equity
    private BigDecimal debtToEquity;           // Debt-to-Equity ratio
    private BigDecimal revenueGrowth;          // Revenue growth %
    private BigDecimal profitMargin;           // Profit margin %
    private BigDecimal currentRatio;           // Current assets / Current liabilities
    private BigDecimal bookValue;              // Book value per share

    // Getters and Setters
    public BigDecimal getPeRatio() {
        return peRatio;
    }

    public void setPeRatio(BigDecimal peRatio) {
        this.peRatio = peRatio;
    }

    public BigDecimal getPegRatio() {
        return pegRatio;
    }

    public void setPegRatio(BigDecimal pegRatio) {
        this.pegRatio = pegRatio;
    }

    public BigDecimal getRoe() {
        return roe;
    }

    public void setRoe(BigDecimal roe) {
        this.roe = roe;
    }

    public BigDecimal getDebtToEquity() {
        return debtToEquity;
    }

    public void setDebtToEquity(BigDecimal debtToEquity) {
        this.debtToEquity = debtToEquity;
    }

    public BigDecimal getRevenueGrowth() {
        return revenueGrowth;
    }

    public void setRevenueGrowth(BigDecimal revenueGrowth) {
        this.revenueGrowth = revenueGrowth;
    }

    public BigDecimal getProfitMargin() {
        return profitMargin;
    }

    public void setProfitMargin(BigDecimal profitMargin) {
        this.profitMargin = profitMargin;
    }

    public BigDecimal getCurrentRatio() {
        return currentRatio;
    }

    public void setCurrentRatio(BigDecimal currentRatio) {
        this.currentRatio = currentRatio;
    }

    public BigDecimal getBookValue() {
        return bookValue;
    }

    public void setBookValue(BigDecimal bookValue) {
        this.bookValue = bookValue;
    }

}
