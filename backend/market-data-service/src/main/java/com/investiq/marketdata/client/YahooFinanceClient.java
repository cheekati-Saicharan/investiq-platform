package com.investiq.marketdata.client;

import com.investiq.marketdata.dto.YahooQuoteDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Component
public class YahooFinanceClient {

    private static final Logger logger = LoggerFactory.getLogger(YahooFinanceClient.class);
    private final Random random = new Random();

    /**
     * Simulated Yahoo Finance data fetch
     * In production, this would call the real Yahoo Finance API
     */
    public YahooQuoteDTO getStockQuote(String symbol) {
        logger.info("Fetching stock quote for symbol: {}", symbol);
        
        try {
            // For now, return simulated data based on predefined values
            return generateMockQuote(symbol);
        } catch (Exception e) {
            logger.error("Error fetching quote for symbol: {}", symbol, e);
            throw new RuntimeException("Failed to fetch stock quote: " + symbol, e);
        }
    }

    private YahooQuoteDTO generateMockQuote(String symbol) {
        YahooQuoteDTO dto = new YahooQuoteDTO();
        dto.setSymbol(symbol);

        // Base prices for Indian stocks (mock data)
        Map<String, Double> basePrices = getBasePrices();
        Double basePrice = basePrices.getOrDefault(symbol, 1500.0);

        // Generate realistic OHLC data
        double variance = basePrice * 0.05; // 5% variance
        double open = basePrice + (random.nextDouble() - 0.5) * variance;
        double high = open + random.nextDouble() * variance;
        double low = open - random.nextDouble() * variance;
        double close = low + random.nextDouble() * (high - low);

        dto.setRegularMarketOpen(open);
        dto.setRegularMarketDayHigh(high);
        dto.setRegularMarketDayLow(low);
        dto.setRegularMarketPrice(close);
        dto.setRegularMarketVolume((long) (1_000_000 + random.nextLong(9_000_000)));
        dto.setRegularMarketChangePercent((close - open) / open * 100);
        dto.setMarketCap((long) (1_000_000_000_000L + random.nextLong(9_000_000_000_000L)));
        dto.setTrailingPE(15.0 + random.nextDouble() * 20);

        return dto;
    }

    private Map<String, Double> getBasePrices() {
        Map<String, Double> basePrices = new HashMap<>();
        basePrices.put("INFY", 1450.0);
        basePrices.put("TCS", 3750.0);
        basePrices.put("RELIANCE", 2850.0);
        basePrices.put("HDFC", 2400.0);
        basePrices.put("BAJAJ", 5600.0);
        return basePrices;
    }

}
