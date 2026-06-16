package com.investiq.scoring.dto;

import java.math.BigDecimal;

/**
 * SellOrderDTO
 * Request DTO for selling stocks from a portfolio.
 */
public class SellOrderDTO {

    private Long portfolioId;
    private String symbol;
    private Integer quantity;
    private BigDecimal price;

    public SellOrderDTO() {
    }

    public SellOrderDTO(Long portfolioId, String symbol, Integer quantity, BigDecimal price) {
        this.portfolioId = portfolioId;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
    }

    public Long getPortfolioId() {
        return portfolioId;
    }

    public void setPortfolioId(Long portfolioId) {
        this.portfolioId = portfolioId;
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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
