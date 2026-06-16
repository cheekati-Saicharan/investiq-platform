package com.investiq.scoring.client;

import com.investiq.scoring.dto.StockDataFromMarketServiceDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Arrays;
import java.util.List;

@Component
public class MarketDataServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(MarketDataServiceClient.class);

    private final RestTemplate restTemplate;
    private final String marketDataBaseUrl;

    public MarketDataServiceClient(RestTemplate restTemplate,
                                   @Value("${market-data.base-url}") String marketDataBaseUrl) {
        this.restTemplate = restTemplate;
        this.marketDataBaseUrl = marketDataBaseUrl;
    }

    /**
     * Get all stocks from market data service
     */
    public List<StockDataFromMarketServiceDTO> getAllStocks() {
        try {
            logger.info("Fetching all stocks from market data service");
            String url = marketDataBaseUrl + "/stocks";
            
            StockDataFromMarketServiceDTO[] response = restTemplate.getForObject(
                    url,
                    StockDataFromMarketServiceDTO[].class
            );

            return response != null ? Arrays.asList(response) : List.of();
        } catch (Exception e) {
            logger.error("Error fetching stocks from market data service", e);
            throw new RuntimeException("Failed to fetch stocks: " + e.getMessage());
        }
    }

    /**
     * Get specific stock data
     */
    public StockDataFromMarketServiceDTO getStockData(String symbol) {
        try {
            logger.info("Fetching stock data for symbol: {}", symbol);
            String url = marketDataBaseUrl + "/stocks/" + symbol;
            
            return restTemplate.getForObject(url, StockDataFromMarketServiceDTO.class);
        } catch (Exception e) {
            logger.error("Error fetching stock data for symbol: {}", symbol, e);
            throw new RuntimeException("Failed to fetch stock data: " + symbol);
        }
    }

}
