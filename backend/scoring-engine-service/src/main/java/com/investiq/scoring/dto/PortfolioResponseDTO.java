package com.investiq.scoring.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * PortfolioResponseDTO
 * API response for portfolio details.
 */
public class PortfolioResponseDTO {

    private Long id;
    private String userId;
    private String name;
    private String description;
    private BigDecimal totalValue;
    private BigDecimal cashBalance;
    private List<PortfolioHoldingDTO> holdings;
    private BigDecimal totalGain;
    private Double gainPercent;

    public PortfolioResponseDTO() {
    }

    public PortfolioResponseDTO(Long id, String userId, String name, BigDecimal totalValue,
                               BigDecimal cashBalance, List<PortfolioHoldingDTO> holdings) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.totalValue = totalValue;
        this.cashBalance = cashBalance;
        this.holdings = holdings;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

    public BigDecimal getCashBalance() {
        return cashBalance;
    }

    public void setCashBalance(BigDecimal cashBalance) {
        this.cashBalance = cashBalance;
    }

    public List<PortfolioHoldingDTO> getHoldings() {
        return holdings;
    }

    public void setHoldings(List<PortfolioHoldingDTO> holdings) {
        this.holdings = holdings;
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
}
