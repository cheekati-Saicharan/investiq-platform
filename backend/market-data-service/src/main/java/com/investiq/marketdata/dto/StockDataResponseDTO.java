package com.investiq.marketdata.dto;

public class StockDataResponseDTO {

    private String symbol;
    private String name;
    private Double currentPrice;
    private Double dayOpen;
    private Double dayHigh;
    private Double dayLow;
    private Long volume;
    private Double changePercent;
    private Long marketCap;
    private Double pe;

    public StockDataResponseDTO() {}

    public StockDataResponseDTO(String symbol, String name, Double currentPrice, 
                               Double dayOpen, Double dayHigh, Double dayLow,
                               Long volume, Double changePercent, Long marketCap, Double pe) {
        this.symbol = symbol;
        this.name = name;
        this.currentPrice = currentPrice;
        this.dayOpen = dayOpen;
        this.dayHigh = dayHigh;
        this.dayLow = dayLow;
        this.volume = volume;
        this.changePercent = changePercent;
        this.marketCap = marketCap;
        this.pe = pe;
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

    public Double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(Double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public Double getDayOpen() {
        return dayOpen;
    }

    public void setDayOpen(Double dayOpen) {
        this.dayOpen = dayOpen;
    }

    public Double getDayHigh() {
        return dayHigh;
    }

    public void setDayHigh(Double dayHigh) {
        this.dayHigh = dayHigh;
    }

    public Double getDayLow() {
        return dayLow;
    }

    public void setDayLow(Double dayLow) {
        this.dayLow = dayLow;
    }

    public Long getVolume() {
        return volume;
    }

    public void setVolume(Long volume) {
        this.volume = volume;
    }

    public Double getChangePercent() {
        return changePercent;
    }

    public void setChangePercent(Double changePercent) {
        this.changePercent = changePercent;
    }

    public Long getMarketCap() {
        return marketCap;
    }

    public void setMarketCap(Long marketCap) {
        this.marketCap = marketCap;
    }

    public Double getPe() {
        return pe;
    }

    public void setPe(Double pe) {
        this.pe = pe;
    }

}
