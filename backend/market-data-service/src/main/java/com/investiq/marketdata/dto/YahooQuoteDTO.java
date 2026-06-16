package com.investiq.marketdata.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class YahooQuoteDTO {

    @JsonProperty("symbol")
    private String symbol;

    @JsonProperty("regularMarketPrice")
    private Double regularMarketPrice;

    @JsonProperty("regularMarketDayHigh")
    private Double regularMarketDayHigh;

    @JsonProperty("regularMarketDayLow")
    private Double regularMarketDayLow;

    @JsonProperty("regularMarketOpen")
    private Double regularMarketOpen;

    @JsonProperty("regularMarketVolume")
    private Long regularMarketVolume;

    @JsonProperty("regularMarketChangePercent")
    private Double regularMarketChangePercent;

    @JsonProperty("marketCap")
    private Long marketCap;

    @JsonProperty("trailingPE")
    private Double trailingPE;

    // Getters and Setters
    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public Double getRegularMarketPrice() {
        return regularMarketPrice;
    }

    public void setRegularMarketPrice(Double regularMarketPrice) {
        this.regularMarketPrice = regularMarketPrice;
    }

    public Double getRegularMarketDayHigh() {
        return regularMarketDayHigh;
    }

    public void setRegularMarketDayHigh(Double regularMarketDayHigh) {
        this.regularMarketDayHigh = regularMarketDayHigh;
    }

    public Double getRegularMarketDayLow() {
        return regularMarketDayLow;
    }

    public void setRegularMarketDayLow(Double regularMarketDayLow) {
        this.regularMarketDayLow = regularMarketDayLow;
    }

    public Double getRegularMarketOpen() {
        return regularMarketOpen;
    }

    public void setRegularMarketOpen(Double regularMarketOpen) {
        this.regularMarketOpen = regularMarketOpen;
    }

    public Long getRegularMarketVolume() {
        return regularMarketVolume;
    }

    public void setRegularMarketVolume(Long regularMarketVolume) {
        this.regularMarketVolume = regularMarketVolume;
    }

    public Double getRegularMarketChangePercent() {
        return regularMarketChangePercent;
    }

    public void setRegularMarketChangePercent(Double regularMarketChangePercent) {
        this.regularMarketChangePercent = regularMarketChangePercent;
    }

    public Long getMarketCap() {
        return marketCap;
    }

    public void setMarketCap(Long marketCap) {
        this.marketCap = marketCap;
    }

    public Double getTrailingPE() {
        return trailingPE;
    }

    public void setTrailingPE(Double trailingPE) {
        this.trailingPE = trailingPE;
    }

}
