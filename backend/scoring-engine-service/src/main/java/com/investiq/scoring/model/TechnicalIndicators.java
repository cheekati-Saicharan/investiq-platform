package com.investiq.scoring.model;

import java.math.BigDecimal;
import java.util.List;

public class TechnicalIndicators {

    private BigDecimal rsi;                    // Relative Strength Index (0-100)
    private BigDecimal rsiSignal;              // RSI signal strength (-1 to 1)
    
    private BigDecimal macd;                   // MACD line
    private BigDecimal macdSignal;             // Signal line
    private BigDecimal macdHistogram;          // Histogram (MACD - Signal)
    
    private BigDecimal ema12;                  // 12-period EMA
    private BigDecimal ema26;                  // 26-period EMA
    private BigDecimal sma50;                  // 50-period SMA
    private BigDecimal sma200;                 // 200-period SMA
    
    private Long volumeAverage;                // Average volume
    private Double volumeRatio;                // Current vs average
    
    private BigDecimal priceChange;            // Price change %
    private BigDecimal volatility;             // Volatility measure

    // Getters and Setters
    public BigDecimal getRsi() {
        return rsi;
    }

    public void setRsi(BigDecimal rsi) {
        this.rsi = rsi;
    }

    public BigDecimal getRsiSignal() {
        return rsiSignal;
    }

    public void setRsiSignal(BigDecimal rsiSignal) {
        this.rsiSignal = rsiSignal;
    }

    public BigDecimal getMacd() {
        return macd;
    }

    public void setMacd(BigDecimal macd) {
        this.macd = macd;
    }

    public BigDecimal getMacdSignal() {
        return macdSignal;
    }

    public void setMacdSignal(BigDecimal macdSignal) {
        this.macdSignal = macdSignal;
    }

    public BigDecimal getMacdHistogram() {
        return macdHistogram;
    }

    public void setMacdHistogram(BigDecimal macdHistogram) {
        this.macdHistogram = macdHistogram;
    }

    public BigDecimal getEma12() {
        return ema12;
    }

    public void setEma12(BigDecimal ema12) {
        this.ema12 = ema12;
    }

    public BigDecimal getEma26() {
        return ema26;
    }

    public void setEma26(BigDecimal ema26) {
        this.ema26 = ema26;
    }

    public BigDecimal getSma50() {
        return sma50;
    }

    public void setSma50(BigDecimal sma50) {
        this.sma50 = sma50;
    }

    public BigDecimal getSma200() {
        return sma200;
    }

    public void setSma200(BigDecimal sma200) {
        this.sma200 = sma200;
    }

    public Long getVolumeAverage() {
        return volumeAverage;
    }

    public void setVolumeAverage(Long volumeAverage) {
        this.volumeAverage = volumeAverage;
    }

    public Double getVolumeRatio() {
        return volumeRatio;
    }

    public void setVolumeRatio(Double volumeRatio) {
        this.volumeRatio = volumeRatio;
    }

    public BigDecimal getPriceChange() {
        return priceChange;
    }

    public void setPriceChange(BigDecimal priceChange) {
        this.priceChange = priceChange;
    }

    public BigDecimal getVolatility() {
        return volatility;
    }

    public void setVolatility(BigDecimal volatility) {
        this.volatility = volatility;
    }

}
